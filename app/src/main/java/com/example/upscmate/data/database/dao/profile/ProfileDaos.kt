package com.example.upscmate.data.database.dao.profile

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.entity.profile.UserWithPreferences
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfile(profile: UserProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Transaction
    suspend fun upsertProfile(profile: UserProfileEntity) {
        val id = insertProfile(profile)
        if (id == -1L) {
            updateProfile(profile)
        }
    }

    @Query("SELECT * FROM user_profiles WHERE user_id = :userId")
    fun getProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE user_id = :userId")
    suspend fun getProfileSuspend(userId: String): UserProfileEntity?

    @Query("DELETE FROM user_profiles WHERE user_id = :userId")
    suspend fun deleteProfile(userId: String)
}

@Dao
interface UserPreferencesDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPreferences(preferences: UserPreferencesEntity): Long

    @Update
    suspend fun updatePreferences(preferences: UserPreferencesEntity)

    @Transaction
    suspend fun upsertPreferences(preferences: UserPreferencesEntity) {
        val id = insertPreferences(preferences)
        if (id == -1L) {
            updatePreferences(preferences)
        }
    }

    @Query("SELECT * FROM user_preferences WHERE user_id = :userId")
    fun getPreferences(userId: String): Flow<UserPreferencesEntity?>

    @Query("SELECT * FROM user_preferences WHERE user_id = :userId")
    suspend fun getPreferencesSuspend(userId: String): UserPreferencesEntity?

    @Query("DELETE FROM user_preferences WHERE user_id = :userId")
    suspend fun deletePreferences(userId: String)
}

