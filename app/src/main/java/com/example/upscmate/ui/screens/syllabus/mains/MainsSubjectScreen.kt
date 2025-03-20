package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
  val uiState by viewModel.uiState.collectAsState()
  val hasInitialized = remember { mutableStateOf(false) }
  
  // Initialize syllabus data if needed
  LaunchedEffect(Unit) {
      if (!hasInitialized.value) {
          Timber.d("Initializing Mains subjects screen")
          viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
          viewModel.onEvent(SyllabusEvent.RefreshTopics)
          hasInitialized.value = true
      }
  }
  
  // Filter for Mains subjects (IDs 11-15)
  val mainsPapers = remember(uiState.topics) {
      uiState.topics
          .filter { it.topic.subjectId in 11L..15L }
          .distinctBy { it.topic.subjectId }
          .sortedBy { it.topic.subjectId }
  }
  
  // Fallback if no subjects found in database
  val fallbackPapers = listOf(
      Triple(11L, "General Studies Paper I", "Indian Heritage, Culture, History & Geography"),
      Triple(12L, "General Studies Paper II", "Governance, Constitution & International Relations"),
      Triple(13L, "General Studies Paper III", "Economy, Science & Technology, Environment"),
      Triple(14L, "General Studies Paper IV", "Ethics, Integrity & Aptitude"),
      Triple(15L, "Essay Paper", "Current Issues & General Essays")
  )
  
  // Use subjects from database if available, otherwise use fallback
  val papers = if (mainsPapers.isNotEmpty()) {
      mainsPapers.map { topic ->
          Triple(
              topic.topic.subjectId,
              topic.topic.name,
              topic.topic.description ?: "UPSC Mains paper"
          )
      }
  } else {
      fallbackPapers
  }
  
  if (hasInitialized.value) {
    Timber.d("Displaying ${papers.size} mains papers")
  }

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
              val (subjectId, title, subtitle) = papers[index]
              
              SyllabusCard(
                  title = title,
                  subtitle = subtitle,
                  progress = mainsPapers.find { it.topic.subjectId == subjectId }?.mainsProgress ?: 0f,
                  onClick = {
                      // Navigate using subject_detail route with appropriate ID
                      if (subjectId != null) {
                          navController.navigate("subject_detail/$subjectId")
                          Timber.d("Navigating to subject_detail/$subjectId for $title")
                      }
                  }
              )
          }
          item {
              SyllabusCard(
                  title = "More Resources Coming Soon",
                  subtitle = "We're working on adding more UPSC Mains preparation resources",
                  progress = 0f,
                  onClick = { }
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

        // Clear any previous errors first
        viewModel.onEvent(SyllabusEvent.ClearError)

        // Clear any previous subject selection to avoid data conflicts
        viewModel.onEvent(SyllabusEvent.SelectSubject(null))

        // Then select the current subject
        viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))

        // Always do a refresh to ensure we have the latest data
        viewModel.onEvent(SyllabusEvent.RefreshTopics)

        // Log the subject being loaded for debugging
        Timber.d("MainsSubjectScreen loaded for subject ID: $subjectId")
    }
    
   CommonSubjectDetailScreen(
       subjectId = subjectId,
       navController = navController,
       preparationType = PreparationType.MAINS,
       viewModel = viewModel,
       getSubjectName = { id ->
           // Try to find subject information from uiState.topics
           val topic = uiState.topics.firstOrNull { it.topic.subjectId == id }
           if (topic != null) {
               topic.topic.name
           } else {
               // Fallback to standard names based on ID
               when (id) {
                   11L -> "GS Paper I"
                   12L -> "GS Paper II" 
                   13L -> "GS Paper III"
                   14L -> "GS Paper IV"
                   15L -> "Essay"
                   else -> "Subject Details"
               }
           }
       }
   )
}