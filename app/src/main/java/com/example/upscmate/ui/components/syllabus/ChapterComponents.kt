package com.example.upscmate.ui.components.syllabus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Components for displaying syllabus chapter structures and topic hierarchies
 */

@Composable
fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    viewModel: SyllabusViewModel? = null,
    onSubtopicClick: ((String, String) -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    var selectedSubtopic by remember { mutableStateOf<String?>(null) }
    var selectedTopicId by remember { mutableStateOf<Long?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val topicProgressMap by viewModel?.topicProgressMap?.collectAsState() ?: remember { mutableStateOf(emptyMap<Long, Float>()) }
    val subtopicProgress = remember { mutableStateMapOf<String, Float>() }

    LaunchedEffect(topicProgressMap) {
        topics.forEach { (topicName, subtopics) ->
            coroutineScope.launch {
                val topic = viewModel?.getTopicByName(topicName)
                if (topic != null) {
                    val progress = topicProgressMap[topic.id] ?: 0f
                    subtopics.forEach { subtopic ->
                        subtopicProgress[subtopic] = progress
                    }
                }
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chapterName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ThemeConfig.AppColors.study,
                    fontWeight = FontWeight.Bold
                )

                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = ThemeConfig.AppColors.study,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    topics.forEach { (topic, subtopics) ->
                        TopicGroup(
                            topicName = topic,
                            subtopics = subtopics,
                            subtopicProgress = subtopicProgress,
                            onSubtopicClick = { subtopic, topicId ->
                                if (onSubtopicClick != null) {
                                    onSubtopicClick(topic, subtopic)
                                } else {
                                    selectedSubtopic = subtopic
                                    selectedTopicId = topicId
                                }
                            },
                            viewModel = viewModel,
                            coroutineScope = coroutineScope
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    if (onSubtopicClick == null && selectedSubtopic != null && selectedTopicId != null) {
        val currentProgress = subtopicProgress[selectedSubtopic] ?: 0f

        TopicProgressTracker(
            topicName = selectedSubtopic!!,
            currentProgress = currentProgress,
            onDismiss = {
                selectedSubtopic = null
                selectedTopicId = null
            },
            onProgressSelected = { progress: Float ->
                subtopicProgress[selectedSubtopic!!] = progress

                viewModel?.let { vm ->
                    selectedTopicId?.let { _ ->
                        val mainTopic = selectedSubtopic!!.substringBefore(':')

                        coroutineScope.launch {
                            try {
                                // Get topic by name and update progress
                                vm.getTopicByName(mainTopic)
                                vm.updateTopicProgressByName(mainTopic, progress)

                                // Refresh topics to ensure UI is updated with the latest progress
                                vm.onEvent(SyllabusEvent.RefreshTopics)
                            } catch (e: Exception) {
                                android.util.Log.e("SyllabusTracking", "Error updating topic: ${e.message}")
                            }
                        }
                    }
                }

                selectedSubtopic = null
                selectedTopicId = null
            }
        )
    }
}

@Composable
fun TopicGroup(
    topicName: String,
    subtopics: List<String>,
    subtopicProgress: SnapshotStateMap<String, Float>,
    onSubtopicClick: (String, Long) -> Unit,
    viewModel: SyllabusViewModel? = null,
    coroutineScope: CoroutineScope
) {
    var isExpanded by remember { mutableStateOf(true) }
    val topicProgressMap by viewModel?.topicProgressMap?.collectAsState() ?: remember { mutableStateOf(emptyMap<Long, Float>()) }
    var topic by remember { mutableStateOf<Topic?>(null) }
    val topicId = remember(topic) { topic?.id ?: topicName.hashCode().toLong() }

    LaunchedEffect(topicName, topicId) {
        android.util.Log.d("TopicGroup", "Displaying topic: $topicName with ID: $topicId")

        coroutineScope.launch {
            val loadedTopic = viewModel?.getTopicByName(topicName)
            topic = loadedTopic

            if (loadedTopic != null) {
                val progress = loadedTopic.overallProgress
                android.util.Log.d("TopicGroup", "Found in database with progress: $progress")
            }
            else {
                android.util.Log.d("TopicGroup", "Not found in database, using hash ID")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f))
            .padding(12.dp)
    ) {
        // Topic header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = topicName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            Icon(
                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Subtopics list
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subtopics.forEach { subtopic ->
                    val topicProgress = topic?.let {
                        topicProgressMap[it.id] ?: it.overallProgress
                    } ?: 0f

                    SubtopicProgressItem(
                        subtopicName = subtopic,
                        progress = subtopicProgress[subtopic] ?: topicProgress,
                        onClick = { onSubtopicClick(subtopic, topicId) }
                    )
                }
            }
        }
    }
}

@Composable
fun SubtopicProgressItem(
    subtopicName: String,
    progress: Float,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = subtopicName,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

