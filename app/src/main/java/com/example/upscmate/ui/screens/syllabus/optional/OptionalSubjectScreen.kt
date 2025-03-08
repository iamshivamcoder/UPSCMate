// ... existing code ...
package com.example.upscmate.ui.screens.syllabus.optional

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.ErrorState
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusHelper
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalSubjectScreen(
    subjectId: Long,
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Set the current subject and preparation type when the screen is displayed
    LaunchedEffect(subjectId) {
        // Set preparation type to MAINS for optional papers (more appropriate than BOTH)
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
        21L -> "Psychology Paper I"
        22L -> "Psychology Paper II" 
        else -> "Optional Subject"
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
                    // Build hierarchical sections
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
                                    Log.d("OptionalSubjectScreen", "Selected: $topic - $subtopic")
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

@Composable
fun OptionalScreen(
   navController: NavController,
   modifier: Modifier = Modifier,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
   val uiState by viewModel.uiState.collectAsState()
   
   // Initialize syllabus data if needed
   LaunchedEffect(Unit) {
       viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
       if (uiState.topics.isEmpty() && !uiState.isLoading) {
           viewModel.onEvent(SyllabusEvent.RefreshTopics)
       }
   }
   
   val optionalSubjects = listOf(
       "Anthropology" to "Social and Cultural Anthropology",
       "Economics" to "Micro, Macro and Development Economics",
       "Geography" to "Physical, Human and Economic Geography",
       "History" to "Ancient, Medieval and Modern History",
       "Mathematics" to "Pure and Applied Mathematics",
       "Philosophy" to "Indian and Western Philosophy",
       "Political Science" to "Political Theory and International Relations",
       "Psychology" to "Individual and Social Psychology",
       "Public Administration" to "Theory and Practice of Administration",
       "Sociology" to "Social Theory and Indian Society"
   )

   Scaffold(
       topBar = {
           SyllabusTopBar(
               title = "Optional Subjects",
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
                   Text("Loading optional subjects...", modifier = Modifier.padding(top = 16.dp))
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
               Column(
                   modifier = Modifier
                       .fillMaxSize()
                       .padding(padding)
                       .padding(16.dp),
                   verticalArrangement = Arrangement.spacedBy(8.dp)
               ) {
                   // Find the psychology papers in the database
                   val paperI = uiState.topics.find { it.topic.name == "Psychology Paper I" }
                   val paperII = uiState.topics.find { it.topic.name == "Psychology Paper II" }
                   
                   // Display the papers from the optionalSubjects list
                   optionalSubjects.forEach { (subject, description) ->
                       SyllabusCard(
                           title = subject,
                           subtitle = description,
                           progress = 0f,
                           onClick = {
                               // Navigate to papers overview
                               navController.navigate("syllabus/optional/${subject.lowercase()}")
                           }
                       )
                   }
                   
                   // Display individual papers
                   SyllabusSection(
                       title = "Psychology Papers",
                       content = {
                           SyllabusCard(
                               title = "Psychology Paper I",
                               subtitle = "Foundations of Psychology",
                               progress = paperI?.mainsProgress ?: 0f,
                               onClick = {
                                   // Navigate directly to Paper I using subject_detail route
                                   navController.navigate("subject_detail/21")
                                   android.util.Log.d("OptionalScreen", "Navigating to subject_detail/21 for Psychology Paper I")
                               }
                           )
                           
                           SyllabusCard(
                               title = "Psychology Paper II",
                               subtitle = "Psychology: Issues and Applications",
                               progress = paperII?.mainsProgress ?: 0f,
                               onClick = {
                                   // Navigate directly to Paper II using subject_detail route
                                   navController.navigate("subject_detail/22")
                                   android.util.Log.d("OptionalScreen", "Navigating to subject_detail/22 for Psychology Paper II")
                               }
                           )
                       }
                   )
               }
           }
       }
   }
}

/**
 * Build hierarchical sections from the flat list of topics
 */
private fun buildHierarchicalSections(
    topics: List<com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress>,
    subjectId: Long
): List<SectionData> {
    // Use the standardized implementation from SyllabusHelper
    return SyllabusHelper.buildHierarchicalSections(topics, subjectId)
}