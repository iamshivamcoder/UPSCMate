package com.example.upscmate.ui.components.profile.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.common.icon.PremiumIconButton
import com.example.upscmate.ui.components.common.icon.SubtleIconButton
import com.example.upscmate.ui.components.practice.PracticeCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.AnalyticsViewModel
import java.util.Locale

/**
* Quick Stats Analytics Card
*/
@Composable
fun QuickStatsCard(
    syllabusCoverage: String,
    averageStudyTime: String,
    subjectPerformance: Pair<String, String>,
    growthStats: List<Triple<String, String, Boolean>> = emptyList(),
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    PracticeCard(
        color = color,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Quick Stats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Stats with icons
            StatItem(
                icon = Icons.Default.Timeline,
                title = "Syllabus Coverage",
                detail = syllabusCoverage,
                color = color
            )

            StatItem(
                icon = Icons.Default.Timer,
                title = "Average Study Time",
                detail = averageStudyTime,
                color = color
            )

            StatItem(
                icon = Icons.Default.Star,
                title = "Subject Performance",
                detail = "Strongest: ${subjectPerformance.first}, Weakest: ${subjectPerformance.second}",
                color = color
            )

            // Growth metrics if provided
            if (growthStats.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Growth Metrics",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = color
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    growthStats.forEach { (label, value, isPositive) ->
                        GrowthMetric(
                            label = label,
                            value = value,
                            isPositive = isPositive
                        )
                    }
                }
            }
        }
    }
}

/**
 * Study Time Trend Analytics Card
 */
@Composable
fun StudyTimeTrendCard(
    studyTimeStats: AnalyticsViewModel.ExtendedStudyStats,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    PracticeCard(
        color = color,
        modifier = modifier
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
                    color = color
                )

                val growthColor = if (studyTimeStats.growthPercentage >= 0) 
                    ThemeConfig.AppColors.success else ThemeConfig.AppColors.error
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (studyTimeStats.growthPercentage >= 0) 
                            Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                        contentDescription = null,
                        tint = growthColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${if (studyTimeStats.growthPercentage >= 0) "+" else ""}${studyTimeStats.growthPercentage}% vs last week",
                        style = MaterialTheme.typography.labelSmall,
                        color = growthColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bar chart visualization
            StudyTimeBarChart(
                dailyData = studyTimeStats.dailyStats,
                color = color,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val totalHours = try {
                    studyTimeStats.totalFocusTime / 3600f
                } catch (e: Exception) {
                    0f
                }
                
                AnalyticsInfoItem(
                    value = String.format(Locale.getDefault(), "%.1f", totalHours),
                    label = "Total Hours",
                    color = color
                )
                
                // Calculate max daily hours
                val maxDailyHours = try {
                    studyTimeStats.dailyStats.values.maxOrNull() ?: 0f
                } catch (e: Exception) {
                    0f
                }
                
                AnalyticsInfoItem(
                    value = String.format(Locale.getDefault(), "%.1f", maxDailyHours),
                    label = "Most in a Day",
                    color = color
                )
                
                // Calculate average daily hours
                val avgDailyHours = try {
                    if (studyTimeStats.totalDaysStudied > 0)
                        totalHours / studyTimeStats.totalDaysStudied
                    else 0f
                } catch (e: Exception) {
                    0f
                }
                
                AnalyticsInfoItem(
                    value = String.format(Locale.getDefault(), "%.1f", avgDailyHours),
                    label = "Daily Average",
                    color = color
                )
            }
        }
    }
}

/**
 * Topic Completion Analytics Card
 */
@Composable
fun TopicCompletionCard(
    subjects: List<AnalyticsViewModel.SubjectProgress>,
    onViewAllClick: () -> Unit,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    PracticeCard(
        color = color,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Topic Completion",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                
                // Use PremiumIconButton for premium features
                PremiumIconButton(
                    icon = Icons.AutoMirrored.Filled.ViewList,
                    onClick = onViewAllClick,
                    contentDescription = "View All Topics",
                    color = color
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            subjects.forEach { subject ->
                val subjectColor = when (subject.subjectName) {
                    "History" -> ThemeConfig.AppColors.history
                    "Geography" -> ThemeConfig.AppColors.geography
                    "Economy" -> ThemeConfig.AppColors.economy
                    "Polity" -> ThemeConfig.AppColors.polity
                    else -> color
                }
                
                SubjectProgressBar(
                    subject = subject.subjectName,
                    progress = subject.progress,
                    color = subjectColor
                )
            }
        }
    }
}

/**
 * Study Goals Analytics Card
 */
@Composable
fun StudyGoalsCard(
    goals: List<AnalyticsViewModel.StudyGoal>,
    onAddGoalClick: () -> Unit,
    onGoalProgressUpdate: (Int, Float) -> Unit,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    PracticeCard(
        color = color,
        modifier = modifier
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
                    color = color
                )

                // Use SubtleIconButton for adding goals
               SubtleIconButton(
                   icon = Icons.Default.Add,
                   onClick = onAddGoalClick,
                   contentDescription = "Add Goal",
                   color = color
               )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (goals.isEmpty()) {
                Text(
                    text = "No goals set. Add a goal to track your progress!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                goals.forEachIndexed { index, goal ->
                    GoalItem(
                        goal = goal.description,
                        progress = goal.progress,
                        onProgressChange = { progress ->
                            onGoalProgressUpdate(index, progress)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Study Methods Performance Analytics Card
 */
@Composable
fun StudyMethodsCard(
    studyMethodStats: AnalyticsViewModel.StudyMethodStats,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    PracticeCard(
        color = color,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Study Methods Performance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(12.dp))

            StudyMethodItem(
                icon = Icons.Default.Psychology,
                method = "Active Recall",
                performance = studyMethodStats.activeRecallPerformance,
                color = color
            )

            StudyMethodItem(
                icon = Icons.Default.Repeat,
                method = "Spaced Repetition",
                performance = studyMethodStats.spacedRepetitionStatus,
                color = color
            )

            StudyMethodItem(
                icon = Icons.Default.ViewAgenda,
                method = "Flashcards",
                performance = studyMethodStats.flashcardCompletion,
                color = color
            )
        }
    }
}

/**
 * Recommendations Analytics Card
 */
@Composable
fun RecommendationsCard(
    recommendations: List<Triple<ImageVector, String, String>>,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    PracticeCard(
        color = color,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Recommendations",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (recommendations.isEmpty()) {
                Text(
                    text = "No recommendations available yet. Keep studying!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                recommendations.forEach { (icon, title, detail) ->
                    RecommendationItem(
                        icon = icon,
                        title = title,
                        detail = detail,
                        color = color
                    )
                }
            }
        }
    }
}