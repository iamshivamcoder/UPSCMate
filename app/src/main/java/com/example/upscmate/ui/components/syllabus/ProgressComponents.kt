package com.example.upscmate.ui.components.syllabus

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.BackwardCompatColors
import com.example.upscmate.ui.theme.ThemeConfig
import kotlin.math.roundToInt

/**
 * Common progress tracking UI components for reuse across different syllabus sections
 */

@Composable
fun CircularProgressWithLabel(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
    size: Float = 54f,
    strokeWidth: Float = 4f
) {
    val progressColor = getProgressColor(progress)
    val progressText = "${(progress * 100).toInt()}%"

    Box(
        modifier = modifier
            .size(size.dp)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth(),
            color = progressColor,
            trackColor = progressColor.copy(alpha = 0.1f),
            strokeWidth = strokeWidth.dp
        )
        
        Text(
            text = progressText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold
            ),
            color = progressColor,
            modifier = Modifier.padding(2.dp)
        )
    }
}

@Composable
fun ProgressOption(
    progress: Float,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = getProgressColor(progress)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) color.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = if (isSelected) 1f else 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) color else MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = "${(progress * 100).toInt()}% Complete",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    
    Divider(
        modifier = Modifier.padding(horizontal = 8.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    )
}

/**
 * Helper function to get the appropriate color for a given progress level
 */
fun getProgressColor(progress: Float) = when {
    progress >= 1f -> BackwardCompatColors.completed
    progress >= 0.75f -> BackwardCompatColors.good
    progress >= 0.5f -> BackwardCompatColors.half_way
    progress >= 0.25f -> BackwardCompatColors.in_progress
    else -> BackwardCompatColors.not_started
}

@Composable
fun ProgressBarRow(
    progress: Float,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    showPercentage: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        SimpleProgressBar(
            progress = progress,
            progressColor = progressColor,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
        )

        if (showPercentage) {
            Spacer(modifier = Modifier.width(AppSpacing.medium))

            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = progressColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Progress visualization components for syllabus tracking
 */

@Composable
fun SimpleProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Int = 8,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier
            .height(height.dp)
            .clip(RoundedCornerShape(height / 2))
            .background(backgroundColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .clip(RoundedCornerShape(height / 2))
                .background(progressColor)
        )
    }
}

@Composable
fun SimpleProgressBar(
    title: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
   val progressPercent = remember(progress) { (progress * 100).toInt() }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = color
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                color,
                                color.copy(alpha = 0.8f),
                                color.copy(alpha = 0.9f),
                                color
                            ),
                            startX = 0f,
                            endX = 300f
                        )
                    )
            )
        }
    }
}

@Composable
private fun ProgressMetricItem(
    label: String,
    progress: Float,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(56.dp),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(8.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${(progress * 100).roundToInt()}%",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = color,
            textAlign = TextAlign.End,
            modifier = Modifier.width(36.dp)
        )
    }
}

/**
 * An enhanced version of the OverallProgressCard with more visual information
 * and a better breakdown of progress metrics.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverallProgressCard(
    prelimsProgress: Float, // 0.0f to 1.0f
    mainsProgress: Float,   // 0.0f to 1.0f
    optionalProgress: Float, // 0.0f to 1.0f
    modifier: Modifier = Modifier,
    completedTopics: Int = 0,
    totalTopics: Int = 100,
    onViewDetailsClick: () -> Unit = {}
) {
    // Calculate overall progress
    val overallProgress = (prelimsProgress + mainsProgress + optionalProgress) / 3f

    // Animate progress values for a smoother visual experience
    val animatedOverallProgress by animateFloatAsState(
        targetValue = overallProgress,
        label = "OverallProgress"
    )

    val animatedPrelimsProgress by animateFloatAsState(
        targetValue = prelimsProgress,
        label = "PrelimsProgress"
    )

    val animatedMainsProgress by animateFloatAsState(
        targetValue = mainsProgress,
        label = "MainsProgress"
    )

    val animatedOptionalProgress by animateFloatAsState(
        targetValue = optionalProgress,
        label = "OptionalProgress"
    )

    // Create a gradient background for the card
    val gradientBackground = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onViewDetailsClick),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradientBackground)
                .padding(16.dp)
        ) {
            Column {
                // Card Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Title section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = null,
                            tint = ThemeConfig.AppColors.study
                        )
                        Text(
                            text = "UPSC Preparation Status",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Progress percentage chip
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = ThemeConfig.AppColors.study,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${(animatedOverallProgress * 100).roundToInt()}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ThemeConfig.AppColors.study
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Progress overview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Circular progress indicator
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Background track
                        CircularProgressIndicator(
                            progress = 1f,
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 12.dp
                        )

                        // Progress indicator
                        CircularProgressIndicator(
                            progress = { animatedOverallProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = ThemeConfig.AppColors.study,
                            strokeWidth = 12.dp
                        )

                        // Center content
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${(animatedOverallProgress * 100).roundToInt()}%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = ThemeConfig.AppColors.study
                            )

                            Text(
                                text = "Complete",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Stats and breakdown
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        // Topics completion stats
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = ThemeConfig.AppColors.study,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Topics Covered",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Text(
                                    text = "$completedTopics/$totalTopics",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Individual exam type progress
                        ProgressMetricItem(
                            label = "Prelims",
                            progress = animatedPrelimsProgress,
                            color = ThemeConfig.AppColors.study
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ProgressMetricItem(
                            label = "Mains",
                            progress = animatedMainsProgress,
                            color = ThemeConfig.AppColors.practice
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ProgressMetricItem(
                            label = "Optional",
                            progress = animatedOptionalProgress,
                            color = ThemeConfig.AppColors.focus
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // View details button
                OutlinedButton(
                    onClick = onViewDetailsClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ThemeConfig.AppColors.study
                    ),
                    border = BorderStroke(1.dp, ThemeConfig.AppColors.study.copy(alpha = 0.3f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "View Full Progress Breakdown")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}