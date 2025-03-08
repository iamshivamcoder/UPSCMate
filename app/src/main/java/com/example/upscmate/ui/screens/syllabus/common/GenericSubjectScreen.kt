package com.example.upscmate.ui.screens.syllabus.common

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * A generic subject screen component that can be used across all syllabus subjects.
 * 
 * @param navController The navigation controller
 * @param title The title of the subject
 * @param subjectId The database ID of the subject
 * @param sections List of chapter sections with their topics and subtopics
 * @param viewModel The SyllabusViewModel to handle progress tracking
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenericSubjectScreen(
    navController: NavController,
    title: String,
    subjectId: Long,
    sections: List<SectionData>,
    viewModel: SyllabusViewModel,
    modifier: Modifier = Modifier
) {
    // Set the current subject in the ViewModel
    LaunchedEffect(subjectId) {
        viewModel.setCurrentSubject(subjectId)
        
        // Identify subject type based on ID range and set it
        val preparationType = when(subjectId) {
            in 1L..10L -> PreparationType.PRELIMS
            in 11L..20L -> PreparationType.MAINS
            in 21L..30L -> PreparationType.MAINS  // Use MAINS for optional papers for consistency
            else -> PreparationType.PRELIMS       // Default to PRELIMS instead of BOTH
        }
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(preparationType))
    }
    
    val coroutineScope = rememberCoroutineScope()
    val uiState = viewModel.uiState.collectAsState()
    
    Scaffold(
        modifier = modifier,
        topBar = {
            SyllabusTopBar(
                title = title,
                navController = navController
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            when {
                uiState.value.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.value.error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error: ${uiState.value.error}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { 
                                // Ensure subject ID is set before refreshing
                                viewModel.setCurrentSubject(subjectId)
                                viewModel.onEvent(SyllabusEvent.RefreshTopics)
                            }
                        ) {
                            Text("Retry")
                        }
                    }
                }
                sections.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No topics available",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { 
                                // Ensure subject ID is set before refreshing
                                viewModel.setCurrentSubject(subjectId)
                                viewModel.onEvent(SyllabusEvent.RefreshTopics)
                            }
                        ) {
                            Text("Refresh")
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(sections) { section ->
                            ChapterSection(
                                chapterName = section.title,
                                topics = section.topics.map { topic ->
                                    topic.title to topic.subtopics
                                },
                                initiallyExpanded = true,
                                viewModel = viewModel,
                                onSubtopicClick = { topic, subtopic ->
                                    coroutineScope.launch {
                                        val topicData = viewModel.getTopicByName(topic)
                                        val topicId = topicData?.id ?: topic.hashCode().toLong()
                                        android.util.Log.d("GenericSubjectScreen", "Topic selected: $topic, subtopic: $subtopic, topicId: $topicId")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Data class for chapter sections
 */
data class SectionData(
    val title: String,
    val topics: List<TopicData>
)

/**
 * Data class for topics
 */
data class TopicData(
    val title: String,
    val subtopics: List<String>,
    val topicId: Long = 0L
)