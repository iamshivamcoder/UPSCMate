package com.example.upscmate.ui.screens.practice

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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material.icons.filled.Error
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
