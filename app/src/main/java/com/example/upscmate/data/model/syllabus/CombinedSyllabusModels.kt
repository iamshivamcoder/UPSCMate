package com.example.upscmate.data.model.syllabus

import kotlinx.serialization.Serializable

// SubjectType enum
/**
 * Represents the type of a subject in the UPSC syllabus.
 */
enum class SubjectType {
    /** Preliminary exam subjects */
    PRELIMINARY,

    /** Mains exam subjects */
    MAINS,

    /** Optional subjects for mains exam */
    OPTIONAL
}

/**
 * Represents AI recommendations for syllabus progress
 */
@Serializable
data class SyllabusRecommendation(
    val strengthAreas: List<String>,
    val recommendedTopics: List<RecommendedTopic>,
    val studyStrategy: String,
    val topicConnections: String
)

/**
 * Represents a topic recommended by AI with reasoning
 */
@Serializable
data class RecommendedTopic(
    val name: String,
    val reason: String
)
