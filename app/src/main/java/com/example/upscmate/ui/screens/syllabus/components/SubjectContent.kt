package com.example.upscmate.ui.screens.syllabus.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.model.TopicGroupItem
import com.example.upscmate.ui.screens.syllabus.data.Subtopic

@Composable
fun SubjectContent(
    subject: String,
    topics: List<TopicGroupItem>,
    onTopicProgressUpdate: (Long, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    // Stabilize topics list with remember to prevent unnecessary recompositions
    val stableTopics = androidx.compose.runtime.remember(topics) { topics }
    
    // Track progress updates locally to immediately reflect changes
    val progressMap = remember {
        mutableStateOf(topics.associate { it.id to it.progress })
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = subject,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        
        // Use key parameter to maintain item identity across recompositions
        items(
            items = stableTopics,
            key = { it.id } // Use stable IDs to maintain item identity
        ) { topic ->
            // Get the most up-to-date progress value
            val currentProgress = progressMap.value[topic.id] ?: topic.progress
            
            // Create an updated topic with the current progress
            val updatedTopic = topic.copy(progress = currentProgress)
            
            // Use remember for the callback to prevent unnecessary recompositions
            val updateCallback = remember(topic.id) {
                ({ progress: Float -> 
                    // Update both the repository and the local state
                    onTopicProgressUpdate(topic.id, progress)
                    progressMap.value = progressMap.value.toMutableMap().apply {
                        this[topic.id] = progress
                    }
                    android.util.Log.d("ProgressUpdate", "Updated topic ${topic.id} to $progress")
                }) as (Float) -> Unit
            }

            TopicItem(
                topic = updatedTopic,
                onProgressUpdate = updateCallback
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopicItem(
    topic: TopicGroupItem,
    onProgressUpdate: (Float) -> Unit
) {
    // Remember expanded state based on topic.id to maintain state through recompositions
    var expanded by remember(topic.id) { mutableStateOf(false) }
    var showProgressDialog by remember(topic.id) { mutableStateOf(false) }
    
    // Remember the current progress during dialog interactions
    var selectedProgress by remember(topic.id, topic.progress) { mutableStateOf(topic.progress) }
    
    // Use remember for colors to avoid recalculations
    val progressColor = remember(topic.progress) {
        when {
            topic.progress >= 1f -> Color(0xFF4CAF50)  // Green
            topic.progress >= 0.75f -> Color(0xFF8BC34A)  // Light Green
            topic.progress >= 0.5f -> Color(0xFFFFC107)  // Amber
            topic.progress >= 0.25f -> Color(0xFFFF9800)  // Orange
            topic.progress > 0f -> Color(0xFFFF5722)  // Deep Orange
            else -> Color.Gray
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showProgressDialog = true },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LinearProgressIndicator(
                        progress = { topic.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .height(4.dp),
                        color = progressColor
                    )
                }
                
                Box(
                    modifier = Modifier.padding(start = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${(topic.progress * 100).toInt()}%",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Expand/Collapse Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "View Details",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier.rotate(
                        animateFloatAsState(if (expanded) 180f else 0f).value
                    )
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Key Points
                    if (topic.subtopics.isNotEmpty()) {  
                        KeyPointsList(keyPoints = topic.subtopics)  
                    }

                    // Subtopics
                    topic.subtopics.forEach { subtopicString ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = MaterialTheme.shapes.small
                                    )
                            )
                            Text(
                                text = subtopicString,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        // Progress Selection Dialog
        if (showProgressDialog) {
            AlertDialog(
                onDismissRequest = { 
                    // Reset selected progress if dialog is dismissed without confirmation
                    selectedProgress = topic.progress
                    showProgressDialog = false 
                },
                title = { Text("Update Progress") },
                text = {
                    Column {
                        Text("Current progress: ${(selectedProgress * 100).toInt()}%")
                        
                        // Quick selection buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { value ->
                                OutlinedButton(
                                    onClick = { selectedProgress = value },
                                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selectedProgress == value) 
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        else
                                            MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        
                        // Slider for fine-grained control
                        Slider(
                            value = selectedProgress,
                            onValueChange = { selectedProgress = it },
                            steps = 20,
                            valueRange = 0f..1f
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { 
                            // Apply the update only when confirmed
                            onProgressUpdate(selectedProgress)
                            showProgressDialog = false 
                        }
                    ) {
                        Text("Update")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { 
                            // Reset and dismiss
                            selectedProgress = topic.progress
                            showProgressDialog = false 
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun ProgressOption(
    text: String,
    progress: Float,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        )
    ) {
        Text(text)
    }
}

@Composable
private fun KeyPointsList(keyPoints: List<String>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Key Points:",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary
        )
        keyPoints.forEach { point ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = MaterialTheme.shapes.small
                        )
                )
                Text(
                    text = point,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun SubtopicContent(subtopic: Subtopic) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = subtopic.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary
        )

        // Content
        subtopic.content.forEach { item ->
            Text(
                text = "• $item",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        // Concepts
        if (subtopic.concepts.isNotEmpty()) {
            Text(
                text = "Key Concepts:",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.primary
            )
            subtopic.concepts.forEach { concept ->
                Text(
                    text = "• $concept",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        // Examples
        if (subtopic.examples.isNotEmpty()) {
            Text(
                text = "Examples:",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.primary
            )
            subtopic.examples.forEach { example ->
                Text(
                    text = "• $example",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}