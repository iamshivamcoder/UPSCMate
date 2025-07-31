package com.example.upscmate.data.database.dao.profile

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for user profiles.
 */
@Dao
interface UserProfileDao {

    /**
     * Inserts a new user profile or updates an existing one.
     * @param userProfile The user profile to insert or update
     * @return The ID of the inserted row
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(userProfile: UserProfileEntity): Long

    /**
     * Gets a user profile by ID as a Flow.
     * @param userId The user ID to search for
     * @return Flow of the user profile or null if not found
     */
    @Query("SELECT * FROM user_profiles WHERE userId = :userId")
    fun getProfileFlow(userId: String): Flow<UserProfileEntity?>

    /**
     * Gets a user profile by ID
     * @param userId The user ID to search for
     * @return The user profile or null if not found
     */
    @Query("SELECT * FROM user_profiles WHERE userId = :userId")
    suspend fun getUserById(userId: String): UserProfileEntity?

    /**
     * Gets a user profile by email
     * @param email The email to search for
     * @return The user profile or null if not found
     */
    @Query("SELECT * FROM user_profiles WHERE email = :email")
    suspend fun getUserByEmail(email: String): UserProfileEntity?

    /**
     * Gets all user profiles as a Flow
     * @return Flow of user profiles
     */
    @Query("SELECT * FROM user_profiles")
    fun getAllUsers(): Flow<List<UserProfileEntity>>

    /**
     * Updates a user profile
     * @param userProfile The user profile to update
     */
    @Update
    suspend fun update(userProfile: UserProfileEntity)

    /**
     * Deletes a user profile
     * @param userProfile The user profile to delete
     */
    @Delete
    suspend fun delete(userProfile: UserProfileEntity)

    /**
     * Deletes a user profile by ID
     * @param userId The ID of the user to delete
     * @return The number of rows affected
     */
    @Query("DELETE FROM user_profiles WHERE userId = :userId")
    suspend fun deleteById(userId: String): Int
}
