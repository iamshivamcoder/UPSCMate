package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.util.Date

/**
 * Manages UI state updates for the Syllabus screen
 * Extracted from SyllabusViewModel to reduce complexity
 */
class SyllabusUiStateManager {
    private val TAG = "SyllabusUiStateManager"
    
    private val _uiState = MutableStateFlow(SyllabusUiState())
    val uiState: StateFlow<SyllabusUiState> = _uiState.asStateFlow()
    
    /**
     * Set loading state
     */
    fun setLoading(isLoading: Boolean) {
        _uiState.update { it.copy(isLoading = isLoading) }
        logDebug("Set loading state to $isLoading")
    }
    
    /**
     * Set loading state with a message
     */
    fun setLoading(isLoading: Boolean, message: String?) {
        _uiState.update { 
            it.copy(
                isLoading = isLoading,
                message = message
            ) 
        }
        logDebug("Set loading state to $isLoading with message: $message")
    }
    
    /**
     * Set error message
     */
    fun setError(error: String?) {
        _uiState.update { it.copy(error = error) }
        if (error != null) {
            logError("Error set: $error")
        }
    }
    
    /**
     * Set informational message
     */
    fun setMessage(message: String?) {
        _uiState.update { it.copy(message = message) }
        logDebug("Message set: $message")
    }
    
    /**
     * Update topics list with new topics
     */
    fun setTopics(topics: List<TopicWithProgress>) {
        _uiState.update { 
            it.copy(
                topics = topics,
                isLoading = false
            )
        }
        logDebug("Updated topics list with ${topics.size} items")
    }
    
    /**
     * Set current subject
     */
    fun setSubject(subject: SubjectEntity?) {
        _uiState.update { it.copy(subject = subject) }
        logDebug("Set current subject to ${subject?.name}")
    }
    
    /**
     * Set current subject ID
     */
    fun setSubjectId(subjectId: Long?) {
        _uiState.update { it.copy(subjectId = subjectId) }
        logDebug("Set subject ID to $subjectId")
    }
    
    /**
     * Update navigation level and current topic ID
     */
    fun navigateToSubtopic(topicId: Long) {
        _uiState.update { 
            it.copy(
                currentTopicId = topicId,
                currentLevel = 3
            )
        }
        logDebug("Navigated to subtopic with ID: $topicId")
    }
    
    /**
     * Navigate back to a specific level
     */
    fun navigateBack(targetLevel: Int? = null) {
        _uiState.update {
            it.copy(
                currentLevel = targetLevel ?: (it.currentLevel - 1).coerceAtLeast(0),
                currentTopicId = if (targetLevel == 3) it.currentTopicId else null
            )
        }
        logDebug("Navigated back to level: ${targetLevel ?: (_uiState.value.currentLevel - 1).coerceAtLeast(0)}")
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
        logDebug("Cleared error message")
    }
    
    /**
     * Reset all state when selecting a new subject
     */
    fun clearTopicsForNewSubject(subjectId: Long) {
        _uiState.update {
            it.copy(
                subjectId = subjectId,
                isLoading = true,
                topics = emptyList()
            )
        }
        logDebug("Cleared topics for new subject ID: $subjectId")
    }
    
    /**
     * Update topic progress in the UI state
     */
    fun updateTopicProgress(
        topicId: Long,
        progress: Float,
        preparationType: PreparationType
    ) {
        _uiState.update { state ->
            val updatedTopics = state.topics.map { topicWithProgress ->
                if (topicWithProgress.topic.id == topicId) {
                    when (preparationType) {
                        PreparationType.PRELIMS -> topicWithProgress.copy(
                            prelimsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                prelimsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                        PreparationType.MAINS -> topicWithProgress.copy(
                            mainsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                mainsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                        PreparationType.BOTH -> topicWithProgress.copy(
                            prelimsProgress = progress,
                            mainsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                prelimsProgress = progress,
                                mainsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                    }
                } else topicWithProgress
            }
            
            state.copy(topics = updatedTopics)
        }
        logDebug("Updated progress for topic $topicId to $progress")
    }
    
    /**
     * Set preparation type
     */
    fun setPreparationType(type: PreparationType) {
        _uiState.update { it.copy(selectedType = type) }
        logDebug("Set preparation type to $type")
    }
    
    /**
     * Toggle expanded status for a topic
     */
    fun toggleExpanded(topicId: Long) {
        _uiState.update { state ->
            val expandedIds = state.expandedTopicIds.toMutableSet()
            if (topicId in expandedIds) {
                expandedIds.remove(topicId)
            } else {
                expandedIds.add(topicId)
            }
            state.copy(expandedTopicIds = expandedIds)
        }
        logDebug("Toggled expanded state for topic $topicId")
    }
    
    /**
     * Show or hide subtopics
     */
    fun setShowSubtopics(show: Boolean) {
        _uiState.update { it.copy(showSubtopics = show) }
        logDebug("Set show subtopics to $show")
    }
    
    /**
     * Update complete UI state
     */
    fun updateState(update: (SyllabusUiState) -> SyllabusUiState) {
        _uiState.update { update(it) }
        logDebug("Updated UI state with custom update function")
    }
    
    // Logging helper functions
    private fun logDebug(message: String) {
        Timber.tag(TAG).d(message)
    }
    
    private fun logError(message: String, error: Throwable? = null) {
        if (error != null) {
            Timber.tag(TAG).e(error, message)
        } else {
            Timber.tag(TAG).e(message)
        }
    }
    
    private fun logWarning(message: String) {
        Timber.tag(TAG).w(message)
    }
}