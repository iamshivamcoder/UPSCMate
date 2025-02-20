package com.example.upscmate.ui.screens.practice.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class PracticeSettings(
    val defaultDifficulty: String,
    val questionsPerSession: Int,
    val timePerQuestion: Int,
    val showExplanations: Boolean,
    val enableSoundEffects: Boolean
)

@Composable
private fun SettingsDialog(
    initialSettings: PracticeSettings,
    onSettingsChanged: (PracticeSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var settings by remember { mutableStateOf(initialSettings) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Practice Settings") },
        text = {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Default Difficulty
                Column {
                    Text(
                        text = "Default Difficulty",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Easy", "Medium", "Hard").forEach { difficulty ->
                            FilterChip(
                                selected = settings.defaultDifficulty == difficulty,
                                onClick = {
                                    settings = settings.copy(defaultDifficulty = difficulty)
                                },
                                label = { Text(difficulty) }
                            )
                        }
                    }
                }

                // Questions per Session
                Column {
                    Text(
                        text = "Questions per Session",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = settings.questionsPerSession.toFloat(),
                        onValueChange = {
                            settings = settings.copy(questionsPerSession = it.toInt())
                        },
                        valueRange = 5f..30f,
                        steps = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${settings.questionsPerSession} questions",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Time per Question
                Column {
                    Text(
                        text = "Time per Question (minutes)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = settings.timePerQuestion.toFloat(),
                        onValueChange = {
                            settings = settings.copy(timePerQuestion = it.toInt())
                        },
                        valueRange = 1f..5f,
                        steps = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${settings.timePerQuestion} minutes",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Toggles
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Explanations")
                        Switch(
                            checked = settings.showExplanations,
                            onCheckedChange = {
                                settings = settings.copy(showExplanations = it)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sound Effects")
                        Switch(
                            checked = settings.enableSoundEffects,
                            onCheckedChange = {
                                settings = settings.copy(enableSoundEffects = it)
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSettingsChanged(settings)
                    onDismiss()
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun PracticeSettingsDialog(
    onDismiss: () -> Unit
) {
    var settings by remember { mutableStateOf(
        PracticeSettings(
            defaultDifficulty = "Medium",
            questionsPerSession = 10,
            timePerQuestion = 2,
            showExplanations = true,
            enableSoundEffects = true
        )
    ) }

    SettingsDialog(
        initialSettings = settings,
        onSettingsChanged = { newSettings ->
            settings = newSettings
        },
        onDismiss = onDismiss
    )
}