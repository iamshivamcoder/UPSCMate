package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.CommonSubjectDetailScreen
import com.example.upscmate.ui.components.syllabus.CommonSubjectOverviewScreen
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.delay
import timber.log.Timber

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
       Timber.d("Loading optional subject ID: $subjectId")
       
       // Set preparation type to MAINS for optional papers
       viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
       
       // IMPORTANT: Always select the subject BEFORE updating from JSON
       // This ensures we maintain focus on this subject during updates
       viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))
       
       // After selecting the subject, update syllabus to get latest content
       // First force an update from the JSON file for this specific subject
       viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJsonForSubject(subjectId))
       
       // Brief delay to ensure database operations complete
       kotlinx.coroutines.delay(300)
       
       // Force refresh to ensure new topics are loaded
       viewModel.onEvent(SyllabusEvent.RefreshTopics)
       
       // Log topics for debugging
       Timber.d("Topics count: ${uiState.topics.size}")
       Timber.d("Topics for subject $subjectId: ${uiState.topics.filter { it.topic.subjectId == subjectId }.map { it.topic.name }}")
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
       viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson) // Force update syllabus
       if (uiState.topics.isEmpty() && !uiState.isLoading) {
           viewModel.onEvent(SyllabusEvent.RefreshTopics)
       }
   }
   
   // Only show Psychology as the optional subject
   val psychologySubject = "Psychology" to "Individual and Social Psychology"
   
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
           
           // Display the Psychology subject card
           SyllabusCard(
               title = psychologySubject.first,
               subtitle = psychologySubject.second,
               progress = 0f,
               onClick = {
                   // Navigate to papers overview
                   navController.navigate("syllabus/optional/psychology")
               }
           )
           
           // Add a debug button to view all topics in the database
           SyllabusCard(
               title = "Debug: View All Topics", 
               subtitle = "Shows all topics in the database for troubleshooting",
               progress = 0f, 
               onClick = {
                   viewModel.onEvent(SyllabusEvent.SelectSubject(null))
                   viewModel.onEvent(SyllabusEvent.RefreshTopics)
                   viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson)
               }
           )
           
           // Display individual papers
           SyllabusSection(
               title = "Psychology Papers Available",
               content = {
                   SyllabusCard(
                       title = "Psychology Paper I",
                       subtitle = "Foundations of Psychology",
                       progress = paperI?.mainsProgress ?: 0f,
                       onClick = {
                           // Navigate directly to Paper I using subject_detail route
                           navController.navigate("subject_detail/21")
                           Timber.d("Navigating to subject_detail/21 for Psychology Paper I")
                       }
                   )
                   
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
                                   Timber.d("Navigating to subject_detail/21 for Psychology Paper I")
                               }
                           )
                           
                           SyllabusCard(
                               title = "Psychology Paper II",
                               subtitle = "Psychology: Issues and Applications",
                               progress = paperII?.mainsProgress ?: 0f,
                               onClick = {
                                   // Navigate directly to Paper II using subject_detail route
                                   navController.navigate("subject_detail/22")
                                   Timber.d("Navigating to subject_detail/22 for Psychology Paper II")
                               }
                           )
                       }
                   )
               }
           )
           
           // Add a message about more content
           SyllabusCard(
               title = "More Coming Soon!",
               subtitle = "We're working on adding more psychology content to help your UPSC preparation",
               progress = 0f,
               onClick = { }
           )
       }
   }
}