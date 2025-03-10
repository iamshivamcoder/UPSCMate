package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.ErrorState
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusHelper
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.components.syllabus.header.SyllabusTopBar
import com.example.upscmate.ui.model.SectionData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress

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
    modifier: Modifier = Modifier,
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

    Scaffold(
        topBar = {
            SyllabusTopBar(
                title = "Preliminary Exam",
                onBackClicked = { navController.navigateUp() }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                LoadingIndicator(
                    modifier = Modifier.padding(padding)
                )
            }
            uiState.error != null -> {
                ErrorState(
                    message = uiState.error!!,
                    onRetry = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                    modifier = Modifier.padding(padding)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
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
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Set the current subject and preparation type when the screen is displayed
    LaunchedEffect(subjectId) {
        // Set preparation type to PRELIMS and subject to the provided ID
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))
        viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))

        // Refresh topics if needed
        if (uiState.topics.isEmpty() && !uiState.isLoading) {
            viewModel.onEvent(SyllabusEvent.RefreshTopics)
        }
    }

    // Get subject name for the title - using derivedStateOf for better performance
    val subjectName by remember(uiState.subject, subjectId) {
        derivedStateOf {
            uiState.subject?.name ?: when (subjectId) {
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

    // Compute sections just once when topics change, not on every recomposition
    val sections = remember(uiState.topics, subjectId) {
        if (uiState.topics.isNotEmpty()) {
            // Add logging to debug section building
            android.util.Log.d("PreliminaryScreen", "Building sections for subject $subjectId with ${uiState.topics.size} topics")
            val result = SyllabusHelper.buildHierarchicalSections(uiState.topics, subjectId)
            android.util.Log.d("PreliminaryScreen", "Built ${result.size} sections for subject $subjectId")
            result
        } else {
            android.util.Log.d("PreliminaryScreen", "No topics available for subject $subjectId, returning empty sections")
            emptyList()
        }
    }

    Scaffold(
        topBar = {
            SyllabusTopBar(
                title = subjectName, // Use the derived subject name
                onBackClicked = { navController.navigateUp() }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                LoadingIndicator(
                    modifier = Modifier.padding(padding)
                )
            }
            uiState.error != null -> {
                ErrorState(
                    message = uiState.error!!,
                    onRetry = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                    modifier = Modifier.padding(padding)
                )
            }
            else -> {
                if (uiState.topics.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No topics available for $subjectName",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Button(
                                onClick = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text("Refresh Topics")
                            }
                        }
                    }
                } else if (sections.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Unable to organize topics for $subjectName",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = "${uiState.topics.size} topics are available but could not be organized into sections",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Button(
                                onClick = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text("Refresh Topics")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(horizontal = 16.dp)
                    ) {
                        // Display success message if present
                        uiState.message?.let { message ->
                            item {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        // Display each section using key for better performance
                        items(
                            sections,
                            key = { section -> section.title }
                        ) { section ->
                            ChapterSection(
                                chapterName = section.title,
                                topics = section.topics.map { topicData ->
                                    topicData.title to topicData.subtopics
                                },
                                initiallyExpanded = false,
                                viewModel = viewModel,
                                onSubtopicClick = null
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}