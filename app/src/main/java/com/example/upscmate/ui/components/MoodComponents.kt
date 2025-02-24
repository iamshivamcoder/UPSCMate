package com.example.upscmate.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
fun MoodSelector(
    selectedMood: String?,
    onMoodSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = "How are you feeling today?",
            style = MaterialTheme.typography.titleMedium,
            color = ThemeConfig.AppColors.practice
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        if (selectedMood == null) {
            OutlinedButton(
                onClick = { showDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = ThemeConfig.AppColors.practice
                )
            ) {
                Text("Select Mood")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Selected Mood: $selectedMood",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ThemeConfig.AppColors.practice
                )
                IconButton(onClick = { showDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Change mood",
                        tint = ThemeConfig.AppColors.practice
                    )
                }
            }
        }
    }

    if (showDialog) {
        MoodSelectorDialog(
            onMoodSelected = { mood ->
                onMoodSelected(mood)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
fun MoodSelectorDialog(
    onMoodSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val moods = listOf(
        "Energetic" to Icons.Default.EmojiEvents,
        "Focused" to Icons.Default.Psychology,
        "Tired" to Icons.Default.NightsStay,
        "Stressed" to Icons.Default.Warning,
        "Relaxed" to Icons.Default.SentimentSatisfied
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Select Your Mood",
                style = MaterialTheme.typography.titleLarge,
                color = ThemeConfig.AppColors.practice
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                moods.forEach { (mood, icon) ->
                    OutlinedButton(
                        onClick = { onMoodSelected(mood) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mood,
                                tint = ThemeConfig.AppColors.practice
                            )
                            Text(
                                text = mood,
                                color = ThemeConfig.AppColors.practice
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}