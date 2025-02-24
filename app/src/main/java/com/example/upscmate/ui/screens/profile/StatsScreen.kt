package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(navController: NavController) {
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Daily Usage Summary
            item {
                DailyUsageSummary()
            }

            // Feature Usage Stats
            item {
                FeatureUsageStats()
            }

            // Time Distribution
            item {
                TimeDistribution()
            }

            // Engagement Metrics
            item {
                EngagementMetrics()
            }

            // Weekly Usage Trends
            item {
                WeeklyUsageTrends()
            }
        }
    }
}

@Composable
private fun DailyUsageSummary() {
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
                detail = "2 hours 30 minutes",
                color = ThemeConfig.AppColors.energy
            )
            
            StatItem(
                icon = Icons.Default.School,
                title = "Study Sessions",
                detail = "4 sessions completed",
                color = ThemeConfig.AppColors.study
            )
            
            StatItem(
                icon = Icons.Default.TrendingUp,
                title = "Productivity Score",
                detail = "85% (Good)",
                color = ThemeConfig.AppColors.success
            )
        }
    }
}

@Composable
private fun FeatureUsageStats() {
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
                text = "Feature Usage",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.creativity
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            FeatureUsageItem(
                icon = Icons.Default.Book,
                feature = "Syllabus",
                usage = "45% of total time",
                color = ThemeConfig.AppColors.beginner
            )
            
            FeatureUsageItem(
                icon = Icons.Default.QuestionAnswer,
                feature = "Practice",
                usage = "30% of total time",
                color = ThemeConfig.AppColors.intermediate
            )
            
            FeatureUsageItem(
                icon = Icons.Default.Timer,
                feature = "Pomodoro",
                usage = "25% of total time",
                color = ThemeConfig.AppColors.advanced
            )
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
private fun EngagementMetrics() {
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
                metric = "Study Streak",
                value = "5 days",
                color = ThemeConfig.AppColors.important
            )
            
            EngagementItem(
                icon = Icons.Default.CheckCircle,
                metric = "Completion Rate",
                value = "92% tasks completed",
                color = ThemeConfig.AppColors.success
            )
            
            EngagementItem(
                icon = Icons.Default.Favorite,
                metric = "Focus Score",
                value = "8.5/10",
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