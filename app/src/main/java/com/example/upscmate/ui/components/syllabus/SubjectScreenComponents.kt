package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.common.feedback.FullScreenError
import com.example.upscmate.ui.model.SectionData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward

/**
 * Common component for UPSC subject detail screens (Prelims/Mains/Optional)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonSubjectDetailScreen(
    subjectId: Long,
    navController: NavController,
    preparationType: PreparationType,
    viewModel: SyllabusViewModel = hiltViewModel(),
    getSubjectName: (Long) -> String
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Set the current subject and preparation type when the screen is displayed
    LaunchedEffect(subjectId) {
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(preparationType))
        viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))
        
        // Refresh topics if needed
        val hasTopicsForSubject = uiState.topics.any {
            it.topic.subjectId == subjectId
        }
       
        if (!hasTopicsForSubject && !uiState.isLoading) {
            viewModel.onEvent(SyllabusEvent.RefreshTopics)
        }
    }

    // Get subject name for the title - using derivedStateOf for better performance
    val subjectName by remember(uiState.subject, subjectId) {
        derivedStateOf {
            uiState.subject?.name ?: getSubjectName(subjectId)
        }
    }

    // Compute sections just once when topics change, not on every recomposition
    val sections = remember(uiState.topics, subjectId) {
        if (uiState.topics.isNotEmpty()) {
            SyllabusHelper.buildHierarchicalSections(uiState.topics, subjectId)
        } else {
            emptyList()
        }
    }

    Scaffold(
        topBar = {
            SyllabusTopBar(
                title = subjectName,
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
                FullScreenError(
                    message = uiState.error!!,
                    onRetry = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                    modifier = Modifier.padding(padding)
                )
            }
            else -> {
                if (uiState.topics.isEmpty()) {
                    EmptyTopicsView(
                        subjectName = subjectName,
                        onRefresh = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                        modifier = Modifier.padding(padding)
                    )
                } else if (sections.isEmpty()) {
                    UnorganizedTopicsView(
                        subjectName = subjectName,
                        topicCount = uiState.topics.size,
                        onRefresh = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                        modifier = Modifier.padding(padding)
                    )
                } else {
                    SubjectDetailContent(
                        sections = sections,
                        message = uiState.message,
                        viewModel = viewModel,
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}

/**
 * Common overview screen for a category of subjects (Prelims/Mains/Optional)
 */
@Composable
fun CommonSubjectOverviewScreen(
    navController: NavController,
    title: String,
    preparationType: PreparationType,
    viewModel: SyllabusViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Use remember to track initialization state
    val hasInitialized = remember { mutableStateOf(false) }

    // Initialize syllabus data if needed
    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            viewModel.onEvent(SyllabusEvent.SelectPreparationType(preparationType))
            if (uiState.topics.isEmpty() && !uiState.isLoading) {
                viewModel.onEvent(SyllabusEvent.RefreshTopics)
            }
            hasInitialized.value = true
        }
    }

    Scaffold(
        topBar = {
            SyllabusTopBar(
                title = title,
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
                FullScreenError(
                    message = uiState.error!!,
                    onRetry = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                    modifier = Modifier.padding(padding)
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun EmptyTopicsView(
    subjectName: String,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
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
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Refresh Topics")
            }
        }
    }
}

@Composable
private fun UnorganizedTopicsView(
    subjectName: String,
    topicCount: Int,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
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
                text = "$topicCount topics are available but could not be organized into sections",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Refresh Topics")
            }
        }
    }
}

@Composable
private fun SubjectDetailContent(
    sections: List<SectionData>,
    message: String?,
    viewModel: SyllabusViewModel,
    modifier: Modifier = Modifier
) {
    // State for pagination
    val itemsPerPage = 3
    val (currentPage, setCurrentPage) = remember { mutableStateOf(0) }
    val totalPages = (sections.size + itemsPerPage - 1) / itemsPerPage
    
    // Calculate which sections to show on current page
    val currentSections = remember(sections, currentPage, itemsPerPage) {
        val startIndex = currentPage * itemsPerPage
        val endIndex = minOf(startIndex + itemsPerPage, sections.size)
        sections.subList(startIndex, endIndex)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Main content in LazyColumn
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            // Display success message if present
            message?.let {
                item {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Display each section using key for better performance
            items(
                currentSections,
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
        
        // Pagination controls
        if (totalPages > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (currentPage > 0) setCurrentPage(currentPage - 1) },
                    enabled = currentPage > 0
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Previous page",
                        tint = if (currentPage > 0) MaterialTheme.colorScheme.primary 
                               else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
                
                Text(
                    text = "Page ${currentPage + 1} of $totalPages",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                IconButton(
                    onClick = { if (currentPage < totalPages - 1) setCurrentPage(currentPage + 1) },
                    enabled = currentPage < totalPages - 1
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = "Next page",
                        tint = if (currentPage < totalPages - 1) MaterialTheme.colorScheme.primary 
                               else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}