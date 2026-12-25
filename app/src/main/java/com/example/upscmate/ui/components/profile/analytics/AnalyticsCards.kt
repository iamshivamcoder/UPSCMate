package com.example.upscmate.ui.components.profile.analytics

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.upscmate.ui.components.common.icon.PremiumIconButton
import com.example.upscmate.ui.components.common.icon.SubtleIconButton
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.AnalyticsViewModel
import com.example.upscmate.ui.viewmodel.profile.ExtendedStudyStats
import com.example.upscmate.ui.viewmodel.profile.SubjectProgress
import com.example.upscmate.ui.viewmodel.profile.StudyGoal
import com.example.upscmate.ui.viewmodel.profile.StudyMethodStats
import java.util.Locale

@Composable
private fun AnalyticsContainerCard(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        content()
    }
}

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
    val hasSubjectData = subjectPerformance.first.isNotEmpty() &&
            subjectPerformance.second.isNotEmpty() &&
            !subjectPerformance.first.contains("N/A") &&
            !subjectPerformance.second.contains("N/A") &&
            !subjectPerformance.first.contains("No data", ignoreCase = true) &&
            !subjectPerformance.second.contains("No data", ignoreCase = true)

    AnalyticsContainerCard(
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
                detail = if (hasSubjectData) {
                    "Strongest: ${subjectPerformance.first}, Weakest: ${subjectPerformance.second}"
                } else {
                    "Complete more practice to see performance"
                },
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
    studyTimeStats: ExtendedStudyStats,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    AnalyticsContainerCard(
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

                // Only show growth indicator if we have actual study data
                val hasStudyData = studyTimeStats.totalFocusTime > 0

                if (hasStudyData) {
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
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bar chart visualization
            StudyTimeBarChart(
                dailyData = studyTimeStats.dailyStats,
                color = color,
                modifier = Modifier.fillMaxWidth()
            )

            val hasStudyTime = studyTimeStats.totalFocusTime > 0

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val totalHours = AnalyticsViewModel.durationToHours(studyTimeStats.totalFocusTime)
                
                AnalyticsInfoItem(
                    value = String.format(Locale.getDefault(), "%.1f", totalHours),
                    label = "Total Hours",
                    color = color
                )

                // Calculate max daily hours safely
                val maxDailyHours = try {
                    if (studyTimeStats.dailyStats.isEmpty()) {
                        0f
                    } else {
                        studyTimeStats.dailyStats.values.maxOrNull() ?: 0f
                    }
                } catch (e: Exception) {
                    0f
                }
                
                AnalyticsInfoItem(
                    value = String.format(Locale.getDefault(), "%.1f", maxDailyHours),
                    label = "Most in a Day",
                    color = color
                )

                // Calculate average daily hours with safeguards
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

            if (!hasStudyTime) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Complete study sessions to see your trends",
                    style = MaterialTheme.typography.bodySmall,
                    color = color.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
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
    subjects: List<SubjectProgress>,
    onViewAllClick: () -> Unit,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    AnalyticsContainerCard(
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
    goals: List<StudyGoal>,
    onAddGoalClick: (String) -> Unit,
    onGoalProgressUpdate: (Int, Float) -> Unit,
    onEditGoalClick: ((Int, String) -> Unit)? = null,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingGoalIndex by remember { mutableStateOf<Int?>(null) }
    val context = LocalContext.current
    
    AnalyticsContainerCard(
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
                    onClick = {
                        editingGoalIndex = null
                        showDialog = true
                    },
                    contentDescription = "Add Goal",
                    color = color
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (goals.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = color.copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(36.dp)
                            .padding(bottom = 8.dp)
                    )

                    Text(
                        text = "No goals set yet",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = color
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Add goals to track your study progress",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            editingGoalIndex = null
                            showDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = color.copy(alpha = 0.1f),
                            contentColor = color
                        ),
                        modifier = Modifier.fillMaxWidth(0.7f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Your First Goal")
                    }
                }
            } else {
                goals.forEachIndexed { index, goal ->
                    GoalItem(
                        goal = goal.description,
                        progress = goal.progress,
                        onProgressChange = { progress ->
                            onGoalProgressUpdate(index, progress)
                        },
                        onEditClick = {
                            editingGoalIndex = index
                            showDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        StudyGoalSettingDialog(
            onDismiss = {
                showDialog = false
                editingGoalIndex = null
            },
            onSaveGoal = { dailyMinutes, weeklyMinutes ->
                // Create a goal description based on the time settings
                val dailyHours = dailyMinutes / 60
                val dailyMins = dailyMinutes % 60
                val dailyText = if (dailyMins > 0) "${dailyHours}h ${dailyMins}m" else "${dailyHours}h"
                val weeklyHours = weeklyMinutes / 60
                
                val goalDescription = "Study ${dailyText} daily (${weeklyHours}h weekly)"
                val idx = editingGoalIndex
                if (idx != null && onEditGoalClick != null) {
                    onEditGoalClick(idx, goalDescription)
                } else {
                    onAddGoalClick(goalDescription)
                }
                editingGoalIndex = null
                
                Toast.makeText(
                    context,
                    if (idx != null) "Goal updated: $goalDescription" else "Goal set: $goalDescription",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}

/**
 * Study Methods Performance Analytics Card
 */
@Composable
fun StudyMethodsCard(
    studyMethodStats: StudyMethodStats,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    AnalyticsContainerCard(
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
    AnalyticsContainerCard(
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
                    text = "Recommendations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )

                // Premium tag to indicate this is a premium feature
                Text(
                    text = "AI Powered",
                    style = MaterialTheme.typography.labelSmall,
                    color = ThemeConfig.AppColors.premium,
                    modifier = Modifier
                        .background(
                            color = ThemeConfig.AppColors.premium.copy(alpha = 0.1f),
                            shape = MaterialTheme.shapes.extraSmall
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (recommendations.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Analyzing your study patterns",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = color
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Continue studying to receive personalized recommendations",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                recommendations.forEach { (icon, title, detail) ->
                    RecommendationItem(
                        icon = icon,
                        title = title,
                        detail = detail,
                        color = color
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Add a See More button for premium users
                TextButton(
                    onClick = { /* Navigate to detailed recommendations */ },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelMedium,
                        color = color
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Dialog for setting study goals
 */
@Composable
fun StudyGoalSettingDialog(
    onDismiss: () -> Unit,
    onSaveGoal: (dailyMinutes: Int, weeklyMinutes: Int) -> Unit,
) {
    var dailyMinutes by remember { mutableIntStateOf(180) } // Default: 3 hours
    var weeklyMinutes by remember { mutableIntStateOf(900) } // Default: 15 hours
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Set Your Study Goals",
                    style = MaterialTheme.typography.titleLarge,
                    color = ThemeConfig.AppColors.analysis
                )
                
                // Daily goal slider
                Text(
                    text = "Daily Goal: ${dailyMinutes / 60} hours ${dailyMinutes % 60} min",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Slider(
                    value = dailyMinutes.toFloat(),
                    onValueChange = { dailyMinutes = it.toInt() },
                    valueRange = 30f..480f, // 30 min to 8 hours
                    steps = 47, // 30 minute increments
                    colors = SliderDefaults.colors(
                        thumbColor = ThemeConfig.AppColors.analysis,
                        activeTrackColor = ThemeConfig.AppColors.analysis
                    )
                )
                
                // Weekly goal slider
                Text(
                    text = "Weekly Goal: ${weeklyMinutes / 60} hours",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Slider(
                    value = weeklyMinutes.toFloat(),
                    onValueChange = { weeklyMinutes = it.toInt() },
                    valueRange = 180f..2100f, // 3 hours to 35 hours
                    steps = 32, // 1 hour increments
                    colors = SliderDefaults.colors(
                        thumbColor = ThemeConfig.AppColors.analysis,
                        activeTrackColor = ThemeConfig.AppColors.analysis
                    )
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = { 
                            onSaveGoal(dailyMinutes, weeklyMinutes)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeConfig.AppColors.analysis
                        )
                    ) {
                        Text("Save Goals")
                    }
                }
            }
        }
    }
}
