package com.example.upscmate.data.database.dao.profile

import androidx.room.*
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.relations.UserWithPreferences
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profiles LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles LIMIT 1")
    suspend fun getUserProfileDirect(): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    fun getUserProfileById(userId: String): Flow<UserProfileEntity?>

    @Transaction
    @Query("SELECT * FROM user_profiles WHERE userId = :userId")
    fun getUserWithPreferences(userId: String): Flow<UserWithPreferences>

    @Query("""
        SELECT * FROM user_preferences 
        WHERE userId = :userId 
        AND category = :category
    """)
    fun getPreferencesByCategory(
        userId: String,
        category: String
    ): Flow<List<UserPreferencesEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreferences(preferences: List<UserPreferencesEntity>)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Update
    suspend fun updatePreferences(preferences: List<UserPreferencesEntity>)

    @Query("UPDATE user_profiles SET lastActive = :timestamp WHERE userId = :userId")
    suspend fun updateLastActive(
        userId: String,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("""
        SELECT value 
        FROM user_preferences 
        WHERE userId = :userId 
        AND category = :category 
        AND prefKey = :key
    """)
    fun getPreference(
        userId: String,
        category: String,
        key: String
    ): Flow<String?>

    @Query("""
        INSERT OR REPLACE INTO user_preferences (userId, category, prefKey, value)
        VALUES (:userId, :category, :key, :value)
    """)
    suspend fun setPreference(
        userId: String,
        category: String,
        key: String,
        value: String
    )

    @Transaction
    suspend fun setPreferences(
        userId: String,
        category: String,
        preferences: Map<String, String>
    ) {
        preferences.forEach { (key, value) ->
            setPreference(userId, category, key, value)
        }
    }

    @Query("DELETE FROM user_preferences WHERE userId = :userId AND category = :category")
    suspend fun clearPreferencesForCategory(userId: String, category: String)
}

