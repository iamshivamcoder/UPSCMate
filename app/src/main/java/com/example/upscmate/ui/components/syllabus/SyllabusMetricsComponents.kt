package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.common.progress.SimpleProgressBar
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
fun PieChart(
    categories: List<Pair<String, Float>>,
    categoryColors: List<Color>
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Category-wise Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Extract chart to its own function
            CategoryPieChart(categories, categoryColors)
        }
    }
}

@Composable
private fun CategoryPieChart(
    categories: List<Pair<String, Float>>,
    categoryColors: List<Color>
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val fallbackColor = ThemeConfig.AppColors.study
    
    if (categories.isEmpty()) {
        Text(
            text = "No category progress yet",
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant
        )
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Chart
        Box(
            modifier = Modifier
                .size(160.dp)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            val safeTotal = categories.sumOf {
                val v = if (it.second.isFinite()) it.second.coerceAtLeast(0f) else 0f
                v.toDouble()
            }.toFloat()

            Canvas(modifier = Modifier.fillMaxSize()) {
                if (safeTotal <= 0f) {
                    drawCircle(color = trackColor)
                } else {
                    var startAngle = -90f
                    categories.forEachIndexed { index, (_, rawValue) ->
                        val value = if (rawValue.isFinite()) rawValue.coerceAtLeast(0f) else 0f
                        val sweepAngle = (value / safeTotal) * 360f
                        val sliceColor = if (categoryColors.isNotEmpty()) {
                            categoryColors[index % categoryColors.size]
                        } else {
                            fallbackColor
                        }
                        if (sweepAngle > 0f) {
                            drawArc(
                                color = sliceColor,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true
                            )
                            startAngle += sweepAngle
                        }
                    }
                }
                
                // Draw center circle for donut chart
                drawCircle(
                    color = surfaceColor,
                    radius = size.minDimension / 4
                )
            }
            if (safeTotal <= 0f) {
                Text(
                    text = "0%",
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
        
        // Legend
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEachIndexed { index, (name, rawValue) ->
                val value = if (rawValue.isFinite()) rawValue.coerceIn(0f, 1f) else 0f
                val sliceColor = if (categoryColors.isNotEmpty()) {
                    categoryColors[index % categoryColors.size]
                } else {
                    fallbackColor
                }
                ChartLegendItem(
                    name = name,
                    value = value,
                    color = sliceColor
                )
            }
        }
    }
}

@Composable
private fun ChartLegendItem(
    name: String,
    value: Float,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            text = "$name (${(value * 100).toInt()}%)",
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurface
        )
    }
}

@Composable
fun WeeklyStudyCard(
    weeklyHours: List<Int>,
    weekDays: List<String>,
    totalHours: Int
) {
    val maxHours = maxOf(10, weeklyHours.maxOrNull() ?: 0)
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Weekly Study Pattern",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                weeklyHours.forEachIndexed { index, hours ->
                    val safeHours = hours.coerceAtLeast(0)
                    val barHeightDp = ((safeHours.toFloat() / maxHours.toFloat()) * 100f).coerceIn(2f, 100f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (safeHours > 0) {
                            Text(
                                text = "${safeHours}h",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(barHeightDp.dp)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(
                                    when {
                                        safeHours > 7 -> ThemeConfig.AppColors.study
                                        safeHours > 5 -> ThemeConfig.AppColors.practice
                                        safeHours > 0 -> ThemeConfig.AppColors.focus
                                        else -> colorScheme.surfaceVariant
                                    }
                                )
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = weekDays.getOrElse(index) { "" },
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurface
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Total: ${totalHours.coerceAtLeast(0)} hours this week",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.study,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
fun KeyMetricsCard(
    weeklyStudyHours: Int,
    totalTopicsCovered: Int,
    totalTopics: Int,
    streakDays: Int
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Key Metrics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricDisplay(
                    icon = Icons.Filled.Timer,
                    value = "$weeklyStudyHours",
                    unit = "hrs",
                    label = "Weekly Study",
                    color = ThemeConfig.AppColors.study,
                    modifier = Modifier.weight(1f)
                )
                
                MetricDisplay(
                    icon = Icons.Filled.Whatshot,
                    value = "$streakDays",
                    unit = "days",
                    label = "Current Streak",
                    color = ThemeConfig.AppColors.focus,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            MetricDisplay(
                icon = Icons.Filled.CheckCircle,
                value = "$totalTopicsCovered/$totalTopics",
                unit = "topics",
                label = "Topics Completed",
                color = ThemeConfig.AppColors.practice,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun MetricDisplay(
    icon: ImageVector,
    value: String,
    unit: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color
            )
            Text(
                text = "$value $unit",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun SubjectProgressCard(
    subjectProgress: Map<String, Float>
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Subject-wise Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (subjectProgress.isEmpty()) {
                Text(
                    text = "No subject progress recorded yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            } else {
                subjectProgress.forEach { (subject, rawProgress) ->
                    val safeProgress = if (rawProgress.isFinite()) rawProgress.coerceIn(0f, 1f) else 0f
                    val barColor = when {
                        subject.startsWith("GS") || subject.startsWith("General Studies") || subject.startsWith("Essay") || subject == "Governance" ->
                            ThemeConfig.AppColors.practice
                        subject.startsWith("Psychology") || subject.startsWith("Optional") ->
                            ThemeConfig.AppColors.focus
                        else -> ThemeConfig.AppColors.study
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = subject,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${(safeProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = barColor
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    SimpleProgressBar(
                        progress = safeProgress,
                        color = barColor
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun RecommendationsCard(
    subjectProgress: Map<String, Float>
) {
    val weakestSubjects = remember(subjectProgress) {
        subjectProgress.entries
            .sortedBy { if (it.value.isFinite()) it.value else 0f }
            .take(3)
            .map { it.key }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Recommendations",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (weakestSubjects.isNotEmpty()) {
                Text(
                    text = "Focus Areas:",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                weakestSubjects.forEach { subject ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PriorityHigh,
                            contentDescription = null,
                            tint = ThemeConfig.AppColors.important,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = subject,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = "Study Tips:",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = ThemeConfig.AppColors.reading.copy(alpha = 0.1f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    listOf(
                        "Increase focus on weaker subjects",
                        "Review completed topics regularly",
                        "Take practice tests for better retention"
                    ).forEach { tip ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = ThemeConfig.AppColors.reading,
                                modifier = Modifier.size(16.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}