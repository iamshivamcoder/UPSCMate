package com.example.upscmate.data.model.models

sealed interface StudyUiState {
    data object Loading : StudyUiState
    data object Idle : StudyUiState
    data class ActiveSession(
        val sessionId: Long,
        val startTime: Long,
        val duration: Int,
        val topicIds: List<Long>
    ) : StudyUiState
    data class Error(val message: String) : StudyUiState
}