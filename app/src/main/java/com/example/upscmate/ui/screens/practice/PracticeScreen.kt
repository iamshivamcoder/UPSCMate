package com.example.upscmate.ui.screens.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.ActionCardSkeleton
import com.example.upscmate.ui.components.common.CollapsibleSection
import com.example.upscmate.ui.components.common.LearningMethodItemSkeleton
import com.example.upscmate.ui.components.common.PerformanceOverviewSkeleton
import com.example.upscmate.ui.components.common.PrimaryButton
import com.example.upscmate.ui.components.common.SecondaryButton
import com.example.upscmate.ui.components.common.SectionHeader
import com.example.upscmate.ui.components.common.SubjectPerformanceGridSkeleton
import com.example.upscmate.ui.components.common.TextIconButton
import com.example.upscmate.ui.components.common.feedback.LinearProgressWithLabel
import com.example.upscmate.ui.components.practice.EnhancedLearningMethodItem
import com.example.upscmate.ui.components.practice.PracticeSearchAndFilterBar
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.practice.ErrorSource
import com.example.upscmate.ui.viewmodel.practice.PracticeEvent
import com.example.upscmate.ui.viewmodel.practice.PracticeViewModel

data class PracticeStats(
    val dailyStreak: Int = 3,
    val questionsAnswered: Int = 125,
    val accuracy: Float = 0.75f,
    val subjectPerformance: Map<String, Float> = mapOf(
        "History" to 0.8f,
        "Geography" to 0.65f,
        "Economy" to 0.7f,
        "Polity" to 0.85f
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    navController: NavController,
    viewModel: PracticeViewModel = hiltViewModel()
) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showDifficultyDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Get state from ViewModel
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    // Using our psychological colors
    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Practice Zone",
                        color = ThemeConfig.AppColors.practice,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor,
                ),
                actions = {
                    // Settings
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            Icons.Default.Settings, 
                            "Settings",
                            tint = ThemeConfig.AppColors.practice
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = surfaceColor
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Show loading UI when loading
                if (uiState.isLoading) {
                    // Performance Overview Skeleton
                    item {
                        PerformanceOverviewSkeleton()
                    }

                    // Search Bar Placeholder
                    item {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        )
                    }

                    // Quick Actions Header
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            )

                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    // Action Card Skeletons
                    item { ActionCardSkeleton() }
                    item { ActionCardSkeleton() }
                    item { ActionCardSkeleton() }
                    item { ActionCardSkeleton() }

                    // Subject Performance Section Skeleton
                    item { SubjectPerformanceGridSkeleton() }

                    // Learning Methods Section Skeleton
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Section header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Spacer(
                                    modifier = Modifier
                                        .width(150.dp)
                                        .height(24.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )

                                Spacer(modifier = Modifier.weight(1f))
                            }

                            // Learning method items
                            repeat(3) {
                                LearningMethodItemSkeleton()
                            }
                        }
                    }
                } else {
                    // Performance Overview
                    item {
                        PerformanceOverviewCard(
                            stats = PracticeStats(
                                dailyStreak = uiState.dailyStreak,
                                questionsAnswered = uiState.questionsAnswered,
                                accuracy = uiState.accuracy,
                                subjectPerformance = uiState.subjectPerformances
                            )
                        )
                    }

                    // Search and Filter Bar
                    item {
                        PracticeSearchAndFilterBar(
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChange = { query ->
                                viewModel.onEvent(PracticeEvent.UpdateSearchQuery(query))
                            },
                            selectedFilters = uiState.selectedFilters,
                            onFilterChange = { filter ->
                                val updatedFilters = if (uiState.selectedFilters.contains(filter)) {
                                    uiState.selectedFilters - filter
                                } else {
                                    uiState.selectedFilters + filter
                                }
                                viewModel.onEvent(PracticeEvent.UpdateFilters(updatedFilters))
                            },
                            onClearFilters = {
                                viewModel.onEvent(PracticeEvent.ClearFilters)
                            },
                            isLoading = uiState.isLoading && uiState.errorSource == ErrorSource.SEARCH,
                            errorMessage = if (uiState.errorSource == ErrorSource.SEARCH) uiState.error else null,
                            onRetry = {
                                viewModel.onEvent(PracticeEvent.RetryOperation(ErrorSource.SEARCH))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Quick Actions Header
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(
                                title = "Quick Actions",
                                color = ThemeConfig.AppColors.practice,
                                modifier = Modifier.weight(1f)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextIconButton(
                                    text = "Filter",
                                    icon = Icons.Default.FilterList,
                                    onClick = { /* Show filter options */ },
                                    color = ThemeConfig.AppColors.practice,
                                    isOutlined = true,
                                    modifier = Modifier.height(36.dp)
                                )
                            }
                        }
                    }

                    // Daily Challenge with Stats
                    item {
                        EnhancedActionCard(
                            title = "Daily Challenge",
                            description = "Build your daily learning streak",
                            stats = "${uiState.dailyStreak} day streak",
                            icon = Icons.Default.EmojiEvents,
                            onClick = { navController.navigate(Screen.DailyChallenge.route) },
                            color = ThemeConfig.AppColors.memory,
                            progress = uiState.accuracy
                        )
                    }

                    // Focused Practice
                    item {
                        EnhancedActionCard(
                            title = "Focused Practice",
                            description = "Targeted learning on specific topics",
                            stats = "${uiState.questionsAnswered} questions completed",
                            icon = Icons.Default.Edit,
                            onClick = { navController.navigate(Screen.CustomPractice.route) },
                            color = ThemeConfig.AppColors.practice,
                            progress = uiState.accuracy
                        )
                    }

                    // Mock Test
                    item {
                        EnhancedActionCard(
                            title = "Mock Test",
                            description = "Full-length exam simulation",
                            stats = "75% completion rate",
                            icon = Icons.AutoMirrored.Filled.Assignment,
                            onClick = { showDifficultyDialog = true },
                            color = ThemeConfig.AppColors.analysis,
                            progress = 0.75f
                        )
                    }

                    // Add Question Card
                    item {
                        EnhancedActionCard(
                            title = "Add Question",
                            description = "Contribute questions to the database",
                            stats = "Create your own questions",
                            icon = Icons.Default.Create,
                            onClick = { navController.navigate(Screen.AddQuestion.route) },
                            color = ThemeConfig.AppColors.practice,
                            progress = 1.0f
                        )
                    }

                    // Subject Performance Header
                    item {
                        var isPerformanceExpanded by remember { mutableStateOf(true) }

                        CollapsibleSection(
                            title = "Subject Performance",
                            icon = Icons.Default.Analytics,
                            color = ThemeConfig.AppColors.practice,
                            isExpanded = isPerformanceExpanded,
                            onToggle = { isPerformanceExpanded = !isPerformanceExpanded }
                        ) {
                            SubjectPerformanceGrid(
                                performances = uiState.subjectPerformances
                            )
                        }
                    }

                    // Enhanced Learning Methods Section
                    item {
                        var isLearningMethodsExpanded by remember { mutableStateOf(true) }
                        CollapsibleSection(
                            title = "Learning Methods",
                            icon = Icons.Default.Psychology,
                            color = ThemeConfig.AppColors.practice,
                            isExpanded = isLearningMethodsExpanded,
                            onToggle = { isLearningMethodsExpanded = !isLearningMethodsExpanded }
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EnhancedLearningMethodItem(
                                    title = "Active Recall",
                                    description = "Strengthen your memory",
                                    stats = "85% retention rate",
                                    icon = Icons.Default.Psychology,
                                    color = ThemeConfig.AppColors.memory,
                                    onClick = { navController.navigate(Screen.ActiveRecall.route) }
                                )

                                EnhancedLearningMethodItem(
                                    title = "Spaced Repetition",
                                    description = "Optimize your learning",
                                    stats = "4 day streak",
                                    icon = Icons.Default.Timer,
                                    color = ThemeConfig.AppColors.focus,
                                    onClick = { navController.navigate(Screen.SpacedRepetition.route) }
                                )

                                EnhancedLearningMethodItem(
                                    title = "Previous Year Papers",
                                    description = "Learn from past questions",
                                    stats = "50 papers solved",
                                    icon = Icons.AutoMirrored.Filled.Assignment,
                                    color = ThemeConfig.AppColors.analysis,
                                    onClick = { navController.navigate(Screen.PYQ.route) }
                                )
                            }
                        }
                    }
                }
            }

            if (showSettingsDialog) {
                PracticeSettingsDialog(
                    onDismiss = { showSettingsDialog = false }
                )
            }
        }

        if (showDifficultyDialog) {
            DifficultySelectionDialog(
                onDifficultySelected = { difficulty ->
                    showDifficultyDialog = false
                    navController.navigate(Screen.MockTest.route + "/$difficulty")
                },
                onDismiss = { showDifficultyDialog = false }
            )
        }
    }
}

@Composable
private fun PerformanceOverviewCard(stats: PracticeStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.practice.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Performance Overview",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = ThemeConfig.AppColors.practice
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    value = stats.dailyStreak.toString(),
                    label = "Day Streak",
                    icon = Icons.Default.EmojiEvents
                )
                StatItem(
                    value = stats.questionsAnswered.toString(),
                    label = "Questions",
                    icon = Icons.Default.Quiz
                )
                StatItem(
                    value = "${(stats.accuracy * 100).toInt()}%",
                    label = "Accuracy",
                    icon = Icons.Default.Analytics
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    icon: ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ThemeConfig.AppColors.practice,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = ThemeConfig.AppColors.practice
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = ThemeConfig.AppColors.practice.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun EnhancedActionCard(
    title: String,
    description: String,
    stats: String,
    icon: ImageVector,
    onClick: () -> Unit,
    color: Color,
    progress: Float
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = color
                    )
                }
                Text(
                    text = stats,
                    style = MaterialTheme.typography.bodySmall,
                    color = color.copy(alpha = 0.7f)
                )
            }
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = color.copy(alpha = 0.7f)
            )
            
            LinearProgressWithLabel(
                progress = progress,
                label = description,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun LinearProgressWithLabel(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            progress = progress,
            modifier = Modifier.size(24.dp),
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 2.dp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SubjectPerformanceGrid(
    performances: Map<String, Float>
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.height(220.dp)
    ) {
        items(performances.entries.toList()) { (subject, performance) ->
            val subjectColor = when (subject) {
                "History" -> ThemeConfig.AppColors.history
                "Geography" -> ThemeConfig.AppColors.geography
                "Economy" -> ThemeConfig.AppColors.economy
                "Polity" -> ThemeConfig.AppColors.polity
                else -> ThemeConfig.AppColors.practice
            }
            SubjectPerformanceCard(
                subject = subject,
                performance = performance,
                color = subjectColor
            )
        }
    }
}

@Composable
private fun SubjectPerformanceCard(
    subject: String,
    performance: Float,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = subject,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = color
                )
                Text(
                    text = "${(performance * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = color
                )
            }
            
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(60.dp)
            ) {
                CircularProgressIndicator(
                    progress = { performance },
                    modifier = Modifier.fillMaxSize(),
                    color = color,
                    trackColor = color.copy(alpha = 0.1f),
                    strokeWidth = 4.dp
                )
                Icon(
                    imageVector = when (subject) {
                        "History" -> Icons.Default.History
                        "Geography" -> Icons.Default.Public
                        "Economy" -> Icons.Default.AccountBalance
                        "Polity" -> Icons.Default.Gavel
                        else -> Icons.Default.Book
                    },
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Text(
                text = "${(performance * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = color
            )
        }
    }
}

@Composable
private fun EnhancedLearningMethodItem(
    title: String,
    description: String,
    stats: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = 0.7f)
                )
                Text(
                    text = stats,
                    style = MaterialTheme.typography.bodySmall,
                    color = color.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = color.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun PracticeSettingsDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "Practice Settings",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = ThemeConfig.AppColors.practice
            )
        },
        icon = {
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                tint = ThemeConfig.AppColors.practice
            )
        },
        text = {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Settings content here
            }
        },
        confirmButton = {
            PrimaryButton(
                text = "Save",
                onClick = onDismiss, 
                color = ThemeConfig.AppColors.practice
            )
        },
        dismissButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                color = ThemeConfig.AppColors.textSecondary
            )
        },
        containerColor = ThemeConfig.AppColors.getSurfaceColor(2),
        titleContentColor = ThemeConfig.AppColors.textPrimary,
        iconContentColor = ThemeConfig.AppColors.practice
    )
}