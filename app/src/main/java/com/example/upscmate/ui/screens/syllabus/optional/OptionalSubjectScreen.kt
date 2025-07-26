package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.CommonSubjectDetailScreen
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalSubjectScreen(
   subjectId: Long,
   navController: NavController,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
   val uiState by viewModel.uiState.collectAsState()
   
   LaunchedEffect(subjectId) {
       Timber.d("Loading optional subject ID: $subjectId")

       // Clear any previous errors first
       viewModel.onEvent(SyllabusEvent.ClearError)
       
       // Set preparation type to MAINS for optional papers
       viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))

       // Clear any previous subject selection to avoid data conflicts
       viewModel.onEvent(SyllabusEvent.SelectSubject(null))

       // Then select the current subject
       viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))
       
       // Force refresh to ensure new topics are loaded
       viewModel.onEvent(SyllabusEvent.RefreshTopics)
       
       // Log topics for debugging
       Timber.d("OptionalSubjectScreen loaded for subject ID: $subjectId")
       Timber.d("Topics count: ${uiState.topics.size}")
       Timber.d(
           "Topics for subject $subjectId: ${
               uiState.topics.filter { it.topic.id == subjectId || it.topic.subjectId == subjectId }
                   .map { it.topic.name }
           }"
       )
   }
   
   CommonSubjectDetailScreen(
       subjectId = subjectId,
       navController = navController,
       preparationType = PreparationType.MAINS,  // Optional papers use MAINS preparation type
       viewModel = viewModel,
       getSubjectName = { id ->
           // Try to find subject information from uiState.topics
           val topic = uiState.topics.firstOrNull { it.topic.id == id || it.topic.subjectId == id }
           topic?.topic?.name
               ?: // Fallback to standard names based on ID
               when (id) {
                   21L -> "Psychology Paper I"
                   22L -> "Psychology Paper II"
                   else -> "Optional Subject"
               }
       }
   )
}

