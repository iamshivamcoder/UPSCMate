package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.BuildConfig
import com.example.upscmate.data.model.syllabus.ContentBlock
import com.example.upscmate.ui.components.common.content.ContentInteraction
import com.example.upscmate.ui.components.common.content.ContentRendererFactory
import com.example.upscmate.ui.components.common.content.ContentSection
import com.example.upscmate.ui.components.common.progress.CircularProgressWithLabel
import com.example.upscmate.ui.components.common.progress.ProgressOption
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import com.example.upscmate.util.syllabus.ProgressUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Topic UI components for the UPSCMate app
 * This file contains components related to displaying and interacting with syllabus topics
 */

/**
 * Constants for topic components
 */
private val PROGRESS_OPTIONS = listOf(
  0f to "Not Started",
  0.25f to "Just Started",
  0.5f to "In Progress", 
  0.75f to "Almost Done",
  1f to "Completed"
)

/**
 * Enhanced bottom sheet for topic progress tracking with visual indicators
 * Use this component when you need to track and update topic progress with a ViewModel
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
   
   TopicProgressTrackerWithCallback(
       topicName = topicName,
       currentProgress = currentProgress,
       onProgressSelected = { progress ->
           viewModel?.let { vm ->
               ProgressUtil.updateTopicProgress(
                   viewModel = vm,
                   topicIdOrName = topicName,
                   progress = progress,
                   scope = scope,
                   callback = { success ->
                       if (BuildConfig.DEBUG) {
                           if (success) {
                               Timber.d("✅ Progress update succeeded for '$topicName': $progress")
                           } else {
                               Timber.w("⚠️ Progress update may not have completed for '$topicName'")
                           }
                       }
                   }
               )
           }
       },
       onDismiss = onDismiss
   )
}

/**
 * Alternative version that takes a progress selection callback instead of a direct ViewModel reference
 * Useful for more flexible architecture or testing
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicProgressTrackerWithCallback(
   topicName: String,
   currentProgress: Float,
   onProgressSelected: (Float) -> Unit,
   onDismiss: () -> Unit
) {
   val scope = rememberCoroutineScope()
   val sheetState = rememberModalBottomSheetState()
   var currentSelection by remember { mutableStateOf(currentProgress) }
   var isUpdating by remember { mutableStateOf(false) }
   
   val progressOptions = remember { PROGRESS_OPTIONS }
   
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
           
           CircularProgressWithLabel(
               progress = currentSelection,
               label = "${(currentSelection * 100).toInt()}%",
               modifier = Modifier.size(100.dp),
               strokeWidth = 8f
           )
           
           Spacer(modifier = Modifier.height(24.dp))
           
           Text(
               text = "Select Progress Level",
               style = MaterialTheme.typography.titleMedium,
               fontWeight = FontWeight.Medium,
               modifier = Modifier.padding(bottom = 8.dp)
           )
           
           progressOptions.forEach { (progress, label) ->
               ProgressOption(
                   label = label,
                   isSelected = progress == currentSelection,
                   isDisabled = isUpdating,
                   onClick = {
                       if (isUpdating) return@ProgressOption
                       isUpdating = true
                       currentSelection = progress

                       if (BuildConfig.DEBUG) {
                           Timber.d("Selected progress: $progress ($label)")
                       }

                       onProgressSelected(progress)

                       scope.launch {
                           Timber.d("Waiting for progress update to complete...")
                           delay(1000)
                           isUpdating = false
                       }
                   }
               )
           }
           
           Spacer(modifier = Modifier.height(24.dp))
           
           if (isUpdating) {
               Row(
                   modifier = Modifier.fillMaxWidth(),
                   horizontalArrangement = Arrangement.Center,
                   verticalAlignment = Alignment.CenterVertically
               ) {
                   androidx.compose.material3.CircularProgressIndicator(
                       modifier = Modifier.size(24.dp),
                       color = ThemeConfig.AppColors.study,
                       strokeWidth = 2.dp
                   )
                   Spacer(modifier = Modifier.width(8.dp))
                   Text(
                       text = "Saving progress...",
                       style = MaterialTheme.typography.bodyMedium,
                       color = ThemeConfig.AppColors.study
                   )
               }
               Spacer(modifier = Modifier.height(16.dp))
           }
           
           Text(
               text = "This will update your progress for this topic",
               style = MaterialTheme.typography.bodySmall,
               color = MaterialTheme.colorScheme.onSurfaceVariant
           )
       }
   }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicProgressTrackerWithViewModel(
   topicName: String,
   currentProgress: Float,
   viewModel: SyllabusViewModel?,
   onDismiss: () -> Unit
) {
   TopicProgressTracker(
       topicName = topicName,
       currentProgress = currentProgress,
       viewModel = viewModel,
       onDismiss = onDismiss
   )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicProgressTracker(
   topicName: String,
   currentProgress: Float,
   onProgressSelected: (Float) -> Unit,
   onDismiss: () -> Unit
) {
   TopicProgressTrackerWithCallback(
       topicName = topicName,
       currentProgress = currentProgress,
       onProgressSelected = onProgressSelected,
       onDismiss = onDismiss
   )
}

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
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        if (!description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Search topics...") },
        leadingIcon = { 
            Icon(
                imageVector = Icons.Default.Search, 
                contentDescription = "Search",
                tint = ThemeConfig.AppColors.study
            )
        },
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun TopicHierarchyListWithSearch(
    topics: List<TopicWithProgress>,
    onTopicClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val filteredTopics by remember {
        derivedStateOf {
            if (searchQuery.isBlank()) {
                topics
            } else {
                topics.filter {
                    it.topic.name.contains(searchQuery, ignoreCase = true) ||
                    it.topic.description?.contains(searchQuery, ignoreCase = true) == true
                }
            }
        }
    }

    Column(modifier = modifier) {
        TopicSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(items = filteredTopics, key = { it.topic.id }) { topic ->
                // PERFORMANCE: Provide a unique key to LazyColumn items to prevent unnecessary re-renders
                // and improve scrolling performance, especially when items might be reordered or filtered.

                // Simplified display for search results
                Text(
                    text = topic.topic.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTopicClick(topic.topic.id) }
                        .padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}