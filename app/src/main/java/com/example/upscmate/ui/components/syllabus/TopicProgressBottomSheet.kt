package com.example.upscmate.ui.components.syllabus

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.BackwardCompatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicProgressBottomSheet(
    onProgressSelected: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    // Log that the bottom sheet is opening
    Log.d("ProgressUpdate", "Opening progress selection bottom sheet")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Set Topic Progress",
                style = MaterialTheme.typography.titleLarge
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Progress options in a more efficient layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Define progress options with labels
                val progressOptions = listOf(
                    0f to "Not Started", 
                    0.25f to "Started", 
                    0.50f to "Halfway", 
                    0.75f to "Almost Done", 
                    1f to "Completed"
                )
                
                val progressColors = listOf(
                    BackwardCompatColors.not_started,
                    BackwardCompatColors.in_progress,
                    BackwardCompatColors.half_way,
                    BackwardCompatColors.good,
                    BackwardCompatColors.completed
                )
                
                progressOptions.forEachIndexed { index, (progress, _) ->
                    FilledTonalButton(
                        onClick = {
                            Log.d("ProgressUpdate", "Selected progress: $progress")
                            onProgressSelected(progress)
                            onDismiss()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = progressColors[index].copy(alpha = 0.1f),
                            contentColor = progressColors[index]
                        )
                    ) {
                        Text("${(progress * 100).toInt()}%")
                    }
                }
            }
            // Informative text
            Text(
                text = "This will update your progress for this topic",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}