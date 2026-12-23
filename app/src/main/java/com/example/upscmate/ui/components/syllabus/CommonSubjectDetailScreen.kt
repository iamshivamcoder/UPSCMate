package com.example.upscmate.ui.components.syllabus

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

/**
 * Delegates Mains subject detail screens to the full CommonSubjectScreen
 * (with TopAppBar, back button, topics hierarchy, Mark Complete toggles, and navigation to TopicDetailScreen).
 */
@Composable
fun CommonSubjectDetailScreen(
    subjectId: Long,
    navController: NavController,
    preparationType: PreparationType,
    viewModel: SyllabusViewModel,
    getSubjectName: (Long) -> String
) {
    CommonSubjectScreen(
        navController = navController,
        title = getSubjectName(subjectId),
        preparationType = preparationType,
        subjectId = subjectId,
        viewModel = viewModel
    )
}