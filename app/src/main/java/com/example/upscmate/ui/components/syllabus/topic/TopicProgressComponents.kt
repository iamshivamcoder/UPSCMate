package com.example.upscmate.ui.components.syllabus.topic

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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.BackwardCompatColors

/**
 * Components related to topic progress tracking and visualization
 */

@Composable
fun TopicProgressTracker(
    topicName: String,
    currentProgress: Float,
    onDismiss: () -> Unit,
    onProgressSelected: (Float) -> Unit
) {
    val options = listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f)
    val labels = listOf("0%", "25%", "50%", "75%", "100%")
   
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Update Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = topicName,
                    style = MaterialTheme.typography.bodyLarge
                )
                
                Text(
                    text = "Current progress: ${(currentProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Select new progress:",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    options.forEachIndexed { index, progress ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RadioButton(
                                selected = currentProgress == progress,
                                onClick = { onProgressSelected(progress) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = labels[index],
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Close")
            }
        }
    )
}

@Composable
fun SubtopicProgressItem(
    subtopicName: String,
    progress: Float,
    onClick: () -> Unit
) {
    val isPlaceholder = subtopicName == "No details available"
   
    val progressColor = when {
        isPlaceholder -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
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
            .background(
                if (isPlaceholder) 
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.05f)
                else 
                    progressColor.copy(alpha = 0.05f)
            )
            .clickable(onClick = onClick, enabled = !isPlaceholder)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isPlaceholder) {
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
                    strokeWidth = 4.dp,
                    trackColor = progressColor.copy(alpha = 0.1f),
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
        } else {
            Spacer(modifier = Modifier.width(70.dp))
        }
        
        Text(
            text = subtopicName,
            style = MaterialTheme.typography.titleMedium,
            color = if (isPlaceholder) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                   else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isPlaceholder) FontWeight.Normal else FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp)
        )
        
        if (isPlaceholder) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Content unavailable",
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}