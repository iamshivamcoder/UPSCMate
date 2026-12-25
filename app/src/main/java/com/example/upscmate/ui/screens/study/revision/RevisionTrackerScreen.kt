package com.example.upscmate.ui.screens.study.revision

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.domain.model.study.RevisionSchedule
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.RevisionViewModel
import java.util.Date
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionTrackerScreen(
    navController: NavController,
    viewModel: RevisionViewModel = hiltViewModel(),
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSort by remember { mutableStateOf("Due Date") }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var revisionToRate by remember { mutableStateOf<RevisionSchedule?>(null) }
    var newConfidence by remember { mutableFloatStateOf(0.7f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Revision Tracker",
                        color = ThemeConfig.AppColors.memory,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.memory
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = ThemeConfig.AppColors.memory,
                        modifier = Modifier.size(48.dp)
                    )
                }
            } else if (uiState.error != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = null, 
                            tint = ThemeConfig.AppColors.important,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = uiState.error ?: "An error occurred",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ThemeConfig.AppColors.important,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { viewModel.loadDueRevisions() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemeConfig.AppColors.memory
                            )
                        ) {
                            Text("Retry")
                        }
                    }
                }
            } else if (uiState.dueRevisions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null, 
                            tint = ThemeConfig.AppColors.success,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "All caught up!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ThemeConfig.AppColors.success,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "You have no revisions due at this time",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Consider scheduling new topics for revision or reviewing past material to stay sharp.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Button(
                            onClick = { navController.navigate(Screen.Syllabus.route) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemeConfig.AppColors.memory
                            ),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Text("Add New Topics")
                        }
                    }
                }
            } else {
                // Summary Card
                RevisionSummaryCard(uiState.dueRevisions)
                
                // Section Title with Quick Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Upcoming Revisions",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.memory,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box {
                            AssistChip(
                                onClick = { showFilterMenu = true },
                                label = { Text(if (selectedFilter == "All") "Filter" else selectedFilter) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.FilterList,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    leadingIconContentColor = ThemeConfig.AppColors.memory,
                                    labelColor = ThemeConfig.AppColors.memory
                                )
                            )
                            DropdownMenu(
                                expanded = showFilterMenu,
                                onDismissRequest = { showFilterMenu = false }
                            ) {
                                listOf("All", "Overdue", "Due Today").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            selectedFilter = option
                                            showFilterMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        Box {
                            AssistChip(
                                onClick = { showSortMenu = true },
                                label = { Text(if (selectedSort == "Due Date") "Sort" else selectedSort) },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Sort,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    leadingIconContentColor = ThemeConfig.AppColors.memory,
                                    labelColor = ThemeConfig.AppColors.memory
                                )
                            )
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                listOf("Due Date", "Confidence", "Topic").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            selectedSort = option
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                
                // Smart Suggestion Card
                val suggestedRevision = uiState.dueRevisions.minByOrNull { it.nextRevisionDate }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.special.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.TipsAndUpdates,
                            contentDescription = null,
                            tint = ThemeConfig.AppColors.special,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Smart Suggestion",
                                style = MaterialTheme.typography.titleMedium,
                                color = ThemeConfig.AppColors.special,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (suggestedRevision != null) {
                                    "Review ${suggestedRevision.topicName} (${suggestedRevision.subjectName}) to strengthen retention"
                                } else {
                                    "You're all caught up on due revisions!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.textSecondary
                            )
                        }
                        if (suggestedRevision != null) {
                            IconButton(
                                onClick = {
                                    navController.navigate("topic_detail/${suggestedRevision.topicId}")
                                }
                            ) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = "Open topic",
                                    tint = ThemeConfig.AppColors.special
                                )
                            }
                        }
                    }
                }
                
                // Revision Items List
                val displayedRevisions = remember(uiState.dueRevisions, selectedFilter, selectedSort) {
                    val now = System.currentTimeMillis()
                    val dayMs = 24L * 60 * 60 * 1000
                    val filtered = when (selectedFilter) {
                        "Overdue" -> uiState.dueRevisions.filter { it.nextRevisionDate.time < now - dayMs }
                        "Due Today" -> uiState.dueRevisions.filter { it.nextRevisionDate.time >= now - dayMs }
                        else -> uiState.dueRevisions
                    }
                    when (selectedSort) {
                        "Confidence" -> filtered.sortedBy { it.confidence }
                        "Topic" -> filtered.sortedBy { it.topicName.lowercase() }
                        else -> filtered.sortedBy { it.nextRevisionDate }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = displayedRevisions, key = { it.topicId }) { revision ->
                        RevisionItemCard(
                            revision = revision,
                            onStartRevision = {
                                newConfidence = revision.confidence.coerceIn(0f, 1f)
                                revisionToRate = revision
                            }
                        )
                    }
                }
            }
        }
    }

    revisionToRate?.let { target ->
        AlertDialog(
            onDismissRequest = { revisionToRate = null },
            title = { Text("Rate Your Recall") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = target.topicName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Confidence: ${(newConfidence * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = newConfidence,
                        onValueChange = { newConfidence = it },
                        valueRange = 0f..1f
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.markTopicAsRevised(target.topicId, newConfidence)
                        revisionToRate = null
                    }
                ) {
                    Text("Save Revision")
                }
            },
            dismissButton = {
                TextButton(onClick = { revisionToRate = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RevisionSummaryCard(revisions: List<RevisionSchedule>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.memory.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Revision Progress",
                style = MaterialTheme.typography.titleMedium,
                color = ThemeConfig.AppColors.memory,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RevisionStat(
                    value = revisions.size.toString(),
                    label = "Topics",
                    icon = Icons.Default.Book
                )
                RevisionStat(
                    value = revisions.sumOf { it.repetitionCount }.toString(),
                    label = "Revisions",
                    icon = Icons.Default.Refresh
                )
                RevisionStat(
                    value = "${(revisions.map { it.confidence }.average() * 100).toInt()}%",
                    label = "Confidence",
                    icon = Icons.AutoMirrored.Filled.TrendingUp
                )
            }
        }
    }
}

@Composable
private fun RevisionStat(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ThemeConfig.AppColors.memory,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = ThemeConfig.AppColors.memory,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = ThemeConfig.AppColors.memory.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun RevisionItemCard(
    revision: RevisionSchedule,
    onStartRevision: () -> Unit
) {
    val today = Date()
    val daysUntilRevision = ((revision.nextRevisionDate.time - today.time) / (1000 * 60 * 60 * 24)).toInt()
    val isUrgent = daysUntilRevision <= 0
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = revision.topicName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = revision.subjectName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.textSecondary
                    )
                }
                
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isUrgent) ThemeConfig.AppColors.important.copy(alpha = 0.1f) else ThemeConfig.AppColors.success.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isUrgent) "Due" else "${abs(daysUntilRevision)}d",
                        color = if (isUrgent) ThemeConfig.AppColors.important else ThemeConfig.AppColors.success,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Confidence",
                        style = MaterialTheme.typography.bodySmall,
                        color = ThemeConfig.AppColors.textSecondary
                    )
                    LinearProgressIndicator(
                        progress = { revision.confidence },
                        modifier = Modifier
                            .width(120.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = when {
                            revision.confidence >= 0.7f -> ThemeConfig.AppColors.success
                            revision.confidence >= 0.4f -> ThemeConfig.AppColors.special
                            else -> ThemeConfig.AppColors.important
                        },
                        trackColor = ThemeConfig.AppColors.border
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Revised ${revision.repetitionCount} times",
                        style = MaterialTheme.typography.bodySmall,
                        color = ThemeConfig.AppColors.textSecondary
                    )
                    FilledIconButton(
                        onClick = onStartRevision,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = ThemeConfig.AppColors.memory.copy(alpha = 0.1f),
                            contentColor = ThemeConfig.AppColors.memory
                        ),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Start Revision",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
