package com.example.upscmate.ui.model

data class UiUserProfile(
    val id: Int = 1,  
    val name: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val joinDate: Long = System.currentTimeMillis(),
    val lastActive: Long = System.currentTimeMillis(),
    val examType: String? = null,
    val targetYear: Int? = null,
    val attemptNumber: Int? = null,
    val optionalSubject: String? = null,
    val preparationStage: String? = "Beginner",
    val dailyGoalMinutes: Int = 120,
    val weeklyGoalHours: Int = 14,
    val streakDays: Int = 0,
    val totalStudyHours: Int = 0,
    val questionsAttempted: Int = 0,
    val testsCompleted: Int = 0
)