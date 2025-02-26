package com.example.upscmate.ui.components.syllabus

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
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val progressColors = listOf(
                    BackwardCompatColors.not_started,
                    BackwardCompatColors.in_progress,
                    BackwardCompatColors.good,
                    BackwardCompatColors.completed
                )
                
                listOf(0f, 0.25f, 0.50f, 1f).forEachIndexed { index, progress ->
                    FilledTonalButton(
                        onClick = {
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
        }
    }
}