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
    val dailyGoalMinutes: Int = 120,
    val weeklyGoalHours: Int = 14,
    val streakDays: Int = 0
)