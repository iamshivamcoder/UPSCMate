package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.data.repository.firestore.SessionStats
import com.example.upscmate.ui.screens.study.StudySessionViewModel
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import com.example.upscmate.ui.viewmodel.profile.StudyStats
import com.example.upscmate.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    navController: NavController,
    sessionViewModel: StudySessionViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    // Load stats when the screen is first displayed
    LaunchedEffect(Unit) {
        sessionViewModel.loadSessionStats()
        sessionViewModel.loadTodaysSessions()
        profileViewModel.refreshData() // Refresh profile data to get the latest stats
    }
    
    val stats by sessionViewModel.sessionStats.collectAsState()
    val todaysSessions by sessionViewModel.todaysSessions.collectAsState()
    val profileStats by profileViewModel.studyStats.collectAsState()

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
                            Icons.AutoMirrored.Filled.ArrowBack,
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
                    profileStats = profileStats,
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Failed to load stats: ${(stats as Resource.Error).message}",
                            color = MaterialTheme.colorScheme.error
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = {
                                sessionViewModel.loadSessionStats()
                                sessionViewModel.loadTodaysSessions()
                                profileViewModel.refreshData()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemeConfig.AppColors.analysis
                            )
                        ) {
                            Text("Retry")
                        }
                    }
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
    profileStats: StudyStats,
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
                averageMinutes = stats.averageDurationMinutes,
                studyHours = profileStats.studyHours,
                questionsAnswered = profileStats.questionsAnswered,
                testsCompleted = profileStats.testsCompleted,
                streakDays = profileStats.streakDays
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
    averageMinutes: Int,
    studyHours: Int,
    questionsAnswered: Int,
    testsCompleted: Int,
    streakDays: Int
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
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                title = "Average Session",
                detail = "${averageMinutes} minutes",
                color = ThemeConfig.AppColors.success
            )
            
            // Show total stats from profile
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                color = Color.Gray.copy(alpha = 0.2f)
            )
            
            Text(
                text = "Overall Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.analysis
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            StatItem(
                icon = Icons.Default.AccessTime,
                title = "Total Study Hours",
                detail = "$studyHours hours",
                color = ThemeConfig.AppColors.focus
            )
            
            StatItem(
                icon = Icons.Default.Quiz,
                title = "Questions Answered",
                detail = "$questionsAnswered questions",
                color = ThemeConfig.AppColors.creativity
            )
            
            StatItem(
                icon = Icons.Default.Assessment,
                title = "Tests Completed",
                detail = "$testsCompleted tests",
                color = ThemeConfig.AppColors.important
            )
            
            StatItem(
                icon = Icons.Default.Whatshot,
                title = "Current Streak",
                detail = "$streakDays days",
                color = ThemeConfig.AppColors.premium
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
            
            val items = typeDistribution.entries.toList()
            
            items.forEachIndexed { index, entry ->
                val type = entry.key
                val count = entry.value
                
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
                if (index < items.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        color = ThemeConfig.AppColors.border.copy(alpha = 0.4f)
                    )
                }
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
            
            val subjectDistribution = listOf(
                Triple("History", 0.3f, ThemeConfig.AppColors.reading),
                Triple("Geography", 0.25f, ThemeConfig.AppColors.writing),
                Triple("Economy", 0.2f, ThemeConfig.AppColors.memory),
                Triple("Polity", 0.25f, ThemeConfig.AppColors.problemSolving)
            )
            
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                subjectDistribution.forEach { (subject, progress, color) ->
                    SubjectTimeBar(
                        subject = subject,
                        progress = progress,
                        color = color
                    )
                }
            }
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
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(vertical = 16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val weekData = listOf(
                    Pair("Mon", 1.5f),
                    Pair("Tue", 2.3f),
                    Pair("Wed", 3.7f),
                    Pair("Thu", 2.0f),
                    Pair("Fri", 0.5f),
                    Pair("Sat", 4.5f),
                    Pair("Sun", 2.8f)
                )
                
                val maxValue = weekData.maxOf { it.second }
                
                weekData.forEach { (day, hours) ->
                    val barHeight = (hours / maxValue) * 150f
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(barHeight.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(ThemeConfig.AppColors.highlight.copy(alpha = 0.7f))
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = day,
                            style = MaterialTheme.typography.bodySmall,
                            color = ThemeConfig.AppColors.textPrimary
                        )
                        
                        Text(
                            text = "${hours}h",
                            style = MaterialTheme.typography.labelSmall,
                            color = ThemeConfig.AppColors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    color: Color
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
    color: Color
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
            progress = { progress },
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