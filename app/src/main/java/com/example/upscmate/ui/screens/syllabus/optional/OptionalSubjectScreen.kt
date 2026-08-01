package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.CommonSubjectScreen
import com.example.upscmate.ui.components.syllabus.SubjectNameResolver
import com.example.upscmate.ui.components.syllabus.SyllabusSubjectInitEffect
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun OptionalSubjectScreen(
   subjectId: Long,
   navController: NavController,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
   
    // Use centralized initialization effect - eliminates duplicate code
    // Note: Optional papers use MAINS preparation type
    SyllabusSubjectInitEffect(
        subjectId = subjectId,
        preparationType = PreparationType.MAINS,
        viewModel = viewModel,
        screenName = "OptionalSubjectScreen"
    )

    CommonSubjectScreen(
        navController = navController,
        // Use centralized name resolver - eliminates duplicate fallback logic
        title = SubjectNameResolver.getSubjectName(subjectId, uiState.topics, PreparationType.MAINS),
        preparationType = PreparationType.MAINS, // Optional papers use MAINS preparation type
        subjectId = subjectId,
        viewModel = viewModel
    )
}
