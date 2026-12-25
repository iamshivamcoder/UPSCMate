package com.example.upscmate.domain.model.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import java.util.Date

/**
 * Domain model for Topic
 */
data class Topic(
    val id: Long,
    val subjectId: Long,
    val name: String,
    val description: String?,
    val importance: Int,
    val status: TopicStatus,
    val prelimsProgress: Float,
    val mainsProgress: Float,
    val lastStudiedFor: PreparationType?,
    val prelimsRevisionCount: Int,
    val mainsRevisionCount: Int,
    val lastStudied: Date?,
    val createdAt: Date,
    val updatedAt: Date,
    // Added hierarchy fields
    val parentId: Long? = null,
    val level: Int = 1,
    // Added fields for new attribute-based structure
    val subSubtopics: List<SubSubTopic>? = null,
    val content: String? = null,
    val contentJson: String? = null,
    val resourcesJson: String? = null
) {
    val overallProgress: Float
        get() = (prelimsProgress + mainsProgress) / 2

    val isCompleted: Boolean
        get() = prelimsProgress >= 1f && mainsProgress >= 1f

    val needsRevision: Boolean
        get() = (prelimsProgress > 0f || mainsProgress > 0f) && 
               (System.currentTimeMillis() - (lastStudied?.time ?: 0)) > REVISION_THRESHOLD

    companion object {
        private const val REVISION_THRESHOLD = 7 * 24 * 60 * 60 * 1000L // 7 days in milliseconds
    }
}

/**
* Represents a Sub-subtopic with attributes (new format)
*/
data class SubSubTopic(
    val id: String,
    val name: String,
    val attributes: List<String>? = null
)

/**
 * Represents progress for different preparation types
 */
data class TopicProgress(
    val prelimsProgress: Float,
    val mainsProgress: Float,
    val lastStudiedFor: PreparationType?
)