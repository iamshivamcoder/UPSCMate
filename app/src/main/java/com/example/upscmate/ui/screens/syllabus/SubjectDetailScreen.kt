package com.example.upscmate.ui.screens.syllabus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.ErrorState
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.content.ContentInteraction
import com.example.upscmate.ui.components.content.ContentRendererFactory
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.components.syllabus.TopicContentRenderer
import com.example.upscmate.ui.model.TopicGroupItem
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.util.syllabus.ContentBlock
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subjectId: Long,
    viewModel: SyllabusViewModel = hiltViewModel(),
    navController: NavController,
    contentRendererFactory: ContentRendererFactory = ContentRendererFactory()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val viewModelScope = rememberCoroutineScope()
    
    LaunchedEffect(subjectId) {
        viewModel.setCurrentSubject(subjectId)
    }

    Scaffold(
        topBar = {
            SyllabusTopBar(
                title = uiState.subject?.name ?: "Subject Details",
                navController = navController,
                onNavigateBack = { navController.navigateUp() }
            )
        }
    ) { padding ->
       when {
           uiState.isLoading -> {
               LoadingIndicator(
                   modifier = Modifier.padding(padding)
               )
           }
           uiState.error != null -> {
               ErrorState(
                   message = uiState.error!!,
                   onRetry = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                   modifier = Modifier.padding(padding)
               )
           }
           else -> {
                if (uiState.topics.isEmpty()) {
                    // Empty state with direct action
                   Column(
                       modifier = Modifier
                           .fillMaxSize()
                           .padding(padding)
                           .padding(16.dp),
                       horizontalAlignment = Alignment.CenterHorizontally,
                       verticalArrangement = Arrangement.Center
                   ) {
                       Text(
                           text = "No topics available",
                           style = MaterialTheme.typography.titleLarge,
                           color = MaterialTheme.colorScheme.onSurfaceVariant
                       )
                       Spacer(modifier = Modifier.height(8.dp))
                       Text(
                           text = "The topics for this subject haven't been loaded yet",
                           style = MaterialTheme.typography.bodyLarge,
                           color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                           textAlign = TextAlign.Center
                       )
                       Spacer(modifier = Modifier.height(24.dp))
                       var isLoading by remember { mutableStateOf(false) }
                       val message = uiState.message
                       
                       LaunchedEffect(message) {
                           if (message != null && message.contains("Topics initialized successfully")) {
                               isLoading = false
                           }
                       }
                       
                       Button(
                           onClick = { 
                               // Set loading state first
                               isLoading = true
                               // Then initialize syllabus in a separate coroutine
                               viewModelScope.launch {
                                   viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
                                   // Don't reset loading state here - let LaunchedEffect handle it
                               }
                           },
                           enabled = !isLoading
                       ) {
                           if (isLoading) {
                               CircularProgressIndicator(
                                   modifier = Modifier.size(24.dp),
                                   color = MaterialTheme.colorScheme.onPrimary
                               )
                               Spacer(modifier = Modifier.width(8.dp))
                           }
                           Text("Initialize Topics")
                       }
                       Spacer(modifier = Modifier.height(8.dp))
                       Button(
                           onClick = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                           enabled = !isLoading
                       ) {
                           Text("Refresh")
                       }
                       
                       if (isLoading) {
                           Spacer(modifier = Modifier.height(16.dp))
                           Text(
                               text = "Initializing topics, please wait...",
                               style = MaterialTheme.typography.bodyMedium,
                               color = MaterialTheme.colorScheme.primary
                           )
                       }
                   }
               } else {
                Column(modifier = Modifier.padding(padding)) {
                    // Success message if present
                    uiState.message?.let { message ->
                       Box(
                           modifier = Modifier
                               .fillMaxWidth()
                               .padding(16.dp)
                               .background(
                                   color = MaterialTheme.colorScheme.primaryContainer,
                                   shape = RoundedCornerShape(8.dp)
                               )
                               .padding(16.dp)
                       ) {
                           Text(
                               text = message,
                               color = MaterialTheme.colorScheme.onPrimaryContainer,
                               style = MaterialTheme.typography.bodyMedium
                           )
                       }
                   }
                   
                   val topics = uiState.topics.map { topic ->
                       TopicGroupItem(
                           id = topic.topic.id,
                           title = topic.topic.name,
                           description = topic.topic.description,
                           progress = topic.prelimsProgress,
                           subtopics = listOf(topic.topic.description ?: "")
                       )
                   }
                   
                   // Create content blocks for rendering
                   val contentBlocks = topics.map { topicItem ->
                       ContentBlock(
                           type = "topic",
                           content = topicItem.title,
                           metadata = mapOf(
                               "id" to topicItem.id.toString(),
                               "description" to (topicItem.description ?: ""),
                               "progress" to topicItem.progress.toString()
                           )
                       )
                   }
                   
                   // Use TopicContentRenderer with correct parameters
                   TopicContentRenderer(
                       title = uiState.subject?.name ?: "Subject Content",
                       description = uiState.subject?.description,
                       contentBlocks = contentBlocks,
                       rendererFactory = contentRendererFactory,
                       onInteraction = { interaction ->
                           // Handle interaction if needed
                           when (interaction) {
                               is ContentInteraction.NavigateToTopic -> {
                                   val topicId = interaction.topicId.toLongOrNull()
                                   if (topicId != null) {
                                       viewModel.onEvent(SyllabusEvent.NavigateToSubtopic(topicId))
                                   }
                               }
                               else -> {
                                   // Extract topic ID and progress from interaction data if possible
                                   val topicId = (interaction as? ContentInteraction.BookmarkContent)?.contentId?.toLongOrNull()
                                   if (topicId != null) {
                                       viewModelScope.launch {
                                           try {
                                               viewModel.updateTopicProgress(topicId, 1.0f) // Mark as completed
                                           } catch (e: Exception) {
                                               viewModel.onEvent(SyllabusEvent.ClearError)
                                           }
                                       }
                                   }
                               }
                           }
                       }
                   )
                }
                }
           }
       }
   }
}