package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType

sealed class SyllabusEvent {
    data class UpdateProgress(
        val topicId: Long,
        val preparationType: PreparationType,
        val progress: Float
    ) : SyllabusEvent()
    
    data class SelectSubject(val subjectId: Long) : SyllabusEvent()
    
    data class SelectPreparationType(val type: PreparationType) : SyllabusEvent()
    
    data class MarkTopicStudied(val topicId: Long) : SyllabusEvent()
    
    data class MarkTopicCompleted(val topicId: Long) : SyllabusEvent()
    
    object RefreshTopics : SyllabusEvent()
    
    object InitializeSyllabus : SyllabusEvent()
    
    object ClearError : SyllabusEvent()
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