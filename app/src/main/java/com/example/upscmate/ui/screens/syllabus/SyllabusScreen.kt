package com.example.upscmate.ui.screens.syllabus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.models.NodeType
import com.example.upscmate.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(
    viewModel: SyllabusViewModel = hiltViewModel(),
    onNavigateToStudy: (String) -> Unit,
    navController: NavController
) {
    val currentLevel by viewModel.currentLevel.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val chapters by viewModel.chapters.collectAsState()
    val topics by viewModel.topics.collectAsState()
    val subtopics by viewModel.subtopics.collectAsState()
    val expandedNodes by viewModel.expandedNodes.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Header with back navigation if not at root level
        TopAppBar(
            title = { Text("UPSC Syllabus") },
            navigationIcon = {
                if (currentLevel != SyllabusLevel.PAPER) {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            },
            actions = {
                IconButton(onClick = { /* AI Help */ }) {
                    Icon(Icons.Default.AutoAwesome, "AI Help")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (currentLevel) {
                SyllabusLevel.PAPER -> {
                    item {
                        SyllabusCard(
                            title = "Preliminary",
                            subtitle = "GS + CSAT",
                            progress = 0.75f,
                            onClick = { navController.navigate("syllabus/preliminary") }
                        )
                        
                        SyllabusCard(
                            title = "Mains",
                            subtitle = "GS 1,2,3,4 + Essays",
                            progress = 0.45f,
                            onClick = { navController.navigate("syllabus/mains") }
                        )
                        
                        SyllabusCard(
                            title = "Optional",
                            subtitle = "Psychology",
                            progress = 0.30f,
                            onClick = { navController.navigate("syllabus/optional") }
                        )
                    }
                }
                SyllabusLevel.SUBJECT -> {
                    items(subjects) { subject ->
                        SyllabusNodeItem(
                            node = viewModel.run { subject.toNode() },
                            expanded = expandedNodes.contains(subject.subjectId),
                            onNodeClick = { viewModel.navigateToSubject(subject.subjectId) },
                            onExpandClick = { viewModel.toggleNodeExpansion(subject.subjectId) }
                        )
                    }
                }
                SyllabusLevel.SUBJECT -> {
                    items(chapters) { chapter ->
                        SyllabusNodeItem(
                            node = viewModel.run { chapter.toNode() },
                            expanded = expandedNodes.contains(chapter.chapterId),
                            onNodeClick = { viewModel.navigateToChapter(chapter.chapterId) },
                            onExpandClick = { viewModel.toggleNodeExpansion(chapter.chapterId) }
                        )
                    }
                }
                SyllabusLevel.CHAPTER -> {
                    items(topics) { topic ->
                        SyllabusNodeItem(
                            node = viewModel.run { topic.toNode() },
                            expanded = expandedNodes.contains(topic.topicId),
                            onNodeClick = { 
                                // Since topics don't have an explicit hasSubtopics flag, 
                                // we'll navigate to study by default
                                viewModel.navigateToTopic(topic.topicId)
                            },
                            onExpandClick = { viewModel.toggleNodeExpansion(topic.topicId) }
                        )
                    }
                }
                SyllabusLevel.TOPIC -> {
                    items(subtopics) { subtopic ->
                        SyllabusNodeItem(
                            node = viewModel.run { subtopic.toNode() },
                            expanded = false, // Subtopics don't expand
                            onNodeClick = { onNavigateToStudy(subtopic.subtopicId) },
                            onExpandClick = { } // No expansion for subtopics
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyllabusCard(
    title: String,
    subtitle: String,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SyllabusItemCard(
    title: String,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SyllabusNodeItem(
    node: SyllabusViewModel.SyllabusNode,
    expanded: Boolean,
    onNodeClick: () -> Unit,
    onExpandClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Node type icon
            Icon(
                imageVector = when (node.type) {
                    NodeType.SUBJECT -> Icons.Default.Book
                    NodeType.CHAPTER -> Icons.Default.MenuBook
                    NodeType.TOPIC -> Icons.Default.Assignment
                    NodeType.SUBTOPIC -> Icons.Default.Description
                    NodeType.GS_PAPER -> TODO()
                },
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Title and progress
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onNodeClick)
            ) {
                Text(
                    text = node.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (node.progress > 0f || node.isCompleted) {
                    LinearProgressIndicator(
                        progress = { node.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                    )
                }
            }

            // Expansion arrow if node has children
            if (node.hasChildren) {
                IconButton(onClick = onExpandClick) {
                    Icon(
                        imageVector = if (expanded) 
                            Icons.Default.KeyboardArrowDown 
                        else 
                            Icons.Default.KeyboardArrowRight,
                        contentDescription = if (expanded) "Collapse" else "Expand"
                    )
                }
            }

            // AI suggestion indicator
            if (node.hasAiSuggestion) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "AI Suggestion Available",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}