package com.example.upscmate.ui.viewmodel.syllabus

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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
                android.util.Log.d(TAG, "Updating topic progress for '$topicName' to $progress")
                
                // This uses the public API of the ViewModel
                viewModel.updateTopicProgressByName(topicName, progress)
                
                android.util.Log.d(TAG, "Update for '$topicName' completed")
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Error updating topic: $topicName", e)
            }
        }
    }
}