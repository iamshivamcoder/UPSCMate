package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType

sealed class SyllabusEvent {
    // Progress events
    data class UpdateProgress(
        val topicId: Long,
        val preparationType: PreparationType,
        val progress: Float
    ) : SyllabusEvent()

    // Selection events
    data class SelectPreparationType(val type: PreparationType) : SyllabusEvent()
    data class SelectSubject(val subjectId: Long?) : SyllabusEvent()

    // Status events
    object RefreshTopics : SyllabusEvent()
    object ClearError : SyllabusEvent()
    object InitializeSyllabus : SyllabusEvent()
    object UpdateSyllabusFromJson : SyllabusEvent()

    // Topic events
    data class MarkTopicStudied(val topicId: Long) : SyllabusEvent()
    data class MarkTopicCompleted(val topicId: Long) : SyllabusEvent()

    // Navigation events
    data class NavigateToChapter(val subjectId: Long) : SyllabusEvent()
    data class NavigateToTopic(val chapterId: Long) : SyllabusEvent()
    data class NavigateToSubtopic(val topicId: Long) : SyllabusEvent()
    data class NavigateBack(val targetLevel: Int? = null) : SyllabusEvent()

    // Subject-specific syllabus update
    data class UpdateSyllabusFromJsonForSubject(val subjectId: Long) : SyllabusEvent()

    // Loading and message events
    data class SetLoading(val isLoading: Boolean, val message: String? = null) : SyllabusEvent()
    data class SetMessage(val message: String) : SyllabusEvent() 
    data class SetError(val error: String) : SyllabusEvent()
    data class ScheduleRevision(val topicId: Long, val confidence: Float) : SyllabusEvent()
}

data class SyllabusError(
    val message: String,
    val type: ErrorType = ErrorType.GENERIC
) {
    enum class ErrorType {
        GENERIC,
        NETWORK,
        DATABASE,
        VALIDATION
    }
}