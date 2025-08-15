package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressParams
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages progress updates for syllabus topics by coordinating database changes
 * and cache invalidation.
 */
@Singleton // Added Singleton as it seems to be a shared manager
class SyllabusProgressManager @Inject constructor(
    private val updateTopicProgressUseCase: UpdateTopicProgressUseCase,
    private val topicManager: SyllabusTopicManager,
    private val errorLogger: ErrorLogger
) {
    private val TAG = "SyllabusProgressManager"
    
    /**
     * Update topic progress in the database and invalidate relevant caches.
     * @param topicId The ID of the topic to update.
     * @param preparationType The type of preparation (Prelims, Mains).
     * @param progress The new progress value.
     * @return Boolean indicating success of the database operation.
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
        
        logDebug("Attempting to update progress for topic $topicId ($preparationType) to $progress via use case.")
        val success = try {
            updateTopicProgressUseCase(params)
        } catch (e: Exception) {
            logError("Error calling UpdateTopicProgressUseCase for topic $topicId: ${e.message}", e)
            false
        }
        
        if (success) {
            // Clear the specific topic from SyllabusTopicManager's cache 
            // as its progress details (part of DomainTopic potentially) might be stale.
            topicManager.removeFromCache(topicId) 
            logDebug("Successfully updated progress in database for topic $topicId. Invalidated topic cache.")
        } else {
            logError("Failed to update progress in database for topic $topicId.")
        }
        
        return success
    }
    
    // Logging helper functions
    private fun logDebug(message: String) {
        Timber.tag(TAG).d(message)
    }
    
    private fun logError(message: String, error: Throwable? = null) {
        // Ensure errorLogger is used if available
        error?.let { errorLogger.logError(it, "Error in SyllabusProgressManager: $message") }
        Timber.tag(TAG).e(error, "SyllabusProgressManager: $message")
    }
}
