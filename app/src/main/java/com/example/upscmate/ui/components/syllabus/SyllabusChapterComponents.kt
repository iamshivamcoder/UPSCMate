package com.example.upscmate.ui.components.syllabus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.upscmate.ui.theme.BackwardCompatColors
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.launch

@Composable
fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    viewModel: SyllabusViewModel? = null,
    onSubtopicClick: ((String, String) -> Unit)? = null
) {
    // Start with all sections collapsed
    var isExpanded by remember { mutableStateOf(false) }
    var selectedSubtopic by remember { mutableStateOf<String?>(null) }
    var selectedTopicId by remember { mutableStateOf<Long?>(null) }
    val coroutineScope = rememberCoroutineScope()
    // Get progress map from ViewModel
    val topicProgressMap = viewModel?.topicProgressMap?.collectAsState()?.value ?: emptyMap()
    val subtopicProgress = remember { mutableStateMapOf<String, Float>() }
    
    // Update the local progress map whenever the ViewModel's map changes
    LaunchedEffect(topicProgressMap) {
        android.util.Log.d("ChapterSection", "Progress map updated: ${topicProgressMap.size} entries")
        topics.forEach { (topicName, subtopics) ->
            // Try to find matching topicId in database
            coroutineScope.launch {
                val topic = viewModel?.getTopicByName(topicName)
                
                if (topic != null) {
                    // Found in ViewModel, use stored progress
                    val progress = topicProgressMap[topic.id] ?: 0f
                    android.util.Log.d("ChapterSection", "Found topic: $topicName (ID: ${topic.id}) with progress: $progress")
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
            // Chapter header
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
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // Topics list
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
                                // First try to use the direct callback
                                if (onSubtopicClick != null) {
                                    onSubtopicClick(topic, subtopic)
                                } else {
                                    // Fall back to the old behavior
                                    selectedSubtopic = subtopic
                                    selectedTopicId = topicId
                                }
                            },
                            viewModel = viewModel
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
    
    // Progress bottom sheet (only use if onSubtopicClick isn't provided)
    if (onSubtopicClick == null && selectedSubtopic != null && selectedTopicId != null) {
        val currentProgress = subtopicProgress[selectedSubtopic] ?: 0f
        
        TopicProgressBottomSheet(
            onProgressSelected = { progress ->
                subtopicProgress[selectedSubtopic!!] = progress
                
                // Call ViewModel to update the progress in the database
                viewModel?.let { vm ->
                    selectedTopicId?.let { topicId ->
                        // Make sure we are updating a valid topic ID from database
                        val mainTopic = selectedSubtopic!!.substringBefore(':')
                        // Use proper coroutineScope for suspend function call
                        var realTopic: Topic? = null
                        coroutineScope.launch {
                            try {
                                realTopic = vm.getTopicByName(mainTopic)
                                val realTopicId = realTopic?.id ?: topicId
                                // Log debug info
                                android.util.Log.d("SyllabusTracking", "Selected subtopic: $selectedSubtopic")
                                android.util.Log.d("SyllabusTracking", "Actual topic found: ${realTopic != null}")
                                
                                // Use updateTopicProgressByName to update progress
                                vm.updateTopicProgressByName(mainTopic, progress)
                                // Log the update for debugging
                                android.util.Log.d("SyllabusTracking", "Updating topic ID $realTopicId with progress $progress")
                               
                                // Refresh topics to ensure UI is updated with the latest progress
                               vm.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.RefreshTopics)
                            } catch (e: Exception) {
                                android.util.Log.e("SyllabusTracking", "Error updating topic: ${e.message}")
                            }
                        }
                    }
                }
                
                selectedSubtopic = null
                selectedTopicId = null
            },
            onDismiss = { 
                selectedSubtopic = null 
                selectedTopicId = null
            }
        )
    }
}

@Composable
private fun TopicGroup(
    topicName: String,
    subtopics: List<String>,
    subtopicProgress: SnapshotStateMap<String, Float>,
    onSubtopicClick: (String, Long) -> Unit,
    viewModel: SyllabusViewModel? = null
) {
    // Start with topics collapsed by default
    var isExpanded by remember { mutableStateOf(false) }
    
    val topicProgressMap = viewModel?.topicProgressMap?.collectAsState()?.value ?: emptyMap()
    var topic by remember { mutableStateOf<Topic?>(null) }
    val coroutineScope = rememberCoroutineScope()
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
                    
                    SubtopicItem(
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
private fun SubtopicItem(
    subtopicName: String,
    progress: Float,
    onClick: () -> Unit
) {
    LaunchedEffect(progress) {
        android.util.Log.d("SyllabusUI", "Drawing SubtopicItem: $subtopicName with progress $progress")
    }

    val progressColor = when {
        progress >= 1f -> BackwardCompatColors.completed
        progress >= 0.5f -> BackwardCompatColors.good
        progress >= 0.25f -> BackwardCompatColors.in_progress
        else -> BackwardCompatColors.not_started
    }

    val progressText = remember(progress) { "${(progress * 100).toInt()}%" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(progressColor.copy(alpha = 0.05f))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Progress indicator
        Box(
            modifier = Modifier
                .size(54.dp)
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
                color = progressColor,
                trackColor = progressColor.copy(alpha = 0.1f),
                strokeWidth = 4.dp
            )
            
            Text(
                text = progressText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = progressColor,
                modifier = Modifier.padding(2.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = subtopicName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp)
        )
    }
}