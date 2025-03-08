package com.example.upscmate.ui.screens.syllabus.mains

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.ErrorState
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusHelper
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.data.database.entity.syllabus.PreparationType

@Composable
fun MainsScreen(
   navController: NavController,
   modifier: Modifier = Modifier,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
   val papers = listOf(
       "General Studies Paper I" to "Indian Heritage, Culture, History & Geography",
       "General Studies Paper II" to "Governance, Constitution & International Relations",
       "General Studies Paper III" to "Economy, Science & Technology, Environment",
       "General Studies Paper IV" to "Ethics, Integrity & Aptitude",
       "Essay Paper" to "Current Issues & General Essays"
   )

   val uiState by viewModel.uiState.collectAsState()
   
   // Use remember to track initialization state
   val hasInitialized = remember { mutableStateOf(false) }

   // Only trigger initialization once
   LaunchedEffect(Unit) {
       if (!hasInitialized.value) {
           viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
           if (uiState.topics.isEmpty() && !uiState.isLoading) {
               viewModel.onEvent(SyllabusEvent.RefreshTopics)
           }
           hasInitialized.value = true
       }
   }

   Scaffold(
       topBar = {
           SyllabusTopBar(
               title = "UPSC Mains",
               navController = navController
           )
       }
   ) { padding ->
       when {
           uiState.isLoading -> {
               Column(
                   modifier = Modifier
                       .fillMaxSize()
                       .padding(padding),
                   verticalArrangement = Arrangement.Center,
                   horizontalAlignment = Alignment.CenterHorizontally
               ) {
                   CircularProgressIndicator()
                   Text("Loading syllabus...", modifier = Modifier.padding(top = 16.dp))
               }
           }
           !uiState.error.isNullOrBlank() -> {
               Column(
                   modifier = Modifier
                       .fillMaxSize()
                       .padding(padding),
                   verticalArrangement = Arrangement.Center,
                   horizontalAlignment = Alignment.CenterHorizontally
               ) {
                   Text("Error: ${uiState.error}")
                   Button(
                       onClick = { 
                           viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
                       }
                   ) {
                       Text("Initialize Syllabus")
                   }
               }
           }
           else -> {
               LazyColumn(
                   modifier = Modifier
                       .fillMaxSize()
                       .padding(padding)
                       .padding(16.dp),
                   verticalArrangement = Arrangement.spacedBy(8.dp)
               ) {
                   items(papers.size) { index ->
                       val (title, subtitle) = papers[index]
                       
                       // Find subject ID for correct navigation
                       val subjectId = when(title) {
                           "General Studies Paper I" -> 11L
                           "General Studies Paper II" -> 12L 
                           "General Studies Paper III" -> 13L
                           "General Studies Paper IV" -> 14L
                           "Essay Paper" -> 15L
                           else -> null
                       }
                       
                       SyllabusCard(
                           title = title,
                           subtitle = subtitle,
                           onClick = {
                               // Navigate using subject_detail route with appropriate ID
                               if (subjectId != null) {
                                   navController.navigate("subject_detail/$subjectId")
                                   android.util.Log.d("MainsScreen", "Navigating to subject_detail/$subjectId for $title")
                              }
                           }
                       )
                   }
               }
           }
       }
   }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsSubjectScreen(
    subjectId: Long,
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Set the current subject and preparation type when the screen is displayed
    LaunchedEffect(subjectId) {
        // Set preparation type to MAINS and subject to the provided ID
        viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.SelectPreparationType(
            com.example.upscmate.data.database.entity.syllabus.PreparationType.MAINS
        ))
        viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.SelectSubject(subjectId))
        
        // Refresh topics if needed
        if (uiState.topics.isEmpty()) {
            viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.RefreshTopics)
        }
    }

    // Get subject name for the title
    val subjectName = uiState.subject?.name ?: when (subjectId) {
        11L -> "GS Paper I"
        12L -> "GS Paper II" 
        13L -> "GS Paper III"
        14L -> "GS Paper IV"
        15L -> "Essay"
        else -> "Subject Details"
    }

    Scaffold(
        topBar = {
            SyllabusTopBar(
                title = subjectName,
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No topics available for this subject",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    // Build hierarchical sections using the common helper
                    val sections = SyllabusHelper.buildHierarchicalSections(uiState.topics, subjectId)
                    
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(horizontal = 16.dp)
                    ) {
                        // Display success message if present
                        uiState.message?.let { message ->
                            item {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                        
                        // Display each section
                        items(sections) { section ->
                            ChapterSection(
                                chapterName = section.title,
                                topics = section.topics.map { topicData ->
                                    topicData.title to topicData.subtopics
                                },
                                initiallyExpanded = false, // Set to collapsed by default
                                viewModel = viewModel,
                                onSubtopicClick = { topic, subtopic ->
                                    Log.d("MainsSubjectScreen", "Selected: $topic - $subtopic")
                                }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}