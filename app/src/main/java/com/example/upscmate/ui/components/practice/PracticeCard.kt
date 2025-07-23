package com.example.upscmate.ui.components.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.ThemeConfig

/**
* Simple content container card for practice content
* This is for backward compatibility with older code that used PracticeCard as a container
*/
@Composable
fun PracticeCard(
   color: Color,
   modifier: Modifier = Modifier,
   content: @Composable () -> Unit
) {
   Card(
       modifier = modifier.fillMaxWidth(),
       colors = CardDefaults.cardColors(
           containerColor = MaterialTheme.colorScheme.surface,
       ),
       border = BorderStroke(1.dp, color.copy(alpha = 0.2f)),
       shape = RoundedCornerShape(12.dp)
   ) {
       content()
   }
}

/**
 * Card component for displaying practice sessions or sets
 */

@Composable
fun PracticeCard(
    title: String,
    subjectArea: String,
    description: String? = null,
    questionsCount: Int,
    difficulty: String? = null,
    completionProgress: Float = 0f,
    estimatedMinutes: Int? = null,
    rating: Float? = null,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(AppSpacing.medium)) {
            // Header with title and optional badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Subject area
                    Text(
                        text = subjectArea,
                        style = MaterialTheme.typography.labelMedium,
                        color = ThemeConfig.AppColors.practice.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Title
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                if (badgeText != null) {
                    Surface(
                        color = ThemeConfig.AppColors.practice.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = ThemeConfig.AppColors.practice,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Navigate",
                    tint = ThemeConfig.AppColors.practice,
                    modifier = Modifier
                        .padding(start = AppSpacing.small)
                        .size(20.dp)
                )
            }
            
            // Optional description
            if (description != null) {
                Spacer(modifier = Modifier.height(AppSpacing.small))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            // Divider
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            )
            
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            // Bottom section with stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Questions count
                PracticeCardStat(
                    value = "$questionsCount questions",
                    icon = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                // Optional difficulty
                if (difficulty != null) {
                    Spacer(modifier = Modifier.width(AppSpacing.medium))
                    val difficultyColor = when (difficulty.lowercase()) {
                        "easy" -> ThemeConfig.AppColors.success
                        "medium" -> ThemeConfig.AppColors.warning
                        "hard" -> ThemeConfig.AppColors.error
                        else -> MaterialTheme.colorScheme.primary
                    }
                    PracticeCardStat(
                        value = difficulty,
                        icon = null,
                        tint = difficultyColor
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Optional estimated time
                if (estimatedMinutes != null) {
                    PracticeCardStat(
                        value = "$estimatedMinutes min",
                        icon = Icons.Outlined.Schedule,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    
                    Spacer(modifier = Modifier.width(AppSpacing.medium))
                }
                
                // Optional rating
                if (rating != null) {
                    val icon = if (rating >= 4.0) Icons.Filled.Star else Icons.Outlined.Star
                    PracticeCardStat(
                        value = rating.toString(),
                        icon = icon,
                        tint = if (rating >= 4.0) ThemeConfig.AppColors.warning else 
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            
            // Progress bar if there's some progress
            if (completionProgress > 0f) {
                Spacer(modifier = Modifier.height(AppSpacing.medium))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                ) {
                    LinearProgressIndicator(
                        progress = { completionProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        color = ThemeConfig.AppColors.practice,
                        strokeCap = StrokeCap.Round
                    )
                    
                    Text(
                        text = "${(completionProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = ThemeConfig.AppColors.practice
                    )
                    
                    val completionIcon = if (completionProgress >= 1.0f) {
                        Icons.Filled.CheckCircle
                    } else {
                        Icons.Outlined.CheckCircle
                    }
                    
                    Icon(
                        imageVector = completionIcon,
                        contentDescription = null,
                        tint = if (completionProgress >= 1.0f) 
                            ThemeConfig.AppColors.success 
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact version of the Practice Card for smaller spaces
 */
@Composable
fun PracticeCardCompact(
    title: String,
    questionsCount: Int,
    completionProgress: Float = 0f,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(AppSpacing.small)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "$questionsCount questions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                if (badgeText != null) {
                    Badge(
                        containerColor = ThemeConfig.AppColors.practice.copy(alpha = 0.1f),
                        contentColor = ThemeConfig.AppColors.practice,
                    ) {
                        Text(text = badgeText)
                    }
                }
            }
            
            // Progress bar
            if (completionProgress > 0f) {
                Spacer(modifier = Modifier.height(8.dp))
                
                LinearProgressIndicator(
                    progress = { completionProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    color = ThemeConfig.AppColors.practice
                )
            }
        }
    }
}

/**
 * Helper component for displaying a statistic in the Practice Card
 */
@Composable
private fun PracticeCardStat(
    value: String,
    icon: ImageVector?,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = tint
        )
    }
}