package com.example.upscmate.data.manager

import com.example.upscmate.data.database.dao.profile.UserMappingDao
import com.example.upscmate.data.database.entity.profile.UserMapping
import com.example.upscmate.data.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class UserManager @Inject constructor(
    private val authRepository: AuthRepository,
    private val userMappingDao: UserMappingDao,
    private val externalScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {

    val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    val currentLocalUserId: StateFlow<Long?> = authRepository.currentUserFlow
        .map { it?.userId }
        .flatMapLatest { firebaseUserId ->
            if (firebaseUserId == null) {
                flowOf(null)
            } else {
                getLocalUserIdFlow(firebaseUserId)
            }
        }
        .stateIn(externalScope, SharingStarted.Eagerly, null)

    private fun getLocalUserIdFlow(firebaseUserId: String): Flow<Long?> = flow {
        var localId = userMappingDao.getLocalUserId(firebaseUserId)
        if (localId == null) {
            val newUserMapping = UserMapping(firebaseUserId = firebaseUserId)
            val insertedId = userMappingDao.insert(newUserMapping)
            // If insert was successful, get the local user id
            localId = if (insertedId != -1L) {
                userMappingDao.getLocalUserId(firebaseUserId)
            } else {
                // If insert failed, it means another thread inserted it first.
                userMappingDao.getLocalUserId(firebaseUserId)
            }
        }
        emit(localId)
    }


    val userIdForDatabase: Long?
        get() = currentLocalUserId.value

    fun isUserSignedIn(): Boolean = authRepository.isUserSignedIn()

    val isAuthenticated: Flow<Boolean> = authRepository.currentUserFlow.map { it != null }

}