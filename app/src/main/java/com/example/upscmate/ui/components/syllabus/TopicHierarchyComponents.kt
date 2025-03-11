package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.domain.model.syllabus.Topic

/**
 * Displays a topic card with hierarchical indentation based on its level
 */
@Composable
fun TopicHierarchyCard(
    level: Int,
    topic: TopicWithProgress,
    subjectColor: Color,
    onClick: () -> Unit,
    onProgressUpdate: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val indentation = 16.dp * (level - 1)
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = indentation, bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = subjectColor.copy(alpha = 0.08f * (1f / level)) // Lighter for deeper levels
        ),
        border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topic.topic.name,
                    style = when(level) {
                        1 -> MaterialTheme.typography.titleMedium
                        2 -> MaterialTheme.typography.titleSmall
                        else -> MaterialTheme.typography.bodyMedium
                    }.copy(fontWeight = FontWeight.Medium),
                    color = subjectColor
                )
                
                Box(
                    modifier = Modifier
                        .background(
                            color = subjectColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val progress = topic.prelimsProgress // Or mainsProgress based on context
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = subjectColor
                    )
                }
            }
            
            if (topic.topic.description?.isNotBlank() == true) {
                Text(
                    text = topic.topic.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            LinearProgressIndicator(
                progress = { topic.prelimsProgress }, // Or mainsProgress based on context
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = subjectColor,
                trackColor = subjectColor.copy(alpha = 0.1f)
            )
        }
    }
}

/**
 * Displays a hierarchical list of topics with proper nesting and indentation
 */
@Composable
fun TopicHierarchyList(
    topics: List<TopicWithProgress>,
    subjectColor: Color,
    onTopicClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Group topics by their level
        val topLevelTopics = topics.filter { it.topic.parentId == null }
        
        topLevelTopics.forEach { topLevel ->
            TopicHierarchyCard(
                level = 1,
                topic = topLevel,
                subjectColor = subjectColor,
                onClick = { onTopicClick(topLevel.topic.id) }
            )
            
            // Find and display children
            val childTopics = topics.filter { it.topic.parentId == topLevel.topic.id }
            childTopics.forEach { child ->
                TopicHierarchyCard(
                    level = 2,
                    topic = child,
                    subjectColor = subjectColor,
                    onClick = { onTopicClick(child.topic.id) }
                )
                
                // Third level (subtopics)
                val subtopics = topics.filter { it.topic.parentId == child.topic.id }
                subtopics.forEach { subtopic ->
                    TopicHierarchyCard(
                        level = 3,
                        topic = subtopic,
                        subjectColor = subjectColor,
                        onClick = { onTopicClick(subtopic.topic.id) }
                    )
                }
            }
        }
    }
}