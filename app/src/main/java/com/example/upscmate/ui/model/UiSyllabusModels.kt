package com.example.upscmate.ui.model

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
    val topicId: Long
)