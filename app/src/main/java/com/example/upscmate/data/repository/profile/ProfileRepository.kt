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
    
    // Track cache validity
    private val cacheValid = MutableStateFlow(false)

    init {
        // Start collecting profile changes in the background
        // Using a named scope for better debugging and lifecycle management
        CoroutineScope(Dispatchers.IO + SupervisorJob() + CoroutineName("ProfileRepositoryCache")).launch {
            try {
                profileDao.getUserProfile()
                    .distinctUntilChanged()
                    .collect { profile ->
                        cachedProfile.value = profile
                        cacheValid.value = true
                        Timber.d("Profile cache updated: ${profile?.userId}, ${profile?.name}")
                    }
            } catch (e: Exception) {
                Timber.e(e, "Error collecting user profile")
                cacheValid.value = false
            }
        }
    }
    
    /**
     * Get the current user profile as a Flow.
     * This will update whenever the profile changes in the database.
     */
    fun getUserProfile(): Flow<UserProfileEntity?> {
        // Return the cached value flow directly - StateFlow already has optimization
        return cachedProfile
    }
    
    /**
     * Get the current user profile with a fresh database query.
     * Use this when you absolutely need the latest data.
     */
    suspend fun getCurrentProfileDirectly(): UserProfileEntity? = withContext(Dispatchers.IO) {
        try {
            profileDao.getUserProfileDirect()
        } catch (e: Exception) {
            Timber.e(e, "Error getting profile directly from database")
            null
        }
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

    /**
     * Create or update a user profile
     */
    suspend fun createOrUpdateProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        try {
            Timber.d("Creating/updating profile: ${profile.userId}, ${profile.name}")
            profileDao.insertProfile(profile)
            // Update cache immediately to avoid a delay
            cachedProfile.value = profile
            Timber.d("Profile created/updated successfully")
        } catch (e: Exception) {
            Timber.e(e, "Error creating/updating profile: ${e.message}")
            // Try to refresh cache
            refreshCache()
            throw e
        }
    }

    /**
     * Update an existing user profile
     */
    suspend fun updateProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        try {
            Timber.d("Updating profile: ${profile.userId}, ${profile.name}")
            
            // Add transaction for better atomicity
            runCatching {
                // First verify the profile exists or create it
                val existingProfile = profileDao.getUserProfileDirect()
                if (existingProfile == null) {
                    Timber.d("Profile doesn't exist, creating new profile")
                    profileDao.insertProfile(profile)
                } else {
                    Timber.d("Updating existing profile")
                    Timber.d("Existing profile data: examType=${existingProfile.examType}, targetYear=${existingProfile.targetYear}, optionalSubject=${existingProfile.optionalSubject}")
                    Timber.d("New profile data: examType=${profile.examType}, targetYear=${profile.targetYear}, optionalSubject=${profile.optionalSubject}")

                    // Create a merged profile that keeps the same email to avoid unique constraint issue
                    val mergedProfile = profile.copy(email = existingProfile.email)
                    profileDao.updateProfile(mergedProfile)

                    // Update cache with merged profile
                    cachedProfile.value = mergedProfile
                }

                // Update cache flag
                cacheValid.value = true
                Timber.d("Profile updated successfully - cache updated")
            }.onFailure { e ->
                Timber.e(e, "Transaction failed during profile update")
                // If transaction fails, try simple update without verification
                try {
                    // Get existing profile again to ensure we have its email
                    val retryExistingProfile = profileDao.getUserProfileDirect()
                    if (retryExistingProfile != null) {
                        // Use the existing email to avoid unique constraint error
                        val updatedProfile = profile.copy(email = retryExistingProfile.email)
                        profileDao.updateProfile(updatedProfile)
                        // Update cache immediately to avoid a delay
                        cachedProfile.value = updatedProfile
                        cacheValid.value = true
                        Timber.d("Profile updated successfully with fallback method")
                    } else {
                        throw Exception("Cannot update profile - existing profile not found")
                    }
                } catch (fallbackE: Exception) {
                    Timber.e(fallbackE, "Fallback profile update failed")
                    throw fallbackE
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating profile: ${e.message}")
            // Try to refresh cache
            refreshCache()
            throw e
        }
    }

    /**
     * Update only the lastActive timestamp
     */
    suspend fun updateLastActive(userId: String) = withContext(Dispatchers.IO) {
        try {
            profileDao.updateLastActive(userId)
        } catch (e: Exception) {
            Timber.e(e, "Error updating last active timestamp: ${e.message}")
        }
    }
    
    /**
     * Force refresh the cached profile
     */
    suspend fun refreshCache() = withContext(Dispatchers.IO) {
        try {
            val freshProfile = profileDao.getUserProfileDirect()
            cachedProfile.value = freshProfile
            cacheValid.value = true
            Timber.d("Profile cache refreshed: ${freshProfile?.name}")
        } catch (e: Exception) {
            Timber.e(e, "Failed to refresh profile cache")
        }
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