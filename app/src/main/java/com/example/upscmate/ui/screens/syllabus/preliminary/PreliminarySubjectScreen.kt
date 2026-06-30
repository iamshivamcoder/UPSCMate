package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.CommonSubjectScreen
import com.example.upscmate.ui.components.syllabus.InfoCard
import com.example.upscmate.ui.components.syllabus.SubjectConstants
import com.example.upscmate.ui.components.syllabus.SubjectNameResolver
import com.example.upscmate.ui.components.syllabus.SyllabusOverviewInitEffect
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.components.syllabus.SyllabusSubjectInitEffect
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@Composable
fun PreliminaryScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Use centralized initialization effect
    SyllabusOverviewInitEffect(
        preparationType = PreparationType.PRELIMS,
        viewModel = viewModel,
        uiStateTopicsEmpty = uiState.topics.isEmpty(),
        isLoading = uiState.isLoading,
        screenName = "PreliminaryScreen"
    )

    // PERFORMANCE: Use associateBy to create a map for O(1) lookups
    // instead of O(N) find inside the LazyColumn loop
    val topicsMap = remember(uiState.topics) {
        uiState.topics.associateBy { it.topic.subjectId }
    }

    CommonSubjectScreen(
        navController = navController,
        title = "Preliminary Exam",
        preparationType = PreparationType.PRELIMS,
        viewModel = viewModel
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Use centralized section data
            items(
                items = SubjectConstants.PRELIMS_SECTIONS.entries.toList(),
                // PERFORMANCE: Provide a unique key to LazyColumn items to prevent unnecessary re-renders
                key = { it.key }
            ) { (sectionTitle, subjects) ->
                SyllabusSection(title = sectionTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        subjects.forEach { subjectInfo ->
                            val subject = topicsMap[subjectInfo.id]

                            InfoCard(
                                title = subjectInfo.name,
                                subtitle = subjectInfo.description,
                                progress = subject?.prelimsProgress ?: 0f,
                                onClick = { navController.navigate("subject_detail/${subjectInfo.id}") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PreliminarySubjectScreen(
    subjectId: Long,
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Use centralized initialization effect - eliminates duplicate code
    SyllabusSubjectInitEffect(
        subjectId = subjectId,
        preparationType = PreparationType.PRELIMS,
        viewModel = viewModel,
        screenName = "PreliminarySubjectScreen"
    )

    CommonSubjectScreen(
        navController = navController,
        // Use centralized name resolver - eliminates duplicate fallback logic
        title = SubjectNameResolver.getSubjectName(subjectId, uiState.topics, PreparationType.PRELIMS),
        preparationType = PreparationType.PRELIMS,
        subjectId = subjectId,
        viewModel = viewModel
    )
}