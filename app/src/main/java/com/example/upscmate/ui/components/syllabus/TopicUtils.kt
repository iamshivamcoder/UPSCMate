package com.example.upscmate.ui.components.syllabus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Helper object for syllabus topic operations
 */
object TopicUtils {
    /**
     * Logger tag for consistent logging
     */
    private const val TAG = "TopicUtils"

    /**
     * Gets the progress for a topic from the ViewModel
     */
    @Composable
    fun getTopicProgress(
        viewModel: SyllabusViewModel?,
        topicName: String,
        defaultValue: Float = 0f
    ): Float {
        if (viewModel == null) return defaultValue

        // Get progress from progress map
        val progressMap by viewModel.topicProgressMap.collectAsState()
        
        // State to hold the topic
        var topic by remember { mutableStateOf<Topic?>(null) }
        
        // Fetch topic in a LaunchedEffect
        LaunchedEffect(topicName) {
            android.util.Log.d(TAG, "Looking up topic: $topicName")
            topic = withContext(Dispatchers.IO) {
                viewModel.getTopicByName(topicName)
            }
            if (topic != null) {
                android.util.Log.d(TAG, "Found topic: $topicName with ID: ${topic!!.id}")
            } else {
                android.util.Log.d(TAG, "Topic not found: $topicName")
            }
        }
        
        // Use topic info if available
        return if (topic != null) {
            val progress = progressMap[topic!!.id] ?: topic!!.overallProgress
            android.util.Log.d(TAG, "Topic '$topicName' has progress: $progress")
            progress
        } else {
            defaultValue
        }
    }
}