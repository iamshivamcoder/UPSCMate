package com.example.upscmate.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MoodSelectorDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    onMoodSelected: (String) -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("How are you feeling?") },
            text = {
                Column {
                    listOf(
                        "Focused" to "Ready to study intensively",
                        "Energetic" to "Good for active learning",
                        "Tired" to "Take it easy today",
                        "Stressed" to "Consider relaxation techniques",
                        "Motivated" to "Perfect for challenging topics"
                    ).forEach { (mood, description) ->
                        ListItem(
                            headlineContent = { Text(mood) },
                            supportingContent = { Text(description) },
                            leadingContent = { 
                                Icon(
                                    Icons.Default.EmojiEmotions,
                                    contentDescription = null
                                )
                            },
                            modifier = Modifier
                                .clickable { 
                                    onMoodSelected(mood)
                                    onDismiss()
                                }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        )
    }
} 