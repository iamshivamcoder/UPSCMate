package com.example.upscmate.ui.screens.syllabus.topic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.upscmate.ui.components.common.IconButton
import com.example.upscmate.ui.components.common.feedback.LoadingSpinner
import com.example.upscmate.ui.components.syllabus.EnhancedSubtopicContent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusTopicViewModel
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailScreen(
   topicId: Long,
   onBackClick: () -> Unit,
   viewModel: SyllabusTopicViewModel = hiltViewModel()
) {
   // Load topic data when screen is displayed
   LaunchedEffect(topicId) {
       viewModel.loadTopicDetails(topicId)
   }
   
   // Collect UI state
   val uiState by viewModel.uiState.collectAsState()
   val topic = uiState.currentTopic
   val scrollState = rememberScrollState()
   
   Scaffold(
       topBar = {
           TopAppBar(
               title = { Text(topic?.name ?: "Topic Details") },
               navigationIcon = {
                   IconButton(
                       icon = Icons.AutoMirrored.Filled.ArrowBack,
                       contentDescription = "Back",
                       onClick = onBackClick,
                       color = MaterialTheme.colorScheme.primary
                   )
               },
               colors = TopAppBarDefaults.topAppBarColors(
                   containerColor = MaterialTheme.colorScheme.surface,
                   titleContentColor = MaterialTheme.colorScheme.primary
               )
           )
       }
   ) { padding ->
       Box(
           modifier = Modifier
               .fillMaxSize()
               .padding(padding),
           contentAlignment = Alignment.Center
       ) {
           if (uiState.isLoading) {
               LoadingSpinner(message = "Loading topic details...")
           } else if (topic != null) {
               Column(
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(16.dp)
                       .verticalScroll(scrollState)
               ) {
                   // Topic Header Card
                   Card(
                       modifier = Modifier.fillMaxWidth(),
                       colors = CardDefaults.cardColors(
                           containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                       ),
                       elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                   ) {
                       Column(
                           modifier = Modifier.padding(16.dp)
                       ) {
                           Text(
                               text = topic.name,
                               style = MaterialTheme.typography.headlineSmall,
                               fontWeight = FontWeight.Bold
                           )
                           
                           if (topic.description != null) {
                               Spacer(modifier = Modifier.height(8.dp))
                               Text(
                                   text = topic.description,
                                   style = MaterialTheme.typography.bodyMedium
                               )
                           }
                           
                           Spacer(modifier = Modifier.height(12.dp))
                           
                           // Progress indicator
                           val progress = uiState.progress ?: 0f
                           Text(
                               text = "Progress: ${(progress * 100).toInt()}%",
                               style = MaterialTheme.typography.bodyMedium
                           )
                           Spacer(modifier = Modifier.height(4.dp))
                           LinearProgressIndicator(
                               progress = { progress },
                               modifier = Modifier.fillMaxWidth()
                           )
                       }
                   }
                   
                   Spacer(modifier = Modifier.height(16.dp))
                   
                   // Content Section
                   Card(
                       modifier = Modifier.fillMaxWidth(),
                       colors = CardDefaults.cardColors(
                           containerColor = MaterialTheme.colorScheme.surface
                       ),
                       elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                   ) {
                       Column(modifier = Modifier.padding(16.dp)) {
                           Text(
                               text = "Content",
                               style = MaterialTheme.typography.titleMedium,
                               fontWeight = FontWeight.Bold
                           )
                           
                           Spacer(modifier = Modifier.height(12.dp))
                           
                           // Convert topic data to JSON for EnhancedSubtopicContent
                           val topicJson = convertTopicToJson(topic)
                           
                           // Use the EnhancedSubtopicContent component to display content
                           if (topic.subSubtopics != null && topic.subSubtopics.isNotEmpty()) {
                               EnhancedSubtopicContent(
                                   subtopicJson = topicJson,
                                   modifier = Modifier.fillMaxWidth()
                               )
                           } else if (topic.content != null) {
                               Text(text = topic.content)
                           } else {
                               Text(
                                   text = "No detailed content available for this topic",
                                   style = MaterialTheme.typography.bodyMedium,
                                   color = MaterialTheme.colorScheme.onSurfaceVariant
                               )
                           }
                       }
                   }
               }
           } else if (uiState.error != null) {
               Text(
                   text = uiState.error ?: "Failed to load topic details",
                   style = MaterialTheme.typography.bodyLarge,
                   textAlign = TextAlign.Center,
                   modifier = Modifier.padding(16.dp)
               )
           } else {
               Text(
                   text = "No topic found with ID: $topicId",
                   style = MaterialTheme.typography.bodyLarge
               )
           }
       }
   }
}

/**
* Helper function to convert a topic entity to JSON string format
* that can be used by EnhancedSubtopicContent
*/
private fun convertTopicToJson(topic: com.example.upscmate.domain.model.syllabus.Topic): String {
   val jsonObject = JSONObject()
   
   // First check if topic has attributes (new format)
   val subSubtopics = topic.subSubtopics
   
   if (subSubtopics != null && subSubtopics.isNotEmpty()) {
       val subSubtopicsArray = org.json.JSONArray()
       
       // Convert each subSubtopic with attributes
       subSubtopics.forEach { subSubtopic ->
           val subSubtopicJson = JSONObject()
           subSubtopicJson.put("name", subSubtopic.name)
           
           if (subSubtopic.attributes != null && subSubtopic.attributes.isNotEmpty()) {
               val attributesArray = org.json.JSONArray()
               subSubtopic.attributes.forEach { attribute ->
                   attributesArray.put(attribute)
               }
               subSubtopicJson.put("attributes", attributesArray)
           }
           
           subSubtopicsArray.put(subSubtopicJson)
       }
       
       jsonObject.put("subSubtopics", subSubtopicsArray)
   } 
   // Fallback to legacy format
   else if (topic.content != null) {
       jsonObject.put("content", topic.content)
   }
   
   return jsonObject.toString()
}