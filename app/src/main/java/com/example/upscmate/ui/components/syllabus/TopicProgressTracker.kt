package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.BackwardCompatColors
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusHelper
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.launch

/**
 * Enhanced bottom sheet for topic progress tracking with visual indicators
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicProgressTracker(
    topicName: String,
    currentProgress: Float,
    viewModel: SyllabusViewModel?,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()
    var currentSelection by remember { mutableStateOf(currentProgress) }
    
    // Define progress options
    val progressOptions = listOf(
        0f to "Not Started",
        0.25f to "Just Started",
        0.5f to "In Progress", 
        0.75f to "Almost Done",
        1f to "Completed"
    )
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title and current topic
            Text(
                text = "Track Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.study
            )
            
            Text(
                text = topicName,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Current progress indicator
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { currentSelection },
                    modifier = Modifier.fillMaxWidth(),
                    color = when {
                        currentSelection >= 1f -> BackwardCompatColors.completed
                        currentSelection >= 0.75f -> BackwardCompatColors.good
                        currentSelection >= 0.5f -> BackwardCompatColors.half_way
                        currentSelection >= 0.25f -> BackwardCompatColors.in_progress
                        else -> BackwardCompatColors.not_started
                    },
                    strokeWidth = 8.dp
                )
                
                Text(
                    text = "${(currentSelection * 100).toInt()}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Progress options
            Text(
                text = "Select Progress Level",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            progressOptions.forEach { (progress, label) ->
                ProgressOption(
                    progress = progress,
                    label = label,
                    isSelected = progress == currentSelection,
                    onClick = {
                        currentSelection = progress
                        
                        // Update progress in ViewModel
                        if (viewModel != null) {
                            SyllabusHelper.updateTopicProgress(
                                viewModel = viewModel,
                                topicName = topicName,
                                progress = progress,
                                scope = scope
                            )
                            
                            // Close sheet after a delay
                            scope.launch {
                                // Small delay to show the selection
                                kotlinx.coroutines.delay(300)
                                sheetState.hide()
                                onDismiss()
                            }
                        }
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProgressOption(
    progress: Float,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = when {
        progress >= 1f -> BackwardCompatColors.completed
        progress >= 0.75f -> BackwardCompatColors.good
        progress >= 0.5f -> BackwardCompatColors.half_way
        progress >= 0.25f -> BackwardCompatColors.in_progress
        else -> BackwardCompatColors.not_started
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) color.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Progress indicator
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = if (isSelected) 1f else 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) color else MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "${(progress * 100).toInt()}% Complete",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    
    Divider(
        modifier = Modifier.padding(horizontal = 8.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    )
}