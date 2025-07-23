package com.example.upscmate.data.database.entity.profile

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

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