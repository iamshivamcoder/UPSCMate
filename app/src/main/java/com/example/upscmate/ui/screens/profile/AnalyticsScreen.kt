package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.practice.PracticeCard
import com.example.upscmate.ui.components.practice.PracticeTopBar
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(navController: NavController) {
    // Time period filter state
    var selectedPeriod by remember { mutableStateOf("Week") }
    val timeFilterOptions = listOf("Week", "Month", "Year")

    Scaffold(
        topBar = {
            PracticeTopBar(
                title = "Performance Analytics",
                onBackClick = { navController.navigateUp() }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Time Period Filter
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    timeFilterOptions.forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ThemeConfig.AppColors.analysis,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            // Quick Stats
            item {
                PracticeCard(
                    color = ThemeConfig.AppColors.analysis
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Quick Stats",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ThemeConfig.AppColors.analysis
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Stats with icons
                        StatItem(
                            icon = Icons.Default.Timeline,
                            title = "Syllabus Coverage",
                            detail = "Prelims: 42%, Mains: 30%, Optional: 20%"
                        )

                        StatItem(
                            icon = Icons.Default.Timer,
                            title = "Average Study Time",
                            detail = "3 hours/day"
                        )

                        StatItem(
                            icon = Icons.Default.Star,
                            title = "Subject Performance",
                            detail = "Strongest: History, Weakest: Economy"
                        )

                        // New growth metrics
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Growth Metrics",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = ThemeConfig.AppColors.analysis
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            GrowthMetric(
                                label = "Study Time",
                                value = "+15%",
                                isPositive = true
                            )
                            GrowthMetric(
                                label = "Questions",
                                value = "+23%",
                                isPositive = true
                            )
                            GrowthMetric(
                                label = "Accuracy",
                                value = "+8%",
                                isPositive = true
                            )
                        }
                    }
                }
            }

            // Study Time Trend with enhanced design
            item {
                PracticeCard(
                    color = ThemeConfig.AppColors.analysis
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Study Time Trend",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ThemeConfig.AppColors.analysis
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = ThemeConfig.AppColors.success,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+10% vs last week",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ThemeConfig.AppColors.success
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Simple chart representation (placeholder)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .border(1.dp, ThemeConfig.AppColors.analysis.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            // Placeholder visualization - would be replaced with actual chart
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .height(120.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                // Simple bar chart representation
                                for (i in 1..7) {
                                    val height = when(i) {
                                        1 -> 0.7f  // Mon
                                        2 -> 0.5f  // Tue
                                        3 -> 0.85f // Wed
                                        4 -> 0.3f  // Thu
                                        5 -> 0.6f  // Fri
                                        6 -> 1.0f  // Sat
                                        else -> 0.8f // Sun
                                    }

                                    val day = when(i) {
                                        1 -> "M"
                                        2 -> "T"
                                        3 -> "W"
                                        4 -> "T"
                                        5 -> "F"
                                        6 -> "S"
                                        else -> "S"
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height(120.dp * height)
                                                .background(ThemeConfig.AppColors.analysis.copy(alpha = 0.7f))
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = day,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AnalyticsInfoItem(
                                value = "23.5",
                                label = "Total Hours",
                                color = ThemeConfig.AppColors.analysis
                            )
                            AnalyticsInfoItem(
                                value = "5.0",
                                label = "Most in a Day",
                                color = ThemeConfig.AppColors.analysis
                            )
                            AnalyticsInfoItem(
                                value = "3.4",
                                label = "Daily Average",
                                color = ThemeConfig.AppColors.analysis
                            )
                        }
                    }
                }
            }

            // Topic Completion
            item {
                PracticeCard(
                    color = ThemeConfig.AppColors.analysis
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Topic Completion",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ThemeConfig.AppColors.analysis
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        SubjectProgressBar("History", 0.8f, ThemeConfig.AppColors.history)
                        SubjectProgressBar("Geography", 0.6f, ThemeConfig.AppColors.geography)
                        SubjectProgressBar("Economy", 0.4f, ThemeConfig.AppColors.economy)
                        SubjectProgressBar("Polity", 0.7f, ThemeConfig.AppColors.polity)

                        Button(
                            onClick = { /* Navigate to detailed topic view */ },
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemeConfig.AppColors.analysis
                            )
                        ) {
                            Text("View All Topics")
                        }
                    }
                }
            }

            // Study Goals
            item {
                PracticeCard(
                    color = ThemeConfig.AppColors.analysis
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Study Goals",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ThemeConfig.AppColors.analysis
                            )

                            TextButton(
                                onClick = { /* Add goal */ },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = ThemeConfig.AppColors.analysis
                                )
                            ) {
                                Text("Add Goal")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        GoalItem(
                            goal = "Study 30 hours this week", 
                            progress = 0.6f
                        )

                        GoalItem(
                            goal = "Complete Indian Polity by Friday", 
                            progress = 0.8f
                        )

                        GoalItem(
                            goal = "Revise Modern History today", 
                            progress = 0.3f
                        )
                    }
                }
            }

            // Study Methods Performance
            item {
                PracticeCard(
                    color = ThemeConfig.AppColors.analysis
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Study Methods Performance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ThemeConfig.AppColors.analysis
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        StudyMethodItem(
                            icon = Icons.Default.Psychology,
                            method = "Active Recall",
                            performance = "80% correct in last practice"
                        )

                        StudyMethodItem(
                            icon = Icons.Default.Repeat,
                            method = "Spaced Repetition",
                            performance = "5 topics revised, 3 pending"
                        )

                        StudyMethodItem(
                            icon = Icons.Default.ViewAgenda,
                            method = "Flashcards",
                            performance = "20 cards completed today"
                        )
                    }
                }
            }

            // Recommendations
            item {
                PracticeCard(
                    color = ThemeConfig.AppColors.analysis
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Recommendations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ThemeConfig.AppColors.analysis
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        RecommendationItem(
                            icon = Icons.Default.Warning,
                            title = "Weak Areas",
                            detail = "Environment & Ecology needs more focus"
                        )

                        RecommendationItem(
                            icon = Icons.Default.TrendingUp,
                            title = "Next Steps",
                            detail = "Revisit Indian Economy basics"
                        )

                        RecommendationItem(
                            icon = Icons.Default.Schedule,
                            title = "Due for Revision",
                            detail = "Modern History chapter 3"
                        )
                    }
                }
            }

            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String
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
            tint = ThemeConfig.AppColors.analysis,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GrowthMetric(
    label: String,
    value: String,
    isPositive: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = if (isPositive) ThemeConfig.AppColors.success else ThemeConfig.AppColors.error,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AnalyticsInfoItem(
    value: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value, 
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SubjectProgressBar(
    subject: String,
    progress: Float,
    color: Color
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
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = color
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
private fun GoalItem(
    goal: String,
    progress: Float
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = progress >= 1f,
            onCheckedChange = { /* Update goal completion status */ },
            colors = CheckboxDefaults.colors(
                checkedColor = ThemeConfig.AppColors.analysis,
                uncheckedColor = ThemeConfig.AppColors.analysis
            )
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
        ) {
            Text(
                text = goal,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth(),
                color = ThemeConfig.AppColors.analysis,
                trackColor = ThemeConfig.AppColors.analysis.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
private fun StudyMethodItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    method: String,
    performance: String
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
            tint = ThemeConfig.AppColors.analysis,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = method,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = performance,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecommendationItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String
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
            tint = ThemeConfig.AppColors.analysis,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}