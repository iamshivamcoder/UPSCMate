package com.example.upscmate.ui.screens.syllabus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.upscmate.ui.components.MindMapNodeList
import com.example.upscmate.ui.screens.syllabus.SyllabusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(
    viewModel: SyllabusViewModel = hiltViewModel(),
    onNavigateUp: () -> Unit
) {
    val currentLevel by viewModel.currentLevel.collectAsState()
    val parentStack by viewModel.parentStack.collectAsState()
    
    // Collect all possible node lists
    val subjects by viewModel.subjects.collectAsState()
    val chapters by viewModel.chapters.collectAsState()
    val topics by viewModel.topics.collectAsState()
    val subtopics by viewModel.subtopics.collectAsState()
    
    var showSyncConfirmation by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    
    // Determine current nodes based on level
    val currentNodes = when (currentLevel) {
        SyllabusLevel.PAPER -> subjects
        SyllabusLevel.SUBJECT -> chapters
        SyllabusLevel.CHAPTER -> topics
        SyllabusLevel.TOPIC -> subtopics
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Syllabus") },
                navigationIcon = {
                    if (parentStack.isNotEmpty()) {
                        IconButton(onClick = onNavigateUp) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Navigate Up")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showSyncConfirmation = true }) {
                        Icon(Icons.Default.Sync, "Sync Progress")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Row for different views
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Tree View") },
                    icon = { Icon(Icons.Default.AccountTree, "Tree View") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Progress") },
                    icon = { Icon(Icons.Default.Analytics, "Progress View") }
                )
            }

            when (selectedTab) {
                0 -> {
                    // Tree View
                    MindMapNodeList(
                        nodes = currentNodes,
                        onNodeClick = { nodeId -> 
                            when (currentLevel) {
                                SyllabusLevel.PAPER -> viewModel.navigateToSubject(nodeId)
                                SyllabusLevel.SUBJECT -> viewModel.navigateToChapter(nodeId)
                                SyllabusLevel.CHAPTER -> viewModel.navigateToTopic(nodeId)
                                SyllabusLevel.TOPIC -> {} // Cannot navigate further
                            }
                        },
                        onMarkComplete = { nodeId, completed -> 
                            when (currentLevel) {
                                SyllabusLevel.CHAPTER -> viewModel.markTopicComplete(nodeId, completed)
                                SyllabusLevel.TOPIC -> viewModel.markSubtopicComplete(nodeId, completed)
                                else -> {} // Cannot mark complete at other levels
                            }
                        }
                    )
                }
                1 -> {
                    // Progress View
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Overall Progress",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = 0.6f, // Replace with actual progress
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "60% Complete",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }

                        // Subject-wise progress
                        subjects.forEach { subject ->
                            SyllabusItem(
                                title = subject.toString(),  // Temporarily use toString()
                                progress = 65,  // Use fixed progress until we implement progress tracking
                                onClick = { /* Will implement later */ }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
        
        if (showSyncConfirmation) {
            AlertDialog(
                onDismissRequest = { showSyncConfirmation = false },
                title = { Text("Sync Progress") },
                text = { Text("Do you want to sync your progress with the cloud?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.syncProgress("current_user_id")
                            showSyncConfirmation = false
                        }
                    ) {
                        Text("Sync")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSyncConfirmation = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SyllabusItem(
    title: String,
    progress: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (progress == 100) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "$progress% Complete",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}