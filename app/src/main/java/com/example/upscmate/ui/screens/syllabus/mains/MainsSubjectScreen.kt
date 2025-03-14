package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import timber.log.Timber

@Composable
fun MainsScreen(
   navController: NavController,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
  val papers = listOf(
      "General Studies Paper I" to "Indian Heritage, Culture, History & Geography",
      "General Studies Paper II" to "Governance, Constitution & International Relations",
      "General Studies Paper III" to "Economy, Science & Technology, Environment",
      "General Studies Paper IV" to "Ethics, Integrity & Aptitude",
      "Essay Paper" to "Current Issues & General Essays"
  )

  CommonSubjectOverviewScreen(
      navController = navController,
      title = "UPSC Mains",
      preparationType = PreparationType.MAINS,
      viewModel = viewModel
  ) {
      LazyColumn(
          modifier = Modifier
              .fillMaxSize()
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
                          Timber.d("Navigating to subject_detail/$subjectId for $title")
                      }
                  }
              )
          }
      }
  }
}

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
       preparationType = PreparationType.MAINS,
       viewModel = viewModel,
       getSubjectName = { id ->
           when (id) {
               11L -> "GS Paper I"
               12L -> "GS Paper II" 
               13L -> "GS Paper III"
               14L -> "GS Paper IV"
               15L -> "Essay"
               else -> "Subject Details"
           }
       }
   )
}