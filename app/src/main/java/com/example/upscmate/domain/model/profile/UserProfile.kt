package com.example.upscmate.domain.model.profile

data class UserProfile(
    val userId: String,
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLogin: Long? = System.currentTimeMillis(),
    val bio: String? = null,
    val phoneNumber: String? = null,
    val examType: String? = null,
    val targetYear: Int? = null,
    val attemptNumber: Int? = null,
    val optionalSubject: String? = null,
    val preparationStage: String = "beginner",
    val dailyGoalMinutes: Int = 0,
    val weeklyGoalHours: Int = 0,
    val streakDays: Int = 0,
    val totalStudyHours: Int = 0,
    val questionsAttempted: Int = 0,
    val testsCompleted: Int = 0,
    val notificationsEnabled: Boolean = true,
    val dailyReminderTime: String? = null,
    val weeklyReportEnabled: Boolean = false,
    val darkModeEnabled: Boolean = false,
    val appTheme: String = "system"
)
