package com.example.upscmate.data.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Originally from UserProfileEntity.kt
@Entity(
    tableName = "user_profiles",
    indices = [Index("email", unique = true)]
)
data class UserProfileEntity(
    @PrimaryKey
    val userId: String,  // Firebase UID or custom ID
    val name: String,
    val email: String,
    val photoUrl: String?,
    val joinDate: Long = System.currentTimeMillis(),
    val lastActive: Long = System.currentTimeMillis(),
    
    // UPSC-specific fields
    val examType: String? = null,
    val targetYear: Int? = null,
    val attemptNumber: Int? = null,
    val optionalSubject: String? = null,
    val preparationStage: String? = "Beginner",
    val dailyGoalMinutes: Int = 120,
    val weeklyGoalHours: Int = 14,
    
    // Achievements and progress
    val streakDays: Int = 0,
    val totalStudyHours: Int = 0,
    val questionsAttempted: Int = 0,
    val testsCompleted: Int = 0,
    
    // Preferences (most preferences will be stored in UserPreferencesEntity)
    val notificationsEnabled: Boolean = true,
    val dailyReminderTime: String? = "08:00",
    val weeklyReportEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val appTheme: String = "Default"
)

// Originally from UserPreferencesEntity.kt
@Entity(
    tableName = "user_preferences",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId"),
        Index(value = ["category", "prefKey"])
    ]
)
data class UserPreferencesEntity(
    @PrimaryKey(autoGenerate = true)
    val prefId: Long = 0,
    val userId: String,
    val category: String,
    
    @ColumnInfo(name = "prefKey")
    val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)

// Originally from UserWithPreferences.kt
data class UserWithPreferences(
    @Embedded val profile: UserProfileEntity,
    @Relation(
        parentColumn = "userId",
        entityColumn = "userId"
    )
    val preferences: List<UserPreferencesEntity>
)


// Originally from UserProfileDao.kt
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

// Originally from UserPreferencesDao.kt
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

// Originally from ProfileDao.kt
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
