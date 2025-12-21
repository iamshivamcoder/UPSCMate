package com.example.upscmate.domain.model.progress

/**
 * Domain model representing a summary of user's progress across all UPSC preparation areas
 */
data class ProgressSummary(
    val overallProgress: Float, // 0.0 to 1.0
    val prelimsProgress: Float, // 0.0 to 1.0
    val mainsProgress: Float,   // 0.0 to 1.0
    val optionalProgress: Float, // 0.0 to 1.0
    val totalTopics: Int,
    val completedTopics: Int,
    val currentStreak: Int,
    val weeklyStudyHours: Float = 0f,
    val weeklyHoursList: List<Float> = emptyList(),
    val subjectProgress: Map<String, Float> = emptyMap()
)