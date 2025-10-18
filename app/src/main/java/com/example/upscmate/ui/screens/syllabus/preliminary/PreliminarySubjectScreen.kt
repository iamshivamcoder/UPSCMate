package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.CommonSubjectScreen
import com.example.upscmate.ui.components.syllabus.InfoCard
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import timber.log.Timber

private data class SubjectInfo(val id: Long, val title: String, val subtitle: String)

@Composable
fun PreliminaryScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))
        if (uiState.topics.isEmpty() && !uiState.isLoading) {
            viewModel.onEvent(SyllabusEvent.RefreshTopics)
        }
    }

    val sectionData = remember {
        mapOf(
            "Core Subjects" to listOf(
                SubjectInfo(1L, "History", "Ancient, Medieval & Modern"),
                SubjectInfo(2L, "Geography", "Physical, Human & Economic")
            ),
            "Social Sciences" to listOf(
                SubjectInfo(3L, "Polity", "Indian Constitution & Governance"),
                SubjectInfo(4L, "Economy", "Indian Economy & Development")
            ),
            "Science & Environment" to listOf(
                SubjectInfo(5L, "Environment", "Ecology & Biodiversity"),
                SubjectInfo(6L, "Science & Technology", "Basic Sciences & Applications")
            ),
            "Current Affairs & CSAT" to listOf(
                SubjectInfo(7L, "Current Affairs", "National & International Events"),
                SubjectInfo(8L, "CSAT", "Aptitude & Comprehension")
            )
        )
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
            items(sectionData.entries.toList()) { (sectionTitle, subjects) ->
                SyllabusSection(title = sectionTitle) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        subjects.forEach { subjectInfo ->
                            val subject = uiState.topics.find { it.topic.subjectId == subjectInfo.id }

                            InfoCard(
                                title = subjectInfo.title,
                                subtitle = subjectInfo.subtitle,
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
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(subjectId) {
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))
        viewModel.onEvent(SyllabusEvent.ClearError)
        viewModel.onEvent(SyllabusEvent.SelectSubject(null))
        viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))
        viewModel.onEvent(SyllabusEvent.RefreshTopics)
        Timber.d("PreliminarySubjectScreen loaded for subject ID: $subjectId")
    }

    val getSubjectName: (Long) -> String = { id ->
        val topic = uiState.topics.firstOrNull { it.topic.subjectId == id }
        topic?.topic?.name ?: when (id) {
            1L -> "History"
            2L -> "Geography"
            3L -> "Polity"
            4L -> "Economy"
            5L -> "Environment"
            6L -> "Science & Technology"
            7L -> "Current Affairs"
            8L -> "CSAT"
            else -> "Subject Details"
        }
    }

    CommonSubjectScreen(
        navController = navController,
        title = getSubjectName(subjectId),
        preparationType = PreparationType.PRELIMS,
        subjectId = subjectId,
        viewModel = viewModel
    )
}