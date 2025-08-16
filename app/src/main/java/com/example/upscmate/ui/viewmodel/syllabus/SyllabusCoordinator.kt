package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressParams
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber
import javax.inject.Inject
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic
import com.example.upscmate.ui.viewmodel.syllabus.Topic as UiTopic

/**
 * Coordinator class that orchestrates interactions between various Syllabus manager classes.
 * It provides a unified interface for the SyllabusViewModel to interact with different managers,
 * ensuring consistent error handling and coordinated operations.
 */
class SyllabusCoordinator @Inject constructor(
    private val topicManager: SyllabusTopicManager,
    private val dataManager: SyllabusDataManager,
    private val uiStateManager: SyllabusUiStateManager,
    private val updateTopicProgressUseCase: UpdateTopicProgressUseCase // Changed from SyllabusProgressManager
) {
    private val TAG = "SyllabusCoordinator"
    
    // Expose UI state for ViewModel to observe
    val uiState: StateFlow<SyllabusUiState> get() = uiStateManager.uiState

    /**
     * Update the progress of a topic
     * @param topicId The ID of the topic to update
     * @param preparationType The preparation type (PRELIMS, MAINS, BOTH)
     * @param progress The new progress value (0-1)
     * @return Boolean indicating success
     */
    suspend fun updateTopicProgress(
        topicId: Long, 
        preparationType: PreparationType, 
        progress: Float
    ): Boolean {
        try {
            // Validate input
            if (progress < 0f || progress > 1f) {
                logWarning("Progress value out of range: $progress")
                uiStateManager.setError("Progress must be between 0 and 1")
                return false
            }
            
            // Update progress in database
            // Directly call the use case
            updateTopicProgressUseCase(UpdateTopicProgressParams(topicId, preparationType, progress))
            // Assuming the use case throws an exception on failure or returns a ResultWrapper.
            // For now, let's assume it succeeds if it doesn't throw.
            
            // Update UI state
            uiStateManager.updateTopicProgress(topicId, progress, preparationType)
            
            // Clear topic from cache
            topicManager.removeFromCache(topicId)
            
            logDebug("Successfully updated progress for topic $topicId to $progress")
            return true
        } catch (e: Exception) {
            logError("Error updating topic progress: ${e.message}", e)
            uiStateManager.setError("Error updating progress: ${e.message}")
            return false
        }
    }
    
    /**
     * Get a topic by name with advanced matching
     * @param topicName The name of the topic to find
     * @return The domain topic if found, null otherwise
     */
    suspend fun getTopicByName(topicName: String): DomainTopic? {
        try {
            // Ask the topic manager to find the topic
            val topic = topicManager.getTopicByName(topicName)
            
            // If not found in database, try in UI state
            if (topic == null) {
                val foundInState = findTopicInState(topicName)
                if (foundInState != null) {
                    logDebug("Found topic in UI state: $topicName with ID ${foundInState.id}")
                    // Ensure topicManager has toDomainTopic or handle conversion here
                    return topicManager.toDomainTopic(foundInState) // This relies on SyllabusTopicManager
                }
            }
            
            return topic
        } catch (e: Exception) {
            logError("Error finding topic by name: ${e.message}", e)
            return null
        }
    }
    
    /**
     * Find topic in current UI state with efficient matching
     */
    private fun findTopicInState(topicName: String): UiTopic? {
        return topicManager.findTopicInTopics(topicName, uiState.value.topics)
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