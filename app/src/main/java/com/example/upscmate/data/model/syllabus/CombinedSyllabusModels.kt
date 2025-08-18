package com.example.upscmate.data.model.syllabus

import kotlinx.serialization.Serializable

// From SyllabusContent.kt
data class Subject(
    val title: String,
    val sections: List<Section>,
    val description: String,
    val tags: List<String> = emptyList()
)

data class Section(
    val title: String,
    val topics: List<Topic>,
    val description: String
)

data class Topic(
    val id: Long = 0,  
    val title: String,
    val subtopics: List<Subtopic>,
    val description: String,
    val keyPoints: List<String> = emptyList(),
    val progress: Float = 0f  
)

data class Subtopic(
    val title: String,
    val content: List<String>,
    val concepts: List<String> = emptyList(),
    val examples: List<String> = emptyList()
)

// From SubjectType.kt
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

// From SyllabusRecommendation.kt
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
