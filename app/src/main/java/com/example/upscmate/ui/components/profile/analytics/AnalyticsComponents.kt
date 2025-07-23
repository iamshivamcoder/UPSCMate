package com.example.upscmate.ui.components.profile.analytics

import android.annotation.SuppressLint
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
    onProgressChange: ((Float) -> Unit)? = null,
    onEditClick: (() -> Unit)? = null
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
        
        if (onEditClick != null) {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Goal",
                    tint = ThemeConfig.AppColors.analysis,
                    modifier = Modifier.size(16.dp)
                )
            }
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
@SuppressLint("DefaultLocale")
@Composable
fun StudyTimeBarChart(
   dailyData: Map<String, Float>,
   modifier: Modifier = Modifier,
   maxHeight: Int = 120,
   color: Color = ThemeConfig.AppColors.analysis
) {
    val safeData = remember(dailyData) {
        try {
            if (dailyData.isEmpty()) {
                // Generate empty placeholders to show chart structure
                mapOf("M" to 0f, "T" to 0f, "W" to 0f, "T" to 0f, "F" to 0f, "S" to 0f, "S" to 0f)
            } else {
                dailyData
            }
        } catch (e: Exception) {
            mapOf("M" to 0f, "T" to 0f, "W" to 0f, "T" to 0f, "F" to 0f, "S" to 0f, "S" to 0f)
        }
    }

    val maxValue = remember(safeData) {
        try {
            val max = safeData.values.maxOfOrNull { it } ?: 0f
            if (max < 0.1f) 1f else max  // Ensure we have a non-zero max for scaling
        } catch (e: Exception) {
            1f
        }
    }

    val hasData = safeData.any { it.value > 0f }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .border(1.dp, color.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        // Always render the chart structure, even with zero values
        Row(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(maxHeight.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            safeData.forEach { (day, value) ->
                val height = if (maxValue > 0f) (value / maxValue).coerceIn(0f, 1f) else 0f
                val barHeight = (maxHeight * height).coerceAtLeast(if (!hasData) 0f else 2f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(barHeight.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(color.copy(alpha = if (hasData) 0.7f else 0.3f))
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

        // Show an overlay message if there's no actual data
        if (!hasData) {
            Text(
                text = "No study data recorded yet",
                style = MaterialTheme.typography.bodyMedium,
                color = color.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 48.dp)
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