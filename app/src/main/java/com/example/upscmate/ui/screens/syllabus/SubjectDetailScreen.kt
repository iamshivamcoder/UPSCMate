package com.example.upscmate.ui.screens.syllabus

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.ErrorState
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.model.TopicGroupItem
import com.example.upscmate.ui.screens.syllabus.components.SubjectContent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subjectId: Long,
    viewModel: SyllabusViewModel = hiltViewModel(),
    navController: NavController,
    navigator: NavController // changed AppNavigator to NavController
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
                onNavigateBack = { navigator.navigateUp() } // updated the navigation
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
                           progress = topic.topic.overallProgress,
                           subtopics = listOf(topic.topic.description ?: "")
                       )
                   }
                   
                   SubjectContent(
                       subject = uiState.subject?.name ?: "",
                       topics = topics,
                       onTopicProgressUpdate = { id, progress ->
                           viewModel.viewModelScope.launch {
                               try {
                                   viewModel.updateTopicProgress(id, progress)
                               } catch (e: Exception) {
                                   // Handle error through UI state
                                   viewModel.onEvent(
                                       SyllabusEvent.ClearError
                                   )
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

@Composable
private fun TopicCard(
    topic: SyllabusViewModel.TopicData,
    viewModel: SyllabusViewModel,
    onTopicClick: ((Long) -> Unit)? = null
) {
    var showProgressDialog by remember { mutableStateOf(false) }
    
    // Log topic data when it changes
    LaunchedEffect(topic.id, topic.progress) {
        android.util.Log.d("TopicTracking", "Displaying topic ${topic.title} (ID: ${topic.id}) with progress: ${topic.progress}")
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Topic header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                
                // Progress indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${(topic.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Progress bar
            LinearProgressIndicator(
                progress = { topic.progress },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            // Subtopics
            topic.subtopics.forEach { subtopic ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            showProgressDialog = true
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = subtopic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    
    // Progress selector dialog
    if (showProgressDialog) {
        var updating by remember { mutableStateOf(false) }
        var updateError by remember { mutableStateOf<String?>(null) }
        
        AlertDialog(
            onDismissRequest = { 
                if (!updating) showProgressDialog = false 
            },
            title = { Text("Set Topic Progress") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Select progress level for this topic:")
                    
                    // Error message if any
                    if (updateError != null) {
                        Text(
                            text = updateError!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    
                    // Progress options
                    listOf(
                        0f to "Not Started (0%)",
                        0.25f to "Just Started (25%)",
                        0.5f to "In Progress (50%)",
                        0.75f to "Almost Done (75%)",
                        1f to "Completed (100%)"
                    ).forEach { (progress, label) ->
                        val isCurrentProgress = progress == topic.progress
                        
                        Button(
                            onClick = {
                                updating = true
                                updateError = null
                                android.util.Log.d("SyllabusUpdate", "Updating topic ${topic.title} to $progress")
                                
                                // Use coroutine to perform update
                                viewModel.viewModelScope.launch {
                                    try {
                                        viewModel.updateTopicProgress(topic.id, progress)
                                        updating = false
                                        showProgressDialog = false
                                    } catch (e: Exception) {
                                        updating = false
                                        updateError = e.message ?: "Unknown error occurred"
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !updating && !isCurrentProgress,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCurrentProgress) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(label)
                        }
                    }
                    
                    if (updating) {
                        Spacer(modifier = Modifier.height(8.dp))
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showProgressDialog = false },
                    enabled = !updating
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    viewModel: SyllabusViewModel
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Chapter Header
            Text(
                text = chapterName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Topics
            topics.forEach { (topic, subtopics) ->
                TopicItem(
                    topicName = topic,
                    subtopics = subtopics
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopicItem(
    topicName: String,
    subtopics: List<String>,
    onTopicClick: ((String, String?) -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Topic Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topicName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Subtopics (can be expanded later)
            subtopics.forEach { subtopic ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = subtopic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}