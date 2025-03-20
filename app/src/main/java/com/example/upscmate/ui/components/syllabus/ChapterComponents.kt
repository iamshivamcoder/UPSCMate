package com.example.upscmate.ui.components.syllabus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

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
                        val subtopicKey = "$topicName:$subtopic"
                        subtopicProgress[subtopicKey] = progress
                    }
                }
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 1.dp,
            focusedElevation = 2.dp,
            hoveredElevation = 3.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = ThemeConfig.AppColors.border
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(
                androidx.compose.ui.unit.max(16.dp, 
                    (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / 40).dp)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = ThemeConfig.AppColors.study,
                        modifier = Modifier.size(28.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = chapterName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ThemeConfig.AppColors.study,
                        fontWeight = FontWeight.Bold
                    )
                }
                // If expanded, show the section divider
                if (isExpanded) {
                    androidx.compose.material3.Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                        contentColor = ThemeConfig.AppColors.study,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = "${topics.size} topics",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Add divider when expanded for better section separation
            if (isExpanded) {
                androidx.compose.material3.Divider(
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(
                        androidx.compose.ui.unit.max(16.dp, 
                            (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / 40).dp)
                    )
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
                                    selectedSubtopic = "$topic:$subtopic"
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

        // Extract the actual topic name and subtopic name from the combined key
        val parts = selectedSubtopic!!.split(":")
        val displayName = if (parts.size > 1) parts[1] else selectedSubtopic!!

        TopicProgressTracker(
            topicName = displayName,
            currentProgress = currentProgress,
            onDismiss = {
                selectedSubtopic = null
                selectedTopicId = null
            },
            onProgressSelected = { progress: Float ->
                // Update progress for this specific subtopic
                subtopicProgress[selectedSubtopic!!] = progress

                viewModel?.let { vm ->
                    selectedTopicId?.let { _ ->
                        val mainTopic =
                            if (parts.size > 1) parts[0] else selectedSubtopic!!.substringBefore(':')

                        coroutineScope.launch {
                            try {
                                // Get topic by name and update progress
                                val topic = vm.getTopicByName(mainTopic)
                                if (topic != null) {
                                    // Update in database
                                    vm.updateTopicProgressByName(mainTopic, progress)

                                    // Update local state for both the main topic and the subtopic
                                    subtopicProgress[selectedSubtopic!!] = progress

                                    // Log the update for debugging
                                    Timber.d("✅ Updated progress for $mainTopic ($selectedSubtopic): $progress")
                                } else {
                                    Timber.e("❌ Failed to find topic: $mainTopic")
                                }
                            } catch (e: Exception) {
                                Timber.e("Error updating topic: ${e.message}")
                            }
                        }
                    }
                }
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
    var isExpanded by remember { mutableStateOf(false) }
    val topicProgressMap by viewModel?.topicProgressMap?.collectAsState() ?: remember { mutableStateOf(emptyMap<Long, Float>()) }
    var topic by remember { mutableStateOf<Topic?>(null) }
    val topicId = remember(topic) { topic?.id ?: topicName.hashCode().toLong() }
    var bookmarkedSubtopics = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(topicName, topicId) {
        Timber.d("Displaying topic: $topicName with ID: $topicId")

        coroutineScope.launch {
            val loadedTopic = viewModel?.getTopicByName(topicName)
            topic = loadedTopic

            if (loadedTopic != null) {
                val progress = loadedTopic.overallProgress
                Timber.d("Found in database with progress: $progress")
            }
            else {
                Timber.d("Not found in database, using hash ID")
            }
        }
    }

    // Calculate overall progress for color
    val overallProgress = topic?.let {
        topicProgressMap[it.id] ?: it.overallProgress
    } ?: 0f
    
    val topicColor = when {
        overallProgress >= 0.8f -> ThemeConfig.Progress.completed
        overallProgress >= 0.5f -> ThemeConfig.Progress.progressing_well
        overallProgress >= 0.2f -> ThemeConfig.Progress.in_progress
        overallProgress > 0f -> ThemeConfig.Progress.just_started
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(topicColor.copy(alpha = 0.05f))
            .border(
                BorderStroke(1.dp, topicColor.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp)
    ) {
        // Topic header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = topicColor,
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = topicName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
            // Show progress as a pill badge
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(16.dp),
                color = topicColor.copy(alpha = 0.15f),
                contentColor = topicColor
            ) {
                Text(
                    text = "${(overallProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Subtopics list
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(
                    androidx.compose.ui.unit.max(8.dp, 
                        (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / 40).dp)
                )
            ) {
                subtopics.forEach { subtopic ->
                    val topicProgress = topic?.let {
                        topicProgressMap[it.id] ?: it.overallProgress
                    } ?: 0f

                    SubtopicProgressItem(
                        subtopicName = subtopic,
                        progress = subtopicProgress["$topicName:$subtopic"] ?: topicProgress,
                        onClick = { onSubtopicClick(subtopic, topicId) },
                        isBookmarked = bookmarkedSubtopics[subtopic] ?: false,
                        onBookmarkToggle = {
                            bookmarkedSubtopics[subtopic] = !(bookmarkedSubtopics[subtopic] ?: false)
                        }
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
    onClick: () -> Unit,
    isBookmarked: Boolean = false,
    onBookmarkToggle: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onBookmarkToggle,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Add bookmark",
                    tint = if (isBookmarked) ThemeConfig.AppColors.important else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Text(
                text = subtopicName,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // Visual progress indicator with color coding
        val progressColor = when {
            progress >= 0.8f -> ThemeConfig.Progress.completed
            progress >= 0.5f -> ThemeConfig.Progress.progressing_well
            progress >= 0.2f -> ThemeConfig.Progress.in_progress
            progress > 0f -> ThemeConfig.Progress.just_started
            else -> ThemeConfig.Progress.not_started
        }
        
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = progressColor.copy(alpha = 0.15f),
            contentColor = progressColor
        ) {
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

