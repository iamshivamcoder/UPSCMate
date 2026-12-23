package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.common.errors.FullScreenError
import com.example.upscmate.ui.model.SectionData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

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
        viewModel.onEvent(
            SyllabusEvent.Initialize(
                preparationType = preparationType,
                subjectId = subjectId
            )
        )
    }

    Scaffold(
        topBar = { StandardTopBar(title) { navController.navigateUp() } },
    ) { padding ->
        when {
            uiState.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
            uiState.error != null -> FullScreenError(
                message = uiState.error ?: "Unknown error",
                onRetry = {
                    viewModel.onEvent(SyllabusEvent.ClearError)
                    viewModel.onEvent(SyllabusEvent.RefreshTopics)
                },
                modifier = Modifier.padding(padding)
            )
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    if (content != null) {
                        content()
                    } else {
                        subjectId?.let { id ->
                            val sections = remember(uiState.topics, id) {
                                SyllabusHelper.buildHierarchicalSections(uiState.topics, id)
                            }
                            if (sections.isNotEmpty()) {
                                SubjectDetailContent(
                                    sections = sections,
                                    message = uiState.message,
                                    onTopicClick = { topicId ->
                                        if (topicId > 0L) {
                                            navController.navigate("topic_detail/$topicId")
                                        }
                                    },
                                    onToggleComplete = { topicId ->
                                        viewModel.onEvent(SyllabusEvent.MarkTopicCompleted(topicId))
                                    }
                                )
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
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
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
    onTopicClick: (Long) -> Unit,
    onToggleComplete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        message?.let {
            item(key = "header_message") {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        itemsIndexed(
            items = sections,
            key = { index, section -> "${index}_${section.title}" }
        ) { index, section ->
            ChapterSection(
                chapterName = section.title,
                topics = section.topics,
                initiallyExpanded = index == 0,
                onTopicClick = { topic -> onTopicClick(topic.topicId) },
                onSubtopicClick = { subtopicId -> onTopicClick(subtopicId) },
                onToggleComplete = onToggleComplete
            )
        }
    }
}