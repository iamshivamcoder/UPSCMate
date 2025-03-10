package com.example.upscmate.ui.components.syllabus.common

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.content.ContentInteraction
import com.example.upscmate.ui.components.content.ContentRendererFactory
import com.example.upscmate.ui.components.content.ContentSection
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusHelper
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.util.syllabus.ContentBlock
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Topic UI components for the UPSCMate app
 * This file contains components related to displaying and interacting with syllabus topics
 */

/**
 * Enhanced bottom sheet for topic progress tracking with visual indicators
 * Use this component when you need to track and update topic progress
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
            CircularProgressWithLabel(
                progress = currentSelection,
                label = "${(currentSelection * 100).toInt()}%",
                modifier = Modifier.size(100.dp),
                strokeWidth = 8f
            )
            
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
                           
                            // Log the update with more detail for debugging
                            Log.d("ProgressUpdate", "⭐ UI: Updating progress for '$topicName' to $progress ($label)")
                            try {
                                scope.launch {
                                    // Check if progress is correctly saved after a delay
                                    delay(1500) // Wait to give time for database update
                                    val topic = viewModel.getTopicByName(topicName)
                                    if (topic != null) {
                                        Log.d("ProgressUpdate", "✅ Database verification: Topic '$topicName' " +
                                              "current progress: prelims=${topic.prelimsProgress}, " +
                                              "mains=${topic.mainsProgress}, status=${topic.status}")
                                    } else {
                                        Log.e("ProgressUpdate", "❌ Topic not found in database after update: $topicName")
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("ProgressUpdate", "❌ Error verifying progress: ${e.message}")
                            }
                           
                            // Close sheet after a delay
                            scope.launch {
                                // Small delay to show the selection
                                delay(300)
                                sheetState.hide()
                                onDismiss()
                            }
                        }
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "This will update your progress for this topic",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Alternative version that takes a progress selection callback instead of a direct ViewModel reference
 * Useful for more flexible architecture or testing
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicProgressTracker(
    topicName: String,
    currentProgress: Float,
    onProgressSelected: (Float) -> Unit,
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
            CircularProgressWithLabel(
                progress = currentSelection,
                label = "${(currentSelection * 100).toInt()}%",
                modifier = Modifier.size(100.dp),
                strokeWidth = 8f
            )
            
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
                        
                        // Log the update
                        Log.d("ProgressUpdate", "Selected progress: $progress ($label)")
                        
                        // Update via callback
                        onProgressSelected(progress)
                        
                        // Close sheet after a delay
                        scope.launch {
                            // Small delay to show the selection
                            delay(300)
                            sheetState.hide()
                            onDismiss()
                        }
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "This will update your progress for this topic",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Component for rendering rich content for a syllabus topic
 */
@Composable
fun TopicContentRenderer(
    title: String,
    description: String?,
    contentBlocks: List<ContentBlock>,
    rendererFactory: ContentRendererFactory,
    modifier: Modifier = Modifier,
    onInteraction: (ContentInteraction) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Topic title
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        // Description if available
        if (!description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        
        // Content section
        if (contentBlocks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ContentSection(
                title = "Content",
                contentBlocks = contentBlocks,
                rendererFactory = rendererFactory,
                onInteraction = onInteraction
            )
        }
    }
}