package com.example.upscmate.ui.components.syllabus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.upscmate.domain.model.syllabus.Topic // Domain Model
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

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

        val uiState by viewModel.uiState.collectAsState()
        var domainTopicState by remember { mutableStateOf<Topic?>(null) } // This is DomainTopic?

        LaunchedEffect(topicName, viewModel) {
            Timber.tag(TAG).d("Looking up topic: $topicName")
            domainTopicState = withContext(Dispatchers.IO) {
                viewModel.getTopicByName(topicName) // Returns DomainTopic?
            }
            if (domainTopicState != null) {
                Timber.tag(TAG).d("Found topic: $topicName with ID: ${domainTopicState?.id ?: ""}")
                Timber.tag(TAG).d("Found topic: $topicName with ID: ${requireNotNull(domainTopicState).id}")
            } else {
                Timber.tag(TAG).d("Topic not found: $topicName")
            }
        }

        return domainTopicState?.let { currentDomainTopic ->
            val progressData = uiState.topics.find { it.topic.id == currentDomainTopic.id }
            val progress = progressData?.let { (it.prelimsProgress + it.mainsProgress) / 2f }
                             ?: currentDomainTopic.overallProgress // Fallback to domain topic's calculation
            Timber.tag(TAG).d("Topic '$topicName' has progress: $progress")
            progress
        } ?: defaultValue
    }
}