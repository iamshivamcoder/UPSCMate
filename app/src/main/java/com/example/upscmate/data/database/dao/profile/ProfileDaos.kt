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
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM user_profiles WHERE user_id = :userId")
    fun getProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE user_id = :userId")
    suspend fun getProfileSuspend(userId: String): UserProfileEntity?

    @Query("DELETE FROM user_profiles WHERE user_id = :userId")
    suspend fun deleteProfile(userId: String)
}

@Dao
interface UserPreferencesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreferences(preferences: UserPreferencesEntity)

    @Update
    suspend fun updatePreferences(preferences: UserPreferencesEntity)

    @Query("SELECT * FROM user_preferences WHERE user_id = :userId")
    fun getPreferences(userId: String): Flow<UserPreferencesEntity?>

    @Query("SELECT * FROM user_preferences WHERE user_id = :userId")
    suspend fun getPreferencesSuspend(userId: String): UserPreferencesEntity?
}

@Dao
abstract class ProfileDao {

    // Abstract methods needed for the concrete operations below
    @Query("SELECT * FROM user_profiles WHERE user_id = :userId")
    abstract suspend fun getProfileForUpdate(userId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertProfileInternal(profile: UserProfileEntity)

    @Update
    abstract suspend fun updateProfileInternal(profile: UserProfileEntity)

    @Query("SELECT * FROM user_preferences WHERE user_id = :userId")
    abstract suspend fun getPreferencesForUpdate(userId: String): UserPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertPreferencesInternal(preferences: UserPreferencesEntity)

    @Update
    abstract suspend fun updatePreferencesInternal(preferences: UserPreferencesEntity)

    // Valid transactional query method
    @Transaction
    @Query("SELECT * FROM user_profiles WHERE user_id = :userId")
    abstract fun getUserWithPreferences(userId: String): Flow<UserWithPreferences?>

    @Transaction
    open suspend fun insertOrUpdateUserProfile(userProfile: UserProfileEntity) {
        val existingProfile = getProfileForUpdate(userProfile.userId)
        if (existingProfile == null) {
            insertProfileInternal(userProfile)
        } else {
            // Ensure we use the existingProfile's ID if userProfile somehow has a different one
            // or if PK is auto-generated and not part of the input 'userProfile' for updates.
            // Assuming userId is the PK and always present in userProfile for this logic.
            updateProfileInternal(userProfile)
        }
    }

    @Transaction
    open suspend fun insertOrUpdateUserPreferences(userPreferences: UserPreferencesEntity) {
        val existingPreferences = getPreferencesForUpdate(userPreferences.userId)
        if (existingPreferences == null) {
            insertPreferencesInternal(userPreferences)
        } else {
            updatePreferencesInternal(userPreferences)
        }
    }
}
