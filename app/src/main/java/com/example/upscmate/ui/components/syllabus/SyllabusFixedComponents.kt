package com.example.upscmate.ui.components.syllabus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.BackwardCompatColors
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
* Modified ChapterSection component to handle suspension functions correctly
*/
@Composable
fun ChapterSectionFixed(
   chapterName: String,
   topics: List<Pair<String, List<String>>>,
   modifier: Modifier = Modifier,
   initiallyExpanded: Boolean = false,
   viewModel: SyllabusViewModel? = null,
   onSubtopicClick: ((String, String) -> Unit)? = null
) {
   var isExpanded by remember { mutableStateOf(initiallyExpanded) }
   var selectedSubtopic by remember { mutableStateOf<String?>(null) }
   var selectedTopicId by remember { mutableStateOf<Long?>(null) }
   
   // Get progress map from ViewModel
   val topicProgressMap = viewModel?.topicProgressMap?.collectAsState()?.value ?: emptyMap()
   val subtopicProgress = remember { mutableStateMapOf<String, Float>() }
   
   // Coroutine scope for launching suspend functions
   val coroutineScope = rememberCoroutineScope()
   
   // Update the local progress map whenever the ViewModel's map changes
   LaunchedEffect(topicProgressMap) {
       android.util.Log.d("ChapterSection", "Progress map updated: ${topicProgressMap.size} entries")
       topics.forEach { (topicName, subtopics) ->
           // Safe async topic lookup
           coroutineScope.launch {
               val topic = viewModel?.getTopicByName(topicName)
               
               if (topic != null) {
                   // Found in ViewModel, use stored progress
                   val progress = topicProgressMap[topic.id] ?: 0f
                   android.util.Log.d("ChapterSection", "Found topic: $topicName (ID: ${topic.id}) with progress: $progress")
                   subtopics.forEach { subtopic ->
                       subtopicProgress[subtopic] = progress
                   }
               }
           }
       }
   }

   Card(
       modifier = modifier.fillMaxWidth(),
       shape = RoundedCornerShape(12.dp),
       colors = CardDefaults.cardColors(
           containerColor = MaterialTheme.colorScheme.surface
       )
   ) {
       Column(
           modifier = Modifier.padding(16.dp),
           verticalArrangement = Arrangement.spacedBy(24.dp)
       ) {
           // Chapter header
           Row(
               modifier = Modifier
                   .fillMaxWidth()
                   .clickable { isExpanded = !isExpanded },
               horizontalArrangement = Arrangement.SpaceBetween,
               verticalAlignment = Alignment.CenterVertically
           ) {
               Text(
                   text = chapterName,
                   style = MaterialTheme.typography.headlineMedium,
                   color = ThemeConfig.AppColors.study,
                   fontWeight = FontWeight.Bold
               )
               
               Icon(
                   imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                   contentDescription = if (isExpanded) "Collapse" else "Expand",
                   tint = ThemeConfig.AppColors.study,
                   modifier = Modifier.padding(start = 8.dp)
               )
           }

           // Topics list
           AnimatedVisibility(
               visible = isExpanded,
               enter = expandVertically(),
               exit = shrinkVertically()
           ) {
               Column(
                   modifier = Modifier.padding(top = 16.dp),
                   verticalArrangement = Arrangement.spacedBy(16.dp)
               ) {
                   topics.forEach { (topic, subtopics) ->
                       TopicGroupFixed(
                           topicName = topic,
                           subtopics = subtopics,
                           subtopicProgress = subtopicProgress,
                           onSubtopicClick = { subtopic, topicId ->
                               // First try to use the direct callback
                               if (onSubtopicClick != null) {
                                   onSubtopicClick(topic, subtopic)
                               } else {
                                   // Fall back to the old behavior
                                   selectedSubtopic = subtopic
                                   selectedTopicId = topicId
                               }
                           },
                           viewModel = viewModel,
                           coroutineScope = coroutineScope
                       )
                       Spacer(modifier = Modifier.height(8.dp))
                   }
               }
           }
       }
   }
   
   // Progress bottom sheet (only use if onSubtopicClick isn't provided)
   if (onSubtopicClick == null && selectedSubtopic != null && selectedTopicId != null) {
       val currentProgress = subtopicProgress[selectedSubtopic] ?: 0f
       
       TopicProgressTracker(
           topicName = selectedSubtopic!!,
           currentProgress = currentProgress,
           viewModel = viewModel,
           onDismiss = { 
               selectedSubtopic = null 
               selectedTopicId = null
           }
       )
   }
}

/**
 * Fixed version of TopicGroup that properly handles suspend functions
 */
@Composable
private fun TopicGroupFixed(
    topicName: String,
    subtopics: List<String>,
    subtopicProgress: SnapshotStateMap<String, Float>,
    onSubtopicClick: (String, Long) -> Unit,
    viewModel: SyllabusViewModel? = null,
    coroutineScope: CoroutineScope
) {
    var isExpanded by remember { mutableStateOf(true) }
    val topicProgressMap = viewModel?.topicProgressMap?.collectAsState()?.value ?: emptyMap()
    
    // State for topic and its ID
    var topic by remember { mutableStateOf<com.example.upscmate.domain.model.syllabus.Topic?>(null) }
    var topicId by remember { mutableStateOf(topicName.hashCode().toLong()) }
    
    // Load topic data asynchronously
    LaunchedEffect(topicName) {
        coroutineScope.launch {
            val loadedTopic = viewModel?.getTopicByName(topicName)
            topic = loadedTopic
            if (loadedTopic != null) {
                topicId = loadedTopic.id
                android.util.Log.d("TopicGroup", "Found topic in database: $topicName with ID: $topicId")
            } else {
                android.util.Log.d("TopicGroup", "Topic not found in database, using hash ID: $topicId")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f))
            .padding(12.dp)
    ) {
        // Topic header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = topicName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            
            Icon(
                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Subtopics list
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subtopics.forEach { subtopic ->
                    val topicProgress = topic?.let { 
                        topicProgressMap[it.id] ?: it.overallProgress 
                    } ?: 0f
                    
                    SubtopicItemFixed(
                        subtopicName = subtopic,
                        progress = subtopicProgress[subtopic] ?: topicProgress,
                        onClick = { onSubtopicClick(subtopic, topicId) }
                    )
                }
            }
        }
    }
}

/**
 * Displays a subtopic item with a circular progress indicator
 */
@Composable
private fun SubtopicItemFixed(
    subtopicName: String,
    progress: Float,
    onClick: () -> Unit
) {
    LaunchedEffect(progress) {
        android.util.Log.d("SyllabusUI", "Drawing SubtopicItem: $subtopicName with progress $progress")
    }

    val progressColor = when {
        progress >= 1f -> BackwardCompatColors.completed
        progress >= 0.5f -> BackwardCompatColors.good
        progress >= 0.25f -> BackwardCompatColors.in_progress
        else -> BackwardCompatColors.not_started
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(progressColor.copy(alpha = 0.05f))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Progress indicator
        Box(
            modifier = Modifier
                .size(54.dp)
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
                color = progressColor,
                trackColor = progressColor.copy(alpha = 0.1f),
                strokeWidth = 4.dp
            )
            
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyLarge,
                color = progressColor,
                modifier = Modifier.padding(2.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = subtopicName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}