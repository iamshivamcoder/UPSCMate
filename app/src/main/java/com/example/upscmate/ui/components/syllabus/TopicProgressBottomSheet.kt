package com.example.upscmate.ui.components.syllabus

import android.util.Log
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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
            
            // Progress options displayed as cards with labels
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Define progress options with labels
                val progressOptions = listOf(
                    0f to "Not Started", 
                    0.25f to "Partially Completed", 
                    0.50f to "Halfway Done", 
                    0.75f to "Almost There", 
                    1f to "Completed"
                )
                
                val progressColors = listOf(
                    BackwardCompatColors.not_started,
                    BackwardCompatColors.in_progress,
                    BackwardCompatColors.half_way,
                    BackwardCompatColors.good,
                    BackwardCompatColors.completed
                )
                
                // Display each option as a card
                progressOptions.forEachIndexed { index, (progress, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(progressColors[index].copy(alpha = 0.1f))
                            .clickable {
                                Log.d("ProgressUpdate", "Selected progress: $progress ($label)")
                                onProgressSelected(progress)
                                onDismiss()
                            }
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Progress indicator
                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxSize(),
                                color = progressColors[index],
                                strokeWidth = 3.dp,
                                trackColor = progressColors[index].copy(alpha = 0.2f)
                            )
                            
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = progressColors[index]
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        // Label
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = progressColors[index],
                            modifier = Modifier.weight(1f)
                        )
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