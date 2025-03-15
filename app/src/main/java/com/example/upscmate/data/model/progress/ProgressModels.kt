package com.example.upscmate.data.model.progress

/**
 * Basic progress data model for displaying progress in UI components
 */
data class ProgressData(
    val totalTopics: Int,
    val completedTopics: Int,
    val progress: Float,
    val category: String
)

/**
 * Subject progress data with more detailed information
 */
data class SubjectProgressData(
    val id: Long,
    val name: String,
    val totalTopics: Int,
    val completedTopics: Int,
    val progress: Float,
    val category: String
)