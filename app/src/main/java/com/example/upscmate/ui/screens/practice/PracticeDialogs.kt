package com.example.upscmate.ui.screens.practice

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import com.example.upscmate.ui.components.common.buttons.ActionButton

data class PracticeSettings(
    val defaultDifficulty: String = "Medium",
    val questionsPerSession: Int = 10,
    val timePerQuestion: Int = 2,
    val showExplanations: Boolean = true,
    val enableSoundEffects: Boolean = true
)

@Composable
fun PracticeSettingsDialog(
    onDismiss: () -> Unit,
    onSaved: (PracticeSettings) -> Unit = {},  // Optional callback
    initialSettings: PracticeSettings = PracticeSettings()
) {
    var settings by remember { mutableStateOf(initialSettings) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "Practice Settings",
                style = MaterialTheme.typography.titleLarge,
                color = ThemeConfig.AppColors.practice
            )
        },
        icon = {
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                tint = ThemeConfig.AppColors.practice
            )
        },
        text = {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Default Difficulty
                Column {
                    Text(
                        "Default Difficulty",
                        style = MaterialTheme.typography.titleSmall,
                        color = ThemeConfig.AppColors.practice
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("Easy", "Medium", "Hard").forEach { difficulty ->
                            FilterChip(
                                selected = settings.defaultDifficulty.equals(difficulty, ignoreCase = true),
                                onClick = { 
                                    settings = settings.copy(defaultDifficulty = difficulty)
                                },
                                label = { Text(difficulty) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ThemeConfig.AppColors.practice,
                                    selectedLabelColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }
                }

                // Questions per Session
                Column {
                    Text(
                        "Questions per Session",
                        style = MaterialTheme.typography.titleSmall,
                        color = ThemeConfig.AppColors.practice
                    )
                    Slider(
                        value = settings.questionsPerSession.toFloat(),
                        onValueChange = { 
                            settings = settings.copy(questionsPerSession = it.toInt())
                        },
                        valueRange = 5f..50f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeConfig.AppColors.practice,
                            activeTrackColor = ThemeConfig.AppColors.practice
                        )
                    )
                    Text(
                        "${settings.questionsPerSession} Questions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                }

                // Time per Question
                Column {
                    Text(
                        "Time per Question (minutes)",
                        style = MaterialTheme.typography.titleSmall,
                        color = ThemeConfig.AppColors.practice
                    )
                    Slider(
                        value = settings.timePerQuestion.toFloat(),
                        onValueChange = { 
                            settings = settings.copy(timePerQuestion = it.toInt())
                        },
                        valueRange = 1f..5f,
                        steps = 3,
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeConfig.AppColors.practice,
                            activeTrackColor = ThemeConfig.AppColors.practice
                        )
                    )
                    Text(
                        "${settings.timePerQuestion} minutes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                }

                // Switches
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            "Show Explanations",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ThemeConfig.AppColors.practice
                        )
                        Switch(
                            checked = settings.showExplanations,
                            onCheckedChange = { 
                                settings = settings.copy(showExplanations = it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ThemeConfig.AppColors.practice,
                                checkedTrackColor = ThemeConfig.AppColors.practice.copy(alpha = 0.5f)
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            "Sound Effects",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ThemeConfig.AppColors.practice
                        )
                        Switch(
                            checked = settings.enableSoundEffects,
                            onCheckedChange = { 
                                settings = settings.copy(enableSoundEffects = it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ThemeConfig.AppColors.practice,
                                checkedTrackColor = ThemeConfig.AppColors.practice.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { 
                    onSaved(settings)
                    onDismiss()
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.practice
                )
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
fun DifficultySelectionDialog(
    onDifficultySelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "Select Difficulty",
                style = MaterialTheme.typography.titleLarge,
                color = ThemeConfig.AppColors.practice
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionButton(
                    text = "Easy",
                    onClick = { onDifficultySelected("easy") },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.success
                )
                ActionButton(
                    text = "Medium",
                    onClick = { onDifficultySelected("medium") },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.memory
                )
                ActionButton(
                    text = "Hard",
                    onClick = { onDifficultySelected("hard") },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.important
                )
            }
        },
        confirmButton = { },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.practice
                )
            ) {
                Text("Cancel")
            }
        }
    )
}
