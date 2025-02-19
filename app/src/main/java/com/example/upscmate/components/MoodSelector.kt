package com.example.upscmate.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class MoodOption(
    val name: String,
    val icon: ImageVector,
    val suggestions: List<StudySuggestion>
)

data class StudySuggestion(
    val title: String,
    val description: String,
    val type: StudyType
)

enum class StudyType {
    LIGHT, MODERATE, INTENSIVE
}

@Composable
fun MoodSelector(
    currentMood: String,
    onMoodSelected: (String) -> Unit,
    onSuggestionSelected: (StudySuggestion) -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    val moods = listOf(
        MoodOption(
            "Focused",
            Icons.Default.Psychology,
            listOf(
                StudySuggestion(
                    "Analytical Topics",
                    "Great time for complex subjects",
                    StudyType.INTENSIVE
                ),
                StudySuggestion(
                    "Practice Tests",
                    "Try some challenging questions",
                    StudyType.INTENSIVE
                )
            )
        ),
        MoodOption(
            "Energetic",
            Icons.Default.EmojiEmotions,
            listOf(
                StudySuggestion(
                    "New Topics",
                    "Perfect time to learn something new",
                    StudyType.MODERATE
                ),
                StudySuggestion(
                    "Active Recall",
                    "Practice active learning techniques",
                    StudyType.MODERATE
                )
            )
        ),
        MoodOption(
            "Tired",
            Icons.Default.NightsStay,
            listOf(
                StudySuggestion(
                    "Light Reading",
                    "Review familiar topics",
                    StudyType.LIGHT
                ),
                StudySuggestion(
                    "Mind Maps",
                    "Visual learning and organization",
                    StudyType.LIGHT
                )
            )
        )
    )

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = moods.find { it.name == currentMood }?.icon 
                    ?: Icons.Default.EmojiEmotions,
                contentDescription = "Select Mood",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            moods.forEach { mood ->
                Column {
                    DropdownMenuItem(
                        text = { Text(mood.name) },
                        onClick = {
                            onMoodSelected(mood.name)
                            expanded = false
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = mood.icon,
                                contentDescription = null,
                                tint = if (mood.name == currentMood) 
                                    MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    )
                    
                    if (mood.name == currentMood) {
                        Divider()
                        mood.suggestions.forEach { suggestion ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            suggestion.title,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            suggestion.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                },
                                onClick = {
                                    onSuggestionSelected(suggestion)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
} 