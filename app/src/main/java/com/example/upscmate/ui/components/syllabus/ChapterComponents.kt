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
import com.example.upscmate.domain.model.syllabus.Topic // Domain Model
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.CoroutineScope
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

    val uiState by viewModel?.uiState?.collectAsState() ?: remember { mutableStateOf(null) }
    val subtopicProgress = remember { mutableStateMapOf<String, Float>() }

    LaunchedEffect(uiState, topics, viewModel) {
        val currentTopicsWithProgress = uiState?.topics ?: emptyList()
        topics.forEach { (topicName, subtopics) ->
            coroutineScope.launch {
                val domainTopic = viewModel?.getTopicByName(topicName) // Returns DomainTopic?
                if (domainTopic != null) {
                    val progressData = currentTopicsWithProgress.find { it.topic.id == domainTopic.id }
                    val currentProgress = progressData?.let { (it.prelimsProgress + it.mainsProgress) / 2f }
                                         ?: domainTopic.overallProgress // Fallback to domain topic's own calculation

                    subtopics.forEach { subtopic ->
                        val subtopicKey = "$topicName:$subtopic"
                        subtopicProgress[subtopicKey] = currentProgress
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
                if (isExpanded) {
                    Surface(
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

            if (isExpanded) {
                androidx.compose.material3.HorizontalDivider(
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
                            subtopicProgressMap = subtopicProgress, // Pass the map populated by ChapterSection
                            onSubtopicClick = { subtopicClicked, topicIdClicked -> // Renamed for clarity
                                if (onSubtopicClick != null) {
                                    onSubtopicClick(topic, subtopicClicked)
                                } else {
                                    selectedSubtopic = "$topic:$subtopicClicked"
                                    selectedTopicId = topicIdClicked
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
                subtopicProgress[selectedSubtopic!!] = progress
                viewModel?.let { vm ->
                    selectedTopicId?.let { _ -> // topicId is selectedTopicId
                        val mainTopicName = if (parts.size > 1) parts[0] else selectedSubtopic!!.substringBefore(':')
                        coroutineScope.launch {
                            try {
                                val domainTopic = vm.getTopicByName(mainTopicName)
                                if (domainTopic != null) {
                                    vm.updateTopicProgressByName(mainTopicName, progress) // Uses name, viewmodel handles ID
                                    Timber.d("✅ Updated progress for $mainTopicName ($selectedSubtopic): $progress")
                                } else {
                                    Timber.e("❌ Failed to find topic: $mainTopicName")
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
    subtopicProgressMap: SnapshotStateMap<String, Float>, // Received from ChapterSection
    onSubtopicClick: (String, Long) -> Unit,
    viewModel: SyllabusViewModel? = null,
    coroutineScope: CoroutineScope
) {
    var isExpanded by remember { mutableStateOf(false) }
    val uiState by viewModel?.uiState?.collectAsState() ?: remember { mutableStateOf(null) }
    var domainTopicState by remember { mutableStateOf<Topic?>(null) } // This is DomainTopic?
    // Use topicName's hash as a fallback ID if domainTopicState is null initially,
    // but prefer domainTopicState.id once loaded.
    val topicId = domainTopicState?.id ?: topicName.hashCode().toLong()

    LaunchedEffect(topicName, viewModel) {
        Timber.d("Displaying topic: $topicName with ID: $topicId")
        coroutineScope.launch {
            val loadedDomainTopic = viewModel?.getTopicByName(topicName)
            domainTopicState = loadedDomainTopic

            if (loadedDomainTopic != null) {
                // Access overallProgress safely
                val progress = loadedDomainTopic.overallProgress
                Timber.d("Found ${loadedDomainTopic.name} in database with progress: $progress")
            } else {
                Timber.d("$topicName not found in database, using hash ID: $topicId")
            }
        }
    }

    val overallProgress = domainTopicState?.let { currentDomainTopic ->
        val progressInfo = uiState?.topics?.find { it.topic.id == currentDomainTopic.id }
        progressInfo?.let { (it.prelimsProgress + it.mainsProgress) / 2f } ?: currentDomainTopic.overallProgress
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
            Surface(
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
                val bookmarkedSubtopics = remember { mutableStateMapOf<String, Boolean>() }
                subtopics.forEach { subtopic ->
                    // Get the specific progress for this subtopic from the map,
                    // or fall back to the parent topic's overall progress.
                    val subtopicSpecificProgress = subtopicProgressMap["$topicName:$subtopic"] ?: overallProgress
                    
                    val currentTopicIdForSubtopic = domainTopicState?.id ?: topicName.hashCode().toLong()


                    SubtopicProgressItem(
                        subtopicName = subtopic,
                        progress = subtopicSpecificProgress,
                        onClick = { onSubtopicClick(subtopic, currentTopicIdForSubtopic) }, // Pass the actual ID of the parent Topic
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

