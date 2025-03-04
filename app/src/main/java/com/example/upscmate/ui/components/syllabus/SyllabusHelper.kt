package com.example.upscmate.ui.components.syllabus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Helper class for working with the SyllabusViewModel and topics
 */
object SyllabusHelper {
    /**
     * Helper method to get a topic's ID safely regardless of the model
     * @param topic Can be Topic, TopicEntity, or another model with ID
     * @return The ID if available, or null
     */
    fun getTopicId(topic: Any?): Long? {
        return when (topic) {
            is com.example.upscmate.domain.model.syllabus.Topic -> topic.id
            is com.example.upscmate.data.database.entity.syllabus.TopicEntity -> topic.id
            else -> null
        }
    }
    
    /**
     * This is a patch for the SyllabusComponents.kt - adding this property to match expected usage
     */
    val Topic.topicId: Long
        get() = this.id
    
    /**
     * Another helper property to match expected usage for a Topic
     */
    val Topic.progress: Float
        get() = this.overallProgress
    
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
                android.util.Log.d("SyllabusHelper", "Updating topic progress for '$topicName' to $progress")
                viewModel.updateTopicProgressByName(topicName, progress)
                android.util.Log.d("SyllabusHelper", "Update for '$topicName' completed")
            } catch (e: Exception) {
                android.util.Log.e("SyllabusHelper", "Error updating topic: $topicName", e)
            }
        }
    }
}