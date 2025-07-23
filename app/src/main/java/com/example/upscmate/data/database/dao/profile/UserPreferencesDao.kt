package com.example.upscmate.data.database.dao.profile

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferencesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreference(preference: UserPreferencesEntity): Long

    @Update
    suspend fun updatePreference(preference: UserPreferencesEntity)

    @Query("SELECT * FROM user_preferences WHERE userId = :userId AND category = :category AND prefKey = :key LIMIT 1")
    suspend fun getPreference(userId: String, category: String, key: String): UserPreferencesEntity?

    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    fun getUserPreferences(userId: String): Flow<List<UserPreferencesEntity>>

    @Query("SELECT * FROM user_preferences WHERE userId = :userId AND category = :category")
    fun getPreferencesByCategory(userId: String, category: String): Flow<List<UserPreferencesEntity>>

    @Transaction
    suspend fun setPreference(userId: String, category: String, key: String, value: String) {
        val existing = getPreference(userId, category, key)
        if (existing != null) {
            updatePreference(existing.copy(value = value, updatedAt = System.currentTimeMillis()))
        } else {
            insertPreference(
                UserPreferencesEntity(
                    userId = userId,
                    category = category,
                    key = key,
                    value = value,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    @Query("DELETE FROM user_preferences WHERE userId = :userId AND category = :category AND prefKey = :key")
    suspend fun deletePreference(userId: String, category: String, key: String)

    @Query("DELETE FROM user_preferences WHERE userId = :userId")
    suspend fun deleteAllUserPreferences(userId: String)
}