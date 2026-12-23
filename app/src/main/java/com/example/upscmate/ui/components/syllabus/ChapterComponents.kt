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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.model.TopicData
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Components for displaying syllabus chapter structures and topic hierarchies
 * with real progress percentages, completion toggles, and direct navigation.
 */
@Composable
fun ChapterSection(
    chapterName: String,
    topics: List<TopicData>,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    onTopicClick: (TopicData) -> Unit,
    onSubtopicClick: ((Long) -> Unit)? = null,
    onToggleComplete: ((Long) -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    val completedCount = topics.count { it.isCompleted }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(width = 1.dp, color = ThemeConfig.AppColors.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp),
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
                        tint = ThemeConfig.AppColors.study,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = chapterName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.study,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                    contentColor = ThemeConfig.AppColors.study
                ) {
                    Text(
                        text = "$completedCount/${topics.size}",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (isExpanded) {
                HorizontalDivider(
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    topics.forEach { topic ->
                        TopicGroup(
                            topic = topic,
                            onTopicClick = { onTopicClick(topic) },
                            onSubtopicClick = { subtopicId ->
                                if (onSubtopicClick != null) {
                                    onSubtopicClick(subtopicId)
                                } else {
                                    onTopicClick(topic)
                                }
                            },
                            onToggleComplete = onToggleComplete
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopicGroup(
    topic: TopicData,
    onTopicClick: () -> Unit = {},
    onSubtopicClick: (Long) -> Unit = {},
    onToggleComplete: ((Long) -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(false) }
    val safeProgress = topic.progress.takeIf { !it.isNaN() }?.coerceIn(0f, 1f) ?: 0f

    val topicColor = when {
        topic.isCompleted || safeProgress >= 1f -> ThemeConfig.Progress.completed
        safeProgress >= 0.5f -> ThemeConfig.Progress.progressing_well
        safeProgress > 0f -> ThemeConfig.Progress.in_progress
        else -> ThemeConfig.AppColors.study
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(topicColor.copy(alpha = 0.05f))
            .border(BorderStroke(1.dp, topicColor.copy(alpha = 0.25f)), shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (topic.subtopics.isNotEmpty()) {
                        isExpanded = !isExpanded
                    } else {
                        onTopicClick()
                    }
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (onToggleComplete != null) {
                    IconButton(
                        onClick = { onToggleComplete(topic.topicId) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (topic.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (topic.isCompleted) "Mark incomplete" else "Mark complete",
                            tint = if (topic.isCompleted) ThemeConfig.Progress.completed else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (topic.subtopics.isNotEmpty()) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = topicColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (topic.isCompleted) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTopicClick() }
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = topicColor.copy(alpha = 0.14f),
                contentColor = topicColor
            ) {
                Text(
                    text = "${(safeProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded && topic.subtopics.isNotEmpty(),
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(top = 6.dp, start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                topic.subtopics.forEachIndexed { index, subtopicName ->
                    val subId = topic.subtopicIds.getOrNull(index) ?: topic.topicId
                    val subDone = topic.subtopicCompleted.getOrNull(index) ?: false
                    SubtopicProgressItem(
                        subtopicName = subtopicName,
                        isCompleted = subDone,
                        onClick = { onSubtopicClick(subId) },
                        onToggleComplete = if (onToggleComplete != null && subId != topic.topicId) {
                            { onToggleComplete(subId) }
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
fun SubtopicProgressItem(
    subtopicName: String,
    isCompleted: Boolean,
    onClick: () -> Unit,
    onToggleComplete: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (onToggleComplete != null) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (isCompleted) "Mark incomplete" else "Mark complete",
                        tint = if (isCompleted) ThemeConfig.Progress.completed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = subtopicName,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = "Open subtopic",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}
