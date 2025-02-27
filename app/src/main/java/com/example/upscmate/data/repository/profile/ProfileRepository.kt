package com.example.upscmate.data.repository.profile

import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.relations.UserWithPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val profileDao: ProfileDao
) {
    fun getUserProfile(): Flow<UserProfileEntity?> =
        profileDao.getUserProfile()

    fun getUserWithPreferences(userId: String): Flow<UserWithPreferences> =
        profileDao.getUserWithPreferences(userId)

    fun getPreferencesByCategory(userId: String, category: String): Flow<List<UserPreferencesEntity>> =
        profileDao.getPreferencesByCategory(userId, category)

    fun getPreference(userId: String, category: String, key: String): Flow<String?> =
        profileDao.getPreference(userId, category, key)

    suspend fun createOrUpdateProfile(profile: UserProfileEntity) =
        profileDao.insertProfile(profile)

    suspend fun updateProfile(profile: UserProfileEntity) =
        profileDao.updateProfile(profile)

    suspend fun updateLastActive(userId: String) =
        profileDao.updateLastActive(userId)

    suspend fun setPreference(
        userId: String,
        category: String,
        key: String,
        value: String
    ) = profileDao.setPreference(userId, category, key, value)

    suspend fun setPreferences(
        userId: String,
        category: String,
        preferences: Map<String, String>
    ) = profileDao.setPreferences(userId, category, preferences)

    suspend fun clearPreferencesForCategory(userId: String, category: String) =
        profileDao.clearPreferencesForCategory(userId, category)

    suspend fun savePreferences(preferences: List<UserPreferencesEntity>) =
        profileDao.insertPreferences(preferences)
}