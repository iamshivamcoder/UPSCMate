package com.example.upscmate.domain.model.profile

/**
 * Domain model representing a user profile in the application.
 * Contains essential user information required across the app.
 */
data class UserProfile(
    val userId: String,  // Firebase UID or custom ID
    val name: String,
    val email: String,
    val photoUrl: String? = null,
    val joinDate: Long = System.currentTimeMillis(),
    val lastActive: Long = System.currentTimeMillis(),
    
    // Additional UPSC-specific fields
    val examType: String? = null, // "Civil Services", "State Services", etc.
    val targetYear: Int? = null,  // Target exam year
    val attemptNumber: Int? = null, // Which attempt (1st, 2nd, etc.)
    val optionalSubject: String? = null, // Optional subject choice
    val preparationStage: String? = "Beginner", // Beginner, Intermediate, Advanced
    val dailyGoalMinutes: Int = 120, // Daily study goal in minutes
    val weeklyGoalHours: Int = 14,  // Weekly study goal in hours
    
    // Achievements and progress
    val streakDays: Int = 0,
    val totalStudyHours: Int = 0,
    val questionsAttempted: Int = 0,
    val testsCompleted: Int = 0,
    
    // User preferences and settings
    val notificationsEnabled: Boolean = true,
    val dailyReminderTime: String? = "08:00", // Time for daily reminders
    val weeklyReportEnabled: Boolean = true,
    
    // Theme and appearance
    val darkModeEnabled: Boolean = false,
    val appTheme: String = "Default" // Default, Focus, Study, Dark
)