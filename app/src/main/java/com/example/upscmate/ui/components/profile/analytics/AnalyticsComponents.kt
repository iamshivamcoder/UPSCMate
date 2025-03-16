package com.example.upscmate.ui.components.profile.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.common.icon.ExtraLargeIcon
import com.example.upscmate.ui.components.common.icon.LargeIcon
import com.example.upscmate.ui.components.common.icon.SmallIcon
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.AnalyticsViewModel
import com.example.upscmate.ui.viewmodel.profile.AnalyticsViewModel.TimePeriod

/**
 * A composable for displaying an analytics stat with an icon
 */
@Composable
fun StatItem(
    icon: ImageVector,
    title: String,
    detail: String,
    color: Color = ThemeConfig.AppColors.analysis
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Use ExtraLargeIcon for important stats to emphasize them
        ExtraLargeIcon(
            icon = icon,
            contentDescription = title,
            tint = color,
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

/**
 * A composable for displaying growth metrics
 */
@Composable
fun GrowthMetric(
    label: String,
    value: String,
    isPositive: Boolean,
    color: Color = if (isPositive) ThemeConfig.AppColors.success else ThemeConfig.AppColors.error
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * A composable for displaying analytics info items
 */
@Composable
fun AnalyticsInfoItem(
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

/**
 * A composable for displaying subject progress bars
 */
@Composable
fun SubjectProgressBar(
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
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

/**
 * A composable for displaying study goals with checkboxes and progress indicators
 */
@Composable
fun GoalItem(
    goal: String,
    progress: Float,
    onProgressChange: ((Float) -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = progress >= 1f,
            onCheckedChange = { checked ->
                if (onProgressChange != null) {
                    onProgressChange(if (checked) 1f else 0f)
                }
            },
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
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = ThemeConfig.AppColors.analysis,
                trackColor = ThemeConfig.AppColors.analysis.copy(alpha = 0.2f)
            )
        }
    }
}

/**
 * A composable for displaying study methods with their performance metrics
 */
@Composable
fun StudyMethodItem(
    icon: ImageVector,
    method: String,
    performance: String,
    color: Color = ThemeConfig.AppColors.analysis
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Replace standard Icon with SmallIcon for better sizing consistency
        SmallIcon(
            icon = icon,
            contentDescription = method,
            tint = color,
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

/**
 * A composable for displaying recommendations
 */
@Composable
fun RecommendationItem(
    icon: ImageVector,
    title: String,
    detail: String,
    color: Color = ThemeConfig.AppColors.analysis
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Use LargeIcon for recommendations to make them stand out more
        LargeIcon(
            icon = icon,
            contentDescription = title,
            tint = color,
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

/**
 * A composable for displaying simple bar chart for daily study time
 */
@Composable
fun StudyTimeBarChart(
   dailyData: Map<String, Float>,
   modifier: Modifier = Modifier,
   maxHeight: Int = 120,
   color: Color = ThemeConfig.AppColors.analysis
) {
    // Handle edge case of empty data
    if (dailyData.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
                .border(1.dp, color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No study data available",
                style = MaterialTheme.typography.bodyMedium,
                color = color.copy(alpha = 0.5f)
            )
        }
        return
    }

    // Use remember to handle possible errors
    val safeData = remember(dailyData) {
        try {
            dailyData
        } catch (e: Exception) {
            emptyMap<String, Float>()
        }
    }

    val maxValue = remember(safeData) {
        try {
            safeData.values.maxOfOrNull { it } ?: 1f
        } catch (e: Exception) {
            1f
        }
    }

    // Only proceed if we have valid data
    if (safeData.isNotEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
                .border(1.dp, color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            // Simple bar chart
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(maxHeight.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                safeData.forEach { (day, value) ->
                    val height = (value / maxValue).coerceIn(0f, 1f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height((maxHeight * height).dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(color.copy(alpha = 0.7f))
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        
                        Text(
                            text = String.format("%.1f", value),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    } else {
        // Fallback when no data is available or there was an error
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
                .border(1.dp, color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No chart data available",
                style = MaterialTheme.typography.bodyMedium,
                color = color.copy(alpha = 0.5f)
            )
        }
    }
}

/**
 * A composable for time period filter selection
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePeriodFilter(
    selectedPeriod: TimePeriod,
    onPeriodSelected: (TimePeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        listOf(TimePeriod.WEEK, TimePeriod.MONTH, TimePeriod.YEAR).forEach { period ->
            FilterChip(
                selected = selectedPeriod == period,
                onClick = { onPeriodSelected(period) },
                label = { 
                    Text(period.name.lowercase().capitalize())
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ThemeConfig.AppColors.analysis,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

private fun String.capitalize(): String {
    return this.replaceFirstChar { 
        if (it.isLowerCase()) it.titlecase() else it.toString() 
    }
}