package com.example.upscmate.ui.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Content from UiUserProfile.kt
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

// Content from UiResourceModels.kt
enum class ResourceType {
    BOOK, PDF, VIDEO, WEBSITE, NOTES, PRACTICE_SET, ARTICLE
}

data class UiResource(
    val id: String,
    val title: String,
    val description: String,
    val subject: String,
    val type: ResourceType,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false
)

data class UiResourceDetail(
    val id: String,
    val title: String,
    val description: String,
    val subject: String,
    val type: ResourceType,
    val content: String,
    val author: String? = null,
    val dateAdded: Long,
    val lastModified: Long,
    val tags: List<String> = emptyList(),
    val relatedResources: List<String> = emptyList(),
    val downloads: Int = 0,
    val views: Int = 0,
    val rating: Float = 0f,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val fileSize: Long? = null,
    val downloadUrl: String? = null,
    val readTimeMinutes: Int? = null
)

// Utility functions for resource-related functionality
object ResourceUtils {
    fun getResourceTypeIcon(resourceType: ResourceType): Any {
        // Here we would return appropriate icon based on resource type
        return resourceType.name.lowercase()
    }

    fun formatFileSize(bytes: Long?): String {
        if (bytes == null) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format("%.1f MB", mb)
            kb >= 1.0 -> String.format("%.1f KB", kb)
            else -> String.format("%d bytes", bytes)
        }
    }
}

// Content from UiSyllabusModels.kt
enum class NodeType {
    GS_PAPER,
    SUBJECT,
    CHAPTER,
    TOPIC,
    SUBTOPIC
}

data class UiSubject(
    val subjectId: String,
    val gsPaperId: String,
    val name: String,
    var progress: Float = 0f,
    var isCompleted: Boolean = false
)

data class UiChapter(
    val chapterId: String,
    val subjectId: String,
    val name: String,
    var progress: Float = 0f,
    var isCompleted: Boolean = false
)

data class UiTopic(
    val topicId: String,
    val chapterId: String,
    val name: String,
    var progress: Float = 0f,
    var isCompleted: Boolean = false
)

data class TopicGroupItem(
    val id: Long,
    val title: String,
    val description: String? = null,
    val progress: Float = 0f,
    val subtopics: List<String> = emptyList()
)

/**
 * Represents a section in the syllabus UI with its topics
 */
data class SectionData(
    val title: String,
    val topics: List<TopicData>
)

/**
 * Represents a topic in the syllabus UI with its subtopics
 */
data class TopicData(
    val title: String,
    val subtopics: List<String>,
    val topicId: Long,
    val progress: Float = 0f,
    val isCompleted: Boolean = false,
    val subtopicIds: List<Long> = emptyList(),
    val subtopicCompleted: List<Boolean> = emptyList()
)
