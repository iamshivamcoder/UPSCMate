package com.example.upscmate.ui.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UiUserProfile(
    val userId: String = "",
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
    val createdAt: Long = 0L,
    val lastLogin: Long = 0L,
    val bio: String? = null,
    val phoneNumber: String? = null,
    val examType: String? = null,
    val targetYear: Int? = null,
    val attemptNumber: Int? = null,
    val optionalSubject: String? = null,
    val preparationStage: String? = null,
    val dailyGoalMinutes: Int = 0,
    val weeklyGoalHours: Int = 0,
    val streakDays: Int = 0,
    val totalStudyHours: Double = 0.0,
    val questionsAttempted: Int = 0,
    val testsCompleted: Int = 0
) : Parcelable