package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.BuildConfig
import com.example.upscmate.ui.components.content.ContentInteraction
import com.example.upscmate.ui.components.content.ContentRendererFactory
import com.example.upscmate.ui.components.content.ContentSection
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusHelper
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import com.example.upscmate.util.syllabus.ContentBlock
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
fun TopicProgressTrackerWithViewModel(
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
               SyllabusHelper.updateTopicProgress(
                   viewModel = vm,
                   topicName = topicName,
                   progress = progress,
                   scope = scope
               )
               
               // Debug only logging for database verification
               if (BuildConfig.DEBUG) {
                   try {
                       scope.launch {
                           delay(1500) // Wait to give time for database update
                           val topic = vm.getTopicByName(topicName)
                           if (topic != null) {
                               Timber.d("✅ Database verification: Topic '$topicName' " +
                                     "current progress: prelims=${topic.prelimsProgress}, " +
                                     "mains=${topic.mainsProgress}")
                           }
                       }
                   } catch (e: Exception) {
                       Timber.e(e, "❌ Error verifying progress: ${e.message}")
                   }
               }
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
   
   // Reuse the constant list of progress options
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
                   isDisabled = isUpdating,
                   onClick = {
                       if (isUpdating) return@ProgressOption // Prevent multiple clicks
                       isUpdating = true
                       currentSelection = progress
                       
                       // Log the update only in debug builds
                       if (BuildConfig.DEBUG) {
                           Timber.d("Selected progress: $progress ($label)")
                       }
                       
                       // Update via callback
                       onProgressSelected(progress)
                       
                       // Close sheet after a delay
                       scope.launch {
                           // Small delay to show the selection
                           Timber.d("Waiting for progress update to complete...")
                           delay(1000)
                           isUpdating = false
                           sheetState.hide()
                           onDismiss()
                       }
                   }
               )
           }
           
           Spacer(modifier = Modifier.height(24.dp))
           
           // Show loading indicator when updating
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

// Backward compatibility functions that call the new implementations
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicProgressTracker(
   topicName: String,
   currentProgress: Float,
   viewModel: SyllabusViewModel?,
   onDismiss: () -> Unit
) {
   TopicProgressTrackerWithViewModel(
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

/**
 * Displays a topic card with hierarchical indentation based on its level
 */
@Composable
fun TopicHierarchyCard(
    level: Int,
    topic: TopicWithProgress,
    subjectColor: Color,
    onClick: () -> Unit,
    onProgressUpdate: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
   val indentation = 16.dp * (level - 1)
   
   Card(
       modifier = modifier
           .fillMaxWidth()
           .padding(start = indentation, bottom = 8.dp),
       colors = CardDefaults.cardColors(
           containerColor = subjectColor.copy(alpha = 0.08f * (1f / level)) // Lighter for deeper levels
       ),
       border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.3f)),
       shape = RoundedCornerShape(12.dp),
       onClick = onClick
   ) {
       Column(modifier = Modifier.padding(12.dp)) {
           Row(
               modifier = Modifier.fillMaxWidth(),
               horizontalArrangement = Arrangement.SpaceBetween,
               verticalAlignment = Alignment.CenterVertically
           ) {
               Text(
                   text = topic.topic.name,
                   style = when (level) {
                       1 -> MaterialTheme.typography.titleMedium
                       2 -> MaterialTheme.typography.titleSmall
                       else -> MaterialTheme.typography.bodyMedium
                   }.copy(fontWeight = FontWeight.Medium),
                   color = subjectColor
               )

               Box(
                   modifier = Modifier
                       .background(
                           color = subjectColor.copy(alpha = 0.2f),
                           shape = RoundedCornerShape(50)
                       )
                       .padding(horizontal = 8.dp, vertical = 4.dp)
               ) {
                   val progress = topic.prelimsProgress // Or mainsProgress based on context
                   Text(
                       text = "${(progress * 100).toInt()}%",
                       style = MaterialTheme.typography.bodySmall,
                       color = subjectColor
                   )
               }
           }

           if (topic.topic.description?.isNotBlank() == true) {
               Text(
                   text = topic.topic.description,
                   style = MaterialTheme.typography.bodySmall,
                   color = MaterialTheme.colorScheme.onSurfaceVariant,
                   modifier = Modifier.padding(top = 4.dp)
               )
           }

           LinearProgressIndicator(
               progress = { topic.prelimsProgress }, // Or mainsProgress based on context
               modifier = Modifier
                   .fillMaxWidth()
                   .padding(top = 8.dp)
                   .height(4.dp)
                   .clip(RoundedCornerShape(2.dp)),
               color = subjectColor,
               trackColor = subjectColor.copy(alpha = 0.1f)
           )
       }
   }
}

/**
 * Displays a hierarchical list of topics with proper nesting and indentation
 */
@Composable
fun TopicHierarchyList(
  topics: List<TopicWithProgress>,
  subjectColor: Color,
  onTopicClick: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  // Add diagnostic logging for initial load only
  LaunchedEffect(Unit) {
      if (BuildConfig.DEBUG) {
          val topLevelCount = topics.count { it.topic.parentId == null }
          val level1Count = topics.count { it.topic.level == 1 }
          
          // Log hierarchy information
          Timber.d("Total topics: ${topics.size}")
          Timber.d("Topics with null parentId: $topLevelCount")
          Timber.d("Topics with level=1: $level1Count")
          
          // Log potential issues
          if (topLevelCount != level1Count) {
              Timber.e("⚠️ HIERARCHY ISSUE: Not all level 1 topics have null parentId!")
              
              // Find misplaced level 1 topics
              val misplaced = topics.filter { it.topic.level == 1 && it.topic.parentId != null }
              misplaced.forEach { 
                  Timber.e("  Misplaced: ${it.topic.name}, parentId: ${it.topic.parentId}")
              }
          }
      }
  }
  
  // Use derivedStateOf for efficient memoization of topic grouping
  val topicHierarchy by remember(topics) {
      derivedStateOf {
          buildTopicHierarchy(topics)
      }
  }
  
  Column(modifier = modifier) {
      val topLevelTopics = topicHierarchy.first
      val topicChildrenMap = topicHierarchy.second
      
      if (topLevelTopics.isEmpty()) {
          // If no top-level topics found, display an error message
          Text(
              text = "No top-level chapters found. Please check hierarchy.",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(16.dp)
          )
          
          // As a fallback, try to show topics by level instead
          val level1Topics = topics.filter { it.topic.level == 1 }
          if (level1Topics.isNotEmpty()) {
              Text(
                  text = "Showing level 1 topics as fallback:",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
              )
              
              level1Topics.forEach { topLevel ->
                  TopicHierarchyCard(
                      level = 1,
                      topic = topLevel,
                      subjectColor = subjectColor.copy(alpha = 0.7f),  // Dimmed to indicate fallback
                      onClick = { onTopicClick(topLevel.topic.id) }
                  )
              }
          }
          return@Column
      }

      // Render the topic hierarchy efficiently using our recursive function
      topLevelTopics.forEach { topicItem ->
          TopicHierarchyCard(
              level = 1,
              topic = topicItem,
              subjectColor = subjectColor,
              onClick = { onTopicClick(topicItem.topic.id) }
          )
          
          // Render children recursively if they exist
          RenderTopicChildren(
              parentId = topicItem.topic.id,
              level = 2, 
              topicChildrenMap = topicChildrenMap,
              subjectColor = subjectColor,
              onTopicClick = onTopicClick
          )
      }
  }
}

/**
* Helper composable to render topic children recursively
* This avoids the @Composable invocation errors in the recursive approach
*/
@Composable
private fun RenderTopicChildren(
   parentId: Long,
   level: Int,
   topicChildrenMap: Map<Long, List<TopicWithProgress>>,
   subjectColor: Color,
   onTopicClick: (Long) -> Unit
) {
   // Get children at this level
   val children = topicChildrenMap[parentId] ?: return
   
   // Render each child
   children.forEach { childTopic ->
       // Render the child topic card
       TopicHierarchyCard(
           level = level,
           topic = childTopic,
           subjectColor = subjectColor.copy(alpha = if (level == 1) 1f else 0.8f), 
           onClick = { onTopicClick(childTopic.topic.id) }
       )
       
       // Recursively render its children (if any)
       RenderTopicChildren(
           parentId = childTopic.topic.id,
           level = level + 1,
           topicChildrenMap = topicChildrenMap,
           subjectColor = subjectColor,
           onTopicClick = onTopicClick
       )
   }
}

/**
 * Helper function to efficiently build a topic hierarchy map
 * This is optimized to use a single pass through the data
 */
private fun buildTopicHierarchy(topics: List<TopicWithProgress>): Pair<List<TopicWithProgress>, Map<Long, List<TopicWithProgress>>> {
  // Find all top-level topics in a single pass
  val topLevelTopics = topics.filter { it.topic.parentId == null }
  
  // Create a map of parent ID to children in the same pass to avoid multiple iterations
  val childrenMap = topics.asSequence()
       .filter { it.topic.parentId != null }  // Only include topics with a parent
       .groupBy { it.topic.parentId!! }       // Group by parent ID
  
  return Pair(topLevelTopics, childrenMap)
}