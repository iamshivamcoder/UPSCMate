package com.example.upscmate.ui.components.syllabus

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.common.errors.FullScreenError
import com.example.upscmate.ui.model.SectionData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Common component for UPSC subject detail screens (Prelims/Mains/Optional)
 */
@Composable
fun CommonSubjectScreen(
    navController: NavController,
    title: String,
    preparationType: PreparationType,
    subjectId: Long? = null,
    viewModel: SyllabusViewModel = hiltViewModel(),
    content: @Composable (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(subjectId, preparationType) {
        // Use combined Initialize event to avoid race conditions from multiple refresh calls
        viewModel.onEvent(SyllabusEvent.Initialize(
            preparationType = preparationType,
            subjectId = subjectId
        ))
    }

    Scaffold(
        topBar = { StandardTopBar(title) { navController.navigateUp() } },
    ) { padding ->
        when {
            uiState.isLoading -> LoadingIndicator(Modifier.padding(padding))
            uiState.error != null -> FullScreenError(
                message = uiState.error ?: "Unknown error",
                onRetry = { viewModel.onEvent(SyllabusEvent.RefreshTopics) },
                modifier = Modifier.padding(padding)
            )
            else -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    if (content != null) {
                        content()
                    } else {
                        subjectId?.let {
                            val sections = remember(uiState.topics, it) {
                                SyllabusHelper.buildHierarchicalSections(uiState.topics, it)
                            }
                            if (sections.isNotEmpty()) {
                                SubjectDetailContent(sections, uiState.message)
                            } else {
                                EmptyStateView("No topics available for $title") {
                                    viewModel.onEvent(SyllabusEvent.RefreshTopics)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateView(
    message: String,
    onRefresh: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRefresh) {
                Text("Refresh Topics")
            }
        }
    }
}

@Composable
private fun SubjectDetailContent(
    sections: List<SectionData>,
    message: String?,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)
    ) {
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

        items(sections, key = { it.title }) { section ->
            ChapterSection(
                chapterName = section.title,
                topics = section.topics,
                onTopicClick = { _ ->
                    // Handle topic click
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}