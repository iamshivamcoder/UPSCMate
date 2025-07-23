package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressParams
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

/**
 * Manages progress tracking and updates for syllabus topics
 * Extracted from SyllabusViewModel to reduce complexity
 */
class SyllabusProgressManager(
    private val updateTopicProgressUseCase: UpdateTopicProgressUseCase,
    private val topicManager: SyllabusTopicManager,
    private val errorLogger: ErrorLogger
) {
    private val TAG = "SyllabusProgressManager"
    
    private val _topicProgressMap = MutableStateFlow<Map<Long, Float>>(emptyMap())
    val topicProgressMap: StateFlow<Map<Long, Float>> = _topicProgressMap.asStateFlow()
    
    /**
     * Update progress in local map
     */
    fun updateLocalProgress(topicId: Long, progress: Float) {
        _topicProgressMap.value = _topicProgressMap.value.toMutableMap().apply {
            put(topicId, progress)
        }
        logDebug("Updated local progress map for topic $topicId: $progress")
    }
    
    /**
     * Update topic progress in database
     * @return Boolean indicating success of the operation
     */
    suspend fun updateProgress(
        topicId: Long,
        preparationType: PreparationType,
        progress: Float
    ): Boolean {
        val params = UpdateTopicProgressParams(
            topicId = topicId,
            preparationType = preparationType,
            progress = progress
        )
        
        logDebug("Updating database progress for topic $topicId: $progress")
        val success = updateTopicProgressUseCase(params)
        
        if (success) {
            // Update local cache
            updateLocalProgress(topicId, progress)
            
            // Clear topic from cache to ensure fresh data on next access
            topicManager.removeFromCache(topicId)
            logDebug("Successfully updated progress in database")
        } else {
            logError("Failed to update progress in database for topic $topicId")
        }
        
        return success
    }
    
    /**
     * Get current progress for a topic from the map
     */
    fun getProgress(topicId: Long): Float {
        return _topicProgressMap.value[topicId] ?: 0f
    }
    
    /**
     * Check if a topic has any progress
     */
    fun hasProgress(topicId: Long): Boolean {
        return (_topicProgressMap.value[topicId] ?: 0f) > 0f
    }
    
    /**
     * Clear progress map
     */
    fun clearProgressMap() {
        _topicProgressMap.value = emptyMap()
        logDebug("Cleared progress map")
    }
    
    /**
     * Bulk update multiple topic progress values
     */
    fun bulkUpdateProgress(progressMap: Map<Long, Float>) {
        _topicProgressMap.value = _topicProgressMap.value.toMutableMap().apply {
            putAll(progressMap)
        }
        logDebug("Bulk updated progress map with ${progressMap.size} items")
    }
    
    // Logging helper functions
    private fun logDebug(message: String) {
        Timber.tag(TAG).d(message)
    }
    
    private fun logError(message: String, error: Throwable? = null) {
        if (error != null) {
            errorLogger.logError(error)
            Timber.tag(TAG).e(error, message)
        } else {
            Timber.tag(TAG).e(message)
        }
    }
}