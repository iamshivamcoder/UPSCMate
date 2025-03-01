package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.ui.screens.study.StudySessionViewModel
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.data.repository.firestore.SessionStats
import com.example.upscmate.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    navController: NavController,
    viewModel: StudySessionViewModel = hiltViewModel()
) {
    // Load stats when the screen is first displayed
    LaunchedEffect(Unit) {
        viewModel.loadSessionStats()
        viewModel.loadTodaysSessions()
    }
    
    val stats by viewModel.sessionStats.collectAsState()
    val todaysSessions by viewModel.todaysSessions.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Usage Stats",
                        style = MaterialTheme.typography.titleLarge,
                        color = ThemeConfig.AppColors.analysis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.analysis
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                )
            )
        }
    ) { padding ->
        when (stats) {
            is Resource.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is Resource.Success -> {
                val sessionStats = (stats as Resource.Success<SessionStats>).data
                StatsContent(
                    modifier = Modifier.padding(padding),
                    stats = sessionStats,
                    todaysSessions = when (todaysSessions) {
                        is Resource.Success -> (todaysSessions as Resource.Success).data.size
                        else -> 0
                    }
                )
            }
            is Resource.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Failed to load stats: ${(stats as Resource.Error).message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No stats available")
                }
            }
        }
    }
}

@Composable
private fun StatsContent(
    modifier: Modifier = Modifier,
    stats: SessionStats,
    todaysSessions: Int
) {
    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        // Daily Usage Summary
        item {
            DailyUsageSummary(
                totalSessions = todaysSessions,
                totalMinutes = stats.totalDurationMinutes,
                averageMinutes = stats.averageDurationMinutes
            )
        }

        // Feature Usage Stats
        item {
            FeatureUsageStats(stats.typeDistribution)
        }

        // Time Distribution
        item {
            TimeDistribution()
        }

        // Engagement Metrics
        item {
            EngagementMetrics(
                totalSessions = stats.totalSessions,
                completedSessions = stats.completedSessions,
                targetAchieved = stats.targetAchievedCount
            )
        }

        // Weekly Usage Trends
        item {
            WeeklyUsageTrends()
        }
    }
}

@Composable
private fun DailyUsageSummary(
    totalSessions: Int,
    totalMinutes: Int,
    averageMinutes: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Today's Usage",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.practice
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            StatItem(
                icon = Icons.Default.Timer,
                title = "Total Time",
                detail = "${totalMinutes / 60}h ${totalMinutes % 60}m",
                color = ThemeConfig.AppColors.energy
            )
            
            StatItem(
                icon = Icons.Default.School,
                title = "Study Sessions",
                detail = "$totalSessions sessions today",
                color = ThemeConfig.AppColors.study
            )
            
            StatItem(
                icon = Icons.Default.TrendingUp,
                title = "Average Session",
                detail = "${averageMinutes} minutes",
                color = ThemeConfig.AppColors.success
            )
        }
    }
}

@Composable
private fun FeatureUsageStats(typeDistribution: Map<FirestoreStudySession.StudyType, Int>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Study Types",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.creativity
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            typeDistribution.forEach { (type, count) ->
                FeatureUsageItem(
                    icon = when (type) {
                        FirestoreStudySession.StudyType.GENERAL -> Icons.Default.School
                        FirestoreStudySession.StudyType.REVISION -> Icons.Default.Refresh
                        FirestoreStudySession.StudyType.PRACTICE -> Icons.Default.Edit
                        FirestoreStudySession.StudyType.NOTES_MAKING -> Icons.Default.Edit
                        FirestoreStudySession.StudyType.MIND_MAP -> Icons.Default.AccountTree
                        FirestoreStudySession.StudyType.FLASHCARDS -> Icons.Default.Style
                    },
                    feature = type.name.lowercase().replaceFirstChar { it.uppercase() }.replace('_', ' '),
                    usage = "$count sessions",
                    color = when (type) {
                        FirestoreStudySession.StudyType.GENERAL -> ThemeConfig.AppColors.beginner
                        FirestoreStudySession.StudyType.REVISION -> ThemeConfig.AppColors.intermediate
                        FirestoreStudySession.StudyType.PRACTICE -> ThemeConfig.AppColors.advanced
                        FirestoreStudySession.StudyType.NOTES_MAKING -> ThemeConfig.AppColors.expert
                        FirestoreStudySession.StudyType.MIND_MAP -> ThemeConfig.AppColors.master
                        FirestoreStudySession.StudyType.FLASHCARDS -> ThemeConfig.AppColors.special
                    }
                )
            }
        }
    }
}

@Composable
private fun TimeDistribution() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Time Distribution",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.planning
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            SubjectTimeBar(
                subject = "History",
                progress = 0.3f,
                color = ThemeConfig.AppColors.reading
            )
            SubjectTimeBar(
                subject = "Geography",
                progress = 0.25f,
                color = ThemeConfig.AppColors.writing
            )
            SubjectTimeBar(
                subject = "Economy",
                progress = 0.2f,
                color = ThemeConfig.AppColors.memory
            )
            SubjectTimeBar(
                subject = "Polity",
                progress = 0.25f,
                color = ThemeConfig.AppColors.problemSolving
            )
        }
    }
}

@Composable
private fun EngagementMetrics(
    totalSessions: Int,
    completedSessions: Int,
    targetAchieved: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Engagement",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.special
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            EngagementItem(
                icon = Icons.Default.DateRange,
                metric = "Total Sessions",
                value = "$totalSessions sessions",
                color = ThemeConfig.AppColors.important
            )
            
            EngagementItem(
                icon = Icons.Default.CheckCircle,
                metric = "Completion Rate",
                value = "${(completedSessions * 100f / totalSessions).toInt()}% completed",
                color = ThemeConfig.AppColors.success
            )
            
            EngagementItem(
                icon = Icons.Default.Favorite,
                metric = "Targets Achieved",
                value = "$targetAchieved achieved",
                color = ThemeConfig.AppColors.premium
            )
        }
    }
}

@Composable
private fun WeeklyUsageTrends() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Weekly Trends",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.highlight
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Weekly usage graph will be implemented",
                    color = ThemeConfig.AppColors.getTextColor(false)
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = color
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = ThemeConfig.AppColors.getTextColor(false)
            )
        }
    }
}

@Composable
private fun FeatureUsageItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    feature: String,
    usage: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = feature,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = color
            )
            Text(
                text = usage,
                style = MaterialTheme.typography.bodySmall,
                color = ThemeConfig.AppColors.getTextColor(false)
            )
        }
    }
}

@Composable
private fun SubjectTimeBar(
    subject: String,
    progress: Float,
    color: androidx.compose.ui.graphics.Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyMedium,
                color = color
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = color.copy(alpha = 0.7f)
            )
        }
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
private fun EngagementItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    metric: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = metric,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = color
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = color.copy(alpha = 0.7f)
            )
        }
    }
}