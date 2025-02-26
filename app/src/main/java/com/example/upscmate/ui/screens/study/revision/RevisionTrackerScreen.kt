package com.example.upscmate.ui.screens.study.revision

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import java.util.*
import kotlin.math.abs

data class RevisionItem(
    val subject: String,
    val topic: String,
    val lastRevised: Date,
    val nextRevision: Date,
    val confidence: Float,
    val revisionCount: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionTrackerScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    // Mock data - In real app, this would come from ViewModel
    val calendar = Calendar.getInstance()
    val revisionItems = remember {
        listOf(
            RevisionItem(
                subject = "History",
                topic = "Indus Valley Civilization",
                lastRevised = calendar.apply { add(Calendar.DAY_OF_MONTH, -5) }.time,
                nextRevision = calendar.apply { add(Calendar.DAY_OF_MONTH, 7) }.time,
                confidence = 0.8f,
                revisionCount = 3
            ),
            RevisionItem(
                subject = "Geography",
                topic = "Indian Climate",
                lastRevised = calendar.apply { add(Calendar.DAY_OF_MONTH, -2) }.time,
                nextRevision = calendar.apply { add(Calendar.DAY_OF_MONTH, 7) }.time,
                confidence = 0.6f,
                revisionCount = 2
            ),
            RevisionItem(
                subject = "Economy",
                topic = "Monetary Policy",
                lastRevised = calendar.apply { add(Calendar.DAY_OF_MONTH, -1) }.time,
                nextRevision = calendar.apply { add(Calendar.DAY_OF_MONTH, 8) }.time,
                confidence = 0.4f,
                revisionCount = 1
            ),
            RevisionItem(
                subject = "Polity",
                topic = "Fundamental Rights",
                lastRevised = calendar.apply { add(Calendar.DAY_OF_MONTH, -7) }.time,
                nextRevision = Date(),
                confidence = 0.7f,
                revisionCount = 4
            )
        )
    }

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
                            Icons.Default.ArrowBack,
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
            // Summary Card
            RevisionSummaryCard(revisionItems)
            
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
                    AssistChip(
                        onClick = { /* Show filter options */ },
                        label = { Text("Filter") },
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
                    AssistChip(
                        onClick = { /* Show sort options */ },
                        label = { Text("Sort") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Sort,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            leadingIconContentColor = ThemeConfig.AppColors.memory,
                            labelColor = ThemeConfig.AppColors.memory
                        )
                    )
                }
            }
            
            // Smart Suggestion Card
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
                            text = "Take a practice test on History topics to improve retention",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary
                        )
                    }
                    IconButton(
                        onClick = { /* Start suggested activity */ }
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Start",
                            tint = ThemeConfig.AppColors.special
                        )
                    }
                }
            }
            
            // Revision Items List
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(revisionItems.sortedBy { it.nextRevision }) { item ->
                    RevisionItemCard(
                        item = item,
                        onStartRevision = { /* Start revision session */ }
                    )
                }
            }
        }
    }
}

@Composable
private fun RevisionSummaryCard(items: List<RevisionItem>) {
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
                    value = items.size.toString(),
                    label = "Topics",
                    icon = Icons.Default.Book
                )
                RevisionStat(
                    value = items.sumOf { it.revisionCount }.toString(),
                    label = "Revisions",
                    icon = Icons.Default.Refresh
                )
                RevisionStat(
                    value = "${(items.map { it.confidence }.average() * 100).toInt()}%",
                    label = "Confidence",
                    icon = Icons.Default.TrendingUp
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
    item: RevisionItem,
    onStartRevision: () -> Unit
) {
    val today = Date()
    val daysUntilRevision = ((item.nextRevision.time - today.time) / (1000 * 60 * 60 * 24)).toInt()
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
                        text = item.topic,
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = item.subject,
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
                        progress = { item.confidence },
                        modifier = Modifier
                            .width(120.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = when {
                            item.confidence >= 0.7f -> ThemeConfig.AppColors.success
                            item.confidence >= 0.4f -> ThemeConfig.AppColors.special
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
                        text = "Revised ${item.revisionCount} times",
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