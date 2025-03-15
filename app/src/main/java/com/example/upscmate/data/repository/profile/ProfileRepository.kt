package com.example.upscmate.data.repository.profile

import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.relations.UserWithPreferences
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton
import timber.log.Timber

@Singleton
class ProfileRepository @Inject constructor(
    private val profileDao: ProfileDao
) {
    // Cache the user profile to avoid redundant database queries
    private val cachedProfile = MutableStateFlow<UserProfileEntity?>(null)

    init {
        // Start collecting profile changes in the background
        // Using a named scope for better debugging and lifecycle management
        CoroutineScope(Dispatchers.IO + SupervisorJob() + CoroutineName("ProfileRepositoryCache")).launch {
            try {
                profileDao.getUserProfile()
                    .distinctUntilChanged()
                    .collect { profile ->
                        cachedProfile.value = profile
                        Timber.d("Profile cache updated: ${profile?.userId}, ${profile?.name}")
                    }
            } catch (e: Exception) {
                Timber.e(e, "Error collecting user profile")
            }
        }
    }
    
    fun getUserProfile(): Flow<UserProfileEntity?> {
        // Return the cached value flow directly - StateFlow already has optimization
        return cachedProfile
    }

    fun getUserWithPreferences(userId: String): Flow<UserWithPreferences> =
        profileDao.getUserWithPreferences(userId)
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)

    fun getPreferencesByCategory(userId: String, category: String): Flow<List<UserPreferencesEntity>> =
        profileDao.getPreferencesByCategory(userId, category)
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)

    fun getPreference(userId: String, category: String, key: String): Flow<String?> =
        profileDao.getPreference(userId, category, key)
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)

    suspend fun createOrUpdateProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        profileDao.insertProfile(profile)
        // Update cache immediately to avoid a delay
        cachedProfile.value = profile
    }

    suspend fun updateProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        profileDao.updateProfile(profile)
        // Update cache immediately to avoid a delay
        cachedProfile.value = profile
    }

    suspend fun updateLastActive(userId: String) = withContext(Dispatchers.IO) {
        profileDao.updateLastActive(userId)
    }

    suspend fun setPreference(
        userId: String,
        category: String,
        key: String,
        value: String
    ) = withContext(Dispatchers.IO) {
        profileDao.setPreference(userId, category, key, value)
    }

    suspend fun setPreferences(
        userId: String,
        category: String,
        preferences: Map<String, String>
    ) = withContext(Dispatchers.IO) {
        profileDao.setPreferences(userId, category, preferences)
    }

    suspend fun clearPreferencesForCategory(userId: String, category: String) = withContext(Dispatchers.IO) {
        profileDao.clearPreferencesForCategory(userId, category)
    }

    suspend fun savePreferences(preferences: List<UserPreferencesEntity>) = withContext(Dispatchers.IO) {
        profileDao.insertPreferences(preferences)
    }
}