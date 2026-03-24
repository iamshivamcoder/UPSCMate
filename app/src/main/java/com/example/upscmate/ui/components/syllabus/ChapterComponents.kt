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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.model.TopicData
import com.example.upscmate.ui.theme.ThemeConfig
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Components for displaying syllabus chapter structures and topic hierarchies
 */

@Composable
fun ChapterSection(
    chapterName: String,
    topics: List<TopicData>,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    onTopicClick: (TopicData) -> Unit
) {
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }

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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    topics.forEach { topic ->
                        TopicGroup(
                            topic = topic,
                            onSubtopicClick = { onTopicClick(topic) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun TopicGroup(
    topic: TopicData,
    onSubtopicClick: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val overallProgress = topic.subtopics.size.toFloat() / 10f // Dummy progress
    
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
                    text = topic.title,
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topic.subtopics.forEach { subtopic ->
                    SubtopicProgressItem(
                        subtopicName = subtopic,
                        progress = overallProgress,
                        onClick = onSubtopicClick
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
