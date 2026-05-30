package com.example.upscmate.ui.viewmodel.profile

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable

// Models for the analytics screen UI state
@Immutable
sealed class AnalyticsUiState {
    object Loading : AnalyticsUiState()
    object Success : AnalyticsUiState()
    data class Error(val message: String) : AnalyticsUiState()
}

enum class TimePeriod {
    WEEK, MONTH, YEAR
}

/**
 * Model for tracking progress in a specific subject
 */
@Stable
data class SubjectProgress(
    val subjectName: String,
    val progress: Float // 0.0 to 1.0
)

@Stable
data class StudyGoal(
    val description: String,
    val progress: Float // 0.0 to 1.0
)

@Stable
data class StudyMethodStats(
    val activeRecallPerformance: String = "",
    val spacedRepetitionStatus: String = "",
    val flashcardCompletion: String = ""
)

/**
 * Extended study statistics with additional fields needed for analytics
 */
data class ExtendedStudyStats(
    // Base fields from StudyPatternStats
    val totalSessions: Int = 0,
    val totalFocusTime: Int = 0,
    val averageSessionDuration: Int = 0,
    val mostProductiveTimeOfDay: String = "",
    val totalDaysStudied: Int = 0,
    val streakDays: Int = 0,
    val averageSessionsPerDay: Float = 0f,
    
    // Extended fields for analytics
    val dailyStats: Map<String, Float> = emptyMap(),
    val growthPercentage: Int = 0
)