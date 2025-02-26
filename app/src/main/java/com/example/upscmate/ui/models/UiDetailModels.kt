package com.example.upscmate.ui.models

data class UiPracticeQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctOption: Int,
    val explanation: String,
    val difficulty: QuestionDifficulty,
    val category: String,
    val subject: String,
    val topic: String,
    val subtopic: String? = null,
    val tags: List<String> = emptyList(),
    val previousYearAppearance: String? = null,
    val relatedConcepts: List<String> = emptyList(),
    val userAnswer: Int? = null,
    val isBookmarked: Boolean = false,
    val attemptCount: Int = 0,
    val lastAttempted: Long? = null,
    val timeSpentSeconds: Int = 0
)

data class UiStudyProgress(
    val subject: String,
    val completionPercentage: Float,
    val totalTopics: Int,
    val completedTopics: Int,
    val lastStudied: Long?,
    val weakAreas: List<String>,
    val strongAreas: List<String>,
    val recommendedTopics: List<String>,
    val timeSpentHours: Float,
    val testScores: List<Float>,
    val revisionsDue: Int,
    val streak: Int
)

data class UiNote(
    val id: String,
    val title: String,
    val content: String,
    val subject: String,
    val topic: String,
    val tags: List<String> = emptyList(),
    val createdAt: Long,
    val lastModified: Long,
    val isStarred: Boolean = false,
    val attachments: List<UiAttachment> = emptyList(),
    val relatedResources: List<String> = emptyList(),
    val color: NoteColor = NoteColor.DEFAULT
)

data class UiCurrentAffair(
    val id: String,
    val title: String,
    val content: String,
    val date: Long,
    val source: String,
    val category: CurrentAffairCategory,
    val relevance: List<ExamRelevance>,
    val subjects: List<String>,
    val tags: List<String> = emptyList(),
    val images: List<String> = emptyList(),
    val isBookmarked: Boolean = false,
    val isPremium: Boolean = false
)

data class UiAttachment(
    val id: String,
    val name: String,
    val type: AttachmentType,
    val url: String,
    val size: Long,
    val uploadedAt: Long
)

enum class QuestionDifficulty {
    EASY, MEDIUM, HARD
}

enum class NoteColor {
    DEFAULT, RED, BLUE, GREEN, YELLOW, PURPLE, PINK, ORANGE
}

enum class AttachmentType {
    IMAGE, PDF, DOCUMENT, LINK
}

enum class CurrentAffairCategory {
    POLITY, ECONOMY, ENVIRONMENT, SCIENCE_TECH, INTERNATIONAL, SOCIAL, CULTURE, SECURITY
}

enum class ExamRelevance {
    PRELIMS, MAINS, BOTH, OPTIONAL
}