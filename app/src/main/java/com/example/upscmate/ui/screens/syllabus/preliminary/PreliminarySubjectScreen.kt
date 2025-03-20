package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import timber.log.Timber

/**
 * Data class to hold subject information for rendering
 */
private data class SubjectInfo(
    val id: Long,
    val title: String,
    val subtitle: String
)

/**
 * Helper function to find a subject by ID or name with memoization
 */
@Composable
private fun rememberSubjectByIdOrName(topics: List<TopicWithProgress>, subjectId: Long, subjectName: String): TopicWithProgress? {
    return remember(topics, subjectId, subjectName) {
        topics.find {
            it.topic.subjectId == subjectId || it.topic.name.contains(subjectName, ignoreCase = true)
        }
    }
}

/**
 * Main screen that shows all preliminary exam subjects
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreliminaryScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    // Collect state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Use remember to track initialization state
    val hasInitialized = remember { mutableStateOf(false) }

    // Initialize syllabus data if needed
    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))
            if (uiState.topics.isEmpty() && !uiState.isLoading) {
                viewModel.onEvent(SyllabusEvent.RefreshTopics)
            }
            hasInitialized.value = true
        }
    }

    // Define subject sections with their data - memoize to avoid recreating on every recomposition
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

    CommonSubjectOverviewScreen(
        navController = navController,
        title = "Preliminary Exam",
        preparationType = PreparationType.PRELIMS,
        viewModel = viewModel
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Render each section with its subjects
            items(
                sectionData.entries.toList(),
                key = { it.key }
            ) { (sectionTitle, subjects) ->
                SyllabusSection(
                    title = sectionTitle,
                    content = {
                        subjects.forEach { subjectInfo ->
                            val subject = rememberSubjectByIdOrName(
                                topics = uiState.topics,
                                subjectId = subjectInfo.id,
                                subjectName = subjectInfo.title
                            )

                            SyllabusCard(
                                title = subjectInfo.title,
                                subtitle = subjectInfo.subtitle,
                                progress = subject?.prelimsProgress ?: 0f,
                                onClick = {
                                    navController.navigate("subject_detail/${subjectInfo.id}")
                                }
                            )
                        }
                    }
                )
            }
        }
    }
}

/**
 * Subject detail screen that shows chapters and topics for a particular subject
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreliminarySubjectScreen(
    subjectId: Long,
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(subjectId) {
        // Set preparation type to PRELIMS and subject to the provided ID
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))

        // Clear any previous errors first
        viewModel.onEvent(SyllabusEvent.ClearError)

        // Clear any previous subject selection to avoid data conflicts
        viewModel.onEvent(SyllabusEvent.SelectSubject(null))

        // Then select the current subject
        viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))

        // Always do a refresh to ensure we have the latest data
        viewModel.onEvent(SyllabusEvent.RefreshTopics)

        // Log the subject being loaded for debugging
        Timber.d("PreliminarySubjectScreen loaded for subject ID: $subjectId")
    }

    CommonSubjectDetailScreen(
        subjectId = subjectId,
        navController = navController,
        preparationType = PreparationType.PRELIMS,
        viewModel = viewModel,
        getSubjectName = { id ->
            // Try to find subject information from uiState.topics
            val topic = uiState.topics.firstOrNull { it.topic.subjectId == id }
            if (topic != null) {
                topic.topic.name
            } else {
                // Fallback to standard names based on ID
                when (id) {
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
        }
    )
}