package com.example.upscmate.data.repository.profile

import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseProfileRepository @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val userProfileMapper: UserProfileMapper,
    private val firebaseAuth: FirebaseAuth // To get the current user ID
) : ProfileRepository {

    override fun getUserProfile(): Flow<UserProfile?> {
        val currentUserId = firebaseAuth.currentUser?.uid
        return if (currentUserId != null) {
            userProfileDao.getProfileFlow(currentUserId)
                .map { entity ->
                    entity?.let { userProfileMapper.mapToDomain(it) }
                }
        } else {
            kotlinx.coroutines.flow.flowOf(null) 
        }
    }

    override suspend fun getCurrentProfileDirectly(): UserProfile? {
        val currentUserId = firebaseAuth.currentUser?.uid ?: return null
        val entity = userProfileDao.getUserById(currentUserId)
        return entity?.let { userProfileMapper.mapToDomain(it) }
    }

    override fun getUserProfileById(userId: String): Flow<UserProfile?> {
        return userProfileDao.getProfileFlow(userId)
            .map { entity ->
                entity?.let { userProfileMapper.mapToDomain(it) }
            }
    }

    override suspend fun getUserProfileByIdDirectly(userId: String): UserProfile? {
        val entity = userProfileDao.getUserById(userId)
        return entity?.let { userProfileMapper.mapToDomain(it) }
    }

    override suspend fun saveUserProfile(userProfile: UserProfile) {
        val entity = userProfileMapper.mapToEntity(userProfile)
        userProfileDao.insertOrUpdate(entity)
    }

    override suspend fun syncProfileFromFirestore(userId: String): UserProfile? {
        // TODO: Implement if needed
        return null // Placeholder
    }
}
