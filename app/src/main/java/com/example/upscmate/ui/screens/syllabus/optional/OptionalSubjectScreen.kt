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
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.components.syllabus.CommonSubjectDetailScreen
import com.example.upscmate.ui.components.syllabus.CommonSubjectOverviewScreen
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.model.SectionData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.components.common.feedback.FullScreenError as ErrorState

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
        // Set preparation type to MAINS for optional papers
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
        viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))
        
        // Refresh topics if needed
        if (uiState.topics.isEmpty() && !uiState.isLoading) {
            // Try initializing first for empty topics
            viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
        } else {
            // Just refresh topics if we already have some
            viewModel.onEvent(SyllabusEvent.RefreshTopics)
        }
    }
    
    CommonSubjectDetailScreen(
        subjectId = subjectId,
        navController = navController,
        preparationType = PreparationType.MAINS,  // Optional papers use MAINS preparation type
        viewModel = viewModel,
        getSubjectName = { id ->
            when (id) {
                21L -> "Psychology Paper I"
                22L -> "Psychology Paper II" 
                else -> "Optional Subject"
            }
        }
    )
}

@Composable
fun OptionalScreen(
   navController: NavController,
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

   CommonSubjectOverviewScreen(
       navController = navController,
       title = "Optional Subjects",
       preparationType = PreparationType.MAINS,  // Optional papers use MAINS preparation type
       viewModel = viewModel
   ) {
       Column(
           modifier = Modifier
               .fillMaxSize()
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