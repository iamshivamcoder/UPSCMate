package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.domain.model.Topic as DomainTopic

/**
 * Represents the UI state for the syllabus screen
 */
data class SyllabusUiState(
    val subjectId: Long? = null,
    val selectedType: PreparationType = PreparationType.PRELIMS,
    val topics: List<TopicWithProgress> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val subject: SubjectEntity? = null,
    // Hierarchical navigation state
    val currentLevel: Int = 0, // 0=Subject, 1=Chapter, 2=Topic, 3=Subtopic
    val currentChapterId: Long? = null,
    val currentTopicId: Long? = null,
    // Display state
    val showSubtopics: Boolean = false,
    val expandedTopicIds: Set<Long> = emptySet()
)

/**
 * Represents a topic with its progress information
 */
data class TopicWithProgress(
    val topic: Topic,
    val prelimsProgress: Float,
    val mainsProgress: Float,
    val lastStudiedFor: PreparationType?,
    val revisionsDue: Boolean
) {
    companion object {
        /**
         * Factory method to create a TopicWithProgress from a domain model Topic
         */
        fun fromDomainTopic(domainTopic: DomainTopic): TopicWithProgress {
            val syllabusTopicData = Topic(
                id = domainTopic.id,
                subjectId = domainTopic.subjectId,
                name = domainTopic.name,
                description = domainTopic.description,
                importance = domainTopic.importance,
                status = domainTopic.status,
                prelimsProgress = domainTopic.prelimsProgress,
                mainsProgress = domainTopic.mainsProgress,
                lastStudiedFor = domainTopic.lastStudiedFor,
                prelimsRevisionCount = domainTopic.prelimsRevisionCount,
                mainsRevisionCount = domainTopic.mainsRevisionCount,
                lastStudied = domainTopic.lastStudied?.let { java.util.Date(it) },
                createdAt = java.util.Date(domainTopic.createdAt),
                updatedAt = java.util.Date(domainTopic.updatedAt)
            )
            
            return TopicWithProgress(
                topic = syllabusTopicData,
                prelimsProgress = domainTopic.prelimsProgress,
                mainsProgress = domainTopic.mainsProgress,
                lastStudiedFor = domainTopic.lastStudiedFor,
                revisionsDue = false
            )
        }
    }
}