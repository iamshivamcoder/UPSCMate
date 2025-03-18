package com.example.upscmate.ui.viewmodel.syllabus

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Helper object for syllabus-related operations, providing utilities
 * that work with the SyllabusViewModel
 */
object SyllabusHelper {
    /**
     * Logger tag for consistent logging
     */
    private const val TAG = "SyllabusHelper"
    
    /**
     * Updates a topic's progress by name, with proper error handling and logging
     */
    fun updateTopicProgress(
        viewModel: SyllabusViewModel, 
        topicName: String,
        progress: Float,
        scope: CoroutineScope
    ) {
        scope.launch {
            try {
                Log.d(TAG, "Updating topic progress for '$topicName' to $progress")
                
                // Set up a completion indicator 
                var updateCompleted = false

                // This uses the public API of the ViewModel
                viewModel.updateTopicProgressByName(topicName, progress)
                
                // Wait a moment for updates to propagate
                delay(500)
                
                // Check if the update was applied
                val updatedTopic = viewModel.getTopicByName(topicName)
                if (updatedTopic != null) {
                    val actualProgress = updatedTopic.prelimsProgress
                    updateCompleted = Math.abs(actualProgress - progress) < 0.01f
                }
                
                if (updateCompleted) {
                    Log.d(TAG, "✅ Update for '$topicName' completed and verified")
                } else {
                    Log.d(TAG, "⚠️ Update for '$topicName' may not be complete yet")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error updating topic: $topicName", e)
            }
        }
    }
}