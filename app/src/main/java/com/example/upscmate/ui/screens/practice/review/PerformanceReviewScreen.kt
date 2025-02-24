package com.example.upscmate.ui.screens.practice.review

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import com.example.upscmate.ui.components.feature.practice.PracticeCard
import com.example.upscmate.ui.components.feature.practice.PracticeTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceReviewScreen(navController: NavController) {
    var selectedTimePeriod by remember { mutableStateOf("Week") }

    Scaffold(
        topBar = {
            PracticeTopBar(
                title = "Performance Review",
                onNavigateUp = { navController.navigateUp() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Time Period Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Week", "Month", "Year").forEach { period ->
                    FilterChip(
                        selected = selectedTimePeriod == period,
                        onClick = { selectedTimePeriod = period },
                        label = { Text(period) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ThemeConfig.AppColors.practice,
                            selectedLabelColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

            // Stats Overview
            PracticeCard(
                color = ThemeConfig.AppColors.practice
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatItem(
                        value = "85%",
                        label = "Accuracy",
                        icon = Icons.Default.CheckCircle
                    )
                    StatItem(
                        value = "450",
                        label = "Questions",
                        icon = Icons.Default.Quiz
                    )
                    StatItem(
                        value = "12h",
                        label = "Time Spent",
                        icon = Icons.Default.Timer
                    )
                }
            }

            // Performance Chart
            PracticeCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                color = ThemeConfig.AppColors.practice
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Performance Trend",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Chart implementation goes here
                }
            }

            // Subject-wise Performance
            PracticeCard(
                color = ThemeConfig.AppColors.practice
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Subject Performance",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SubjectPerformanceItem(
                        subject = "History",
                        score = 85,
                        color = ThemeConfig.AppColors.success
                    )
                    SubjectPerformanceItem(
                        subject = "Geography",
                        score = 75,
                        color = ThemeConfig.AppColors.memory
                    )
                    SubjectPerformanceItem(
                        subject = "Economy",
                        score = 90,
                        color = ThemeConfig.AppColors.important
                    )
                }
            }

            // Areas for Improvement
            PracticeCard(
                color = ThemeConfig.AppColors.practice
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Areas for Improvement",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                    ImprovementItem(
                        text = "Time management in Modern History questions",
                        icon = Icons.Default.Timer
                    )
                    ImprovementItem(
                        text = "Accuracy in Geography Map-based questions",
                        icon = Icons.Default.LocationOn
                    )
                }
            }
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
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
            style = MaterialTheme.typography.titleLarge,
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
private fun SubjectPerformanceItem(
    subject: String,
    score: Int,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = subject,
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.practice
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LinearProgressIndicator(
                modifier = Modifier.width(100.dp),
                progress = { score / 100f },
                color = color,
                trackColor = color.copy(alpha = 0.2f)
            )
            Text(
                text = "$score%",
                style = MaterialTheme.typography.bodyMedium,
                color = color
            )
        }
    }
}

@Composable
private fun ImprovementItem(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ThemeConfig.AppColors.practice.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.practice
        )
    }
}