package com.example.upscmate.ui.components.syllabus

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Card components for the syllabus UI
 */

@Composable
fun SyllabusCard(
    title: String,
    subtitle: String,
    progress: Float,
    onClick: (() -> Unit)
) {
    val safeProgress = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = ThemeConfig.AppColors.getSurfaceColor(0))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.study
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { safeProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.study,
                    trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                )

                Text(
                    text = "${(safeProgress * 100).toInt()}% completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeConfig.AppColors.study,
                    modifier = Modifier.align(Alignment.End)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = ThemeConfig.AppColors.study,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ProgressCard(
   title: String,
   progress: Float,
   modifier: Modifier = Modifier,
   color: Color = MaterialTheme.colorScheme.primary,
   onClick: (() -> Unit)? = null,
   isElevated: Boolean = false
) {
   val cardModifier = modifier.fillMaxWidth().let { if (onClick != null) it.clickable(onClick = onClick) else it }

   if (isElevated) {
       ElevatedCard(modifier = cardModifier) {
           ProgressCardContent(title, progress, color)
       }
   } else {
       Card(modifier = cardModifier) {
           ProgressCardContent(title, progress, color)
       }
   }
}


@Composable
 fun ProgressCardContent(title: String, progress: Float, color: Color) {
    val safeProgress = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    val progressPercent = remember(safeProgress) { (safeProgress * 100).toInt() }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }

        LinearProgressIndicator(
            progress = { safeProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun InfoCard(
   title: String,
   subtitle: String,
   modifier: Modifier = Modifier,
   icon: ImageVector? = null,
   onClick: (() -> Unit)? = null,
   progress: Float? = null,
   showForwardIcon: Boolean = true
) {
    Card(
        modifier = modifier.fillMaxWidth().let { if (onClick != null) it.clickable(onClick = onClick) else it },
        colors = CardDefaults.cardColors(containerColor = ThemeConfig.AppColors.getSurfaceColor(0))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.study,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.study
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                progress?.let {
                    val safeProgress = if (it.isFinite()) it.coerceIn(0f, 1f) else 0f
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { safeProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = ThemeConfig.AppColors.study,
                        trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                    )
                    Text(
                        text = "${(safeProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = ThemeConfig.AppColors.study,
                        modifier = Modifier.align(Alignment.End).padding(top = 2.dp)
                    )
                }
            }

            if (showForwardIcon && onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.study,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}


@Composable
fun SyllabusSection(
   title: String,
   modifier: Modifier = Modifier,
   content: @Composable () -> Unit
) {
   ElevatedCard(
       modifier = modifier.fillMaxWidth(),
       colors = CardDefaults.elevatedCardColors(
           containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
       )
   ) {
       Column(
           modifier = Modifier.padding(16.dp),
           verticalArrangement = Arrangement.spacedBy(AppSpacing.medium)
       ) {
           Text(
               text = title,
               style = MaterialTheme.typography.titleLarge,
               color = ThemeConfig.AppColors.study
           )
           
           content()
       }
   }
}