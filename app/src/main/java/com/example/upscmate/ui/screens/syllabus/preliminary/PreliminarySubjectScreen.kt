package com.example.upscmate.ui.screens.syllabus.preliminary

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.ErrorState
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.components.syllabus.SyllabusHelper
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreliminarySubjectScreen(
    subjectId: Long,
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Set the current subject and preparation type when the screen is displayed
    LaunchedEffect(subjectId) {
        // Set preparation type to PRELIMS and subject to the provided ID
        viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.SelectPreparationType(
            com.example.upscmate.data.database.entity.syllabus.PreparationType.PRELIMS
        ))
        viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.SelectSubject(subjectId))
        
        // Refresh topics if needed
        if (uiState.topics.isEmpty()) {
            viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.RefreshTopics)
        }
    }

    // Get subject name for the title
    val subjectName = uiState.subject?.name ?: when (subjectId) {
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

    Scaffold(
        topBar = {
            SyllabusTopBar(
                title = subjectName,
                navController = navController,
                onNavigateBack = { navController.navigateUp() }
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
                        Text(
                            text = "No topics available for this subject",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else {
                    // Use the standardized method from SyllabusHelper
                    val sections = SyllabusHelper.buildHierarchicalSections(uiState.topics, subjectId)
                    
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
                        
                        // Display each section
                        items(sections) { section ->
                            ChapterSection(
                                chapterName = section.title,
                                topics = section.topics.map { topicData ->
                                    topicData.title to topicData.subtopics
                                },
                                initiallyExpanded = true,
                                viewModel = viewModel,
                                onSubtopicClick = { topic, subtopic ->
                                    Log.d("PreliminarySubjectScreen", "Selected: $topic - $subtopic")
                                }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}