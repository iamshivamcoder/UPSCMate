package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.CommonSubjectScreen
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import timber.log.Timber

@Composable
fun OptionalSubjectScreen(
   subjectId: Long,
   navController: NavController,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
   val uiState by viewModel.uiState.collectAsState()
   
   LaunchedEffect(subjectId) {
       Timber.d("Loading optional subject ID: $subjectId")

       viewModel.onEvent(SyllabusEvent.ClearError)
       viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
       viewModel.onEvent(SyllabusEvent.SelectSubject(null))
       viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))
       viewModel.onEvent(SyllabusEvent.RefreshTopics)
       
       Timber.d("OptionalSubjectScreen loaded for subject ID: $subjectId")
       Timber.d("Topics count: ${uiState.topics.size}")
       Timber.d(
           "Topics for subject $subjectId: ${
               uiState.topics.filter { it.topic.id == subjectId || it.topic.subjectId == subjectId }
                   .map { it.topic.name }
           }"
       )
   }

    val getSubjectName: (Long) -> String = { id ->
        val topic = uiState.topics.firstOrNull { it.topic.id == id || it.topic.subjectId == id }
        topic?.topic?.name ?: when (id) {
            21L -> "Psychology Paper I"
            22L -> "Psychology Paper II"
            else -> "Optional Subject"
        }
    }

    CommonSubjectScreen(
        navController = navController,
        title = getSubjectName(subjectId),
        preparationType = PreparationType.MAINS, // Optional papers use MAINS preparation type
        subjectId = subjectId,
        viewModel = viewModel
    )
}
