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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.common.progress.SimpleProgressBar
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Card components for the syllabus UI
 */

@Composable
fun ProgressCard(
   title: String,
   progress: Float,
   modifier: Modifier = Modifier,
   color: Color = MaterialTheme.colorScheme.primary,
   onClick: (() -> Unit)? = null
) {
   val progressPercent = remember(progress) { (progress * 100).toInt() }
   
   Card(
       modifier = modifier
           .fillMaxWidth()
           .let { if (onClick != null) it.clickable(onClick = onClick) else it },
       colors = CardDefaults.cardColors(
           containerColor = MaterialTheme.colorScheme.surface
       )
   ) {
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
                   color = color
               )
           }
           
           LinearProgressIndicator(
               progress = { progress },
               modifier = Modifier.fillMaxWidth(),
               color = color,
               trackColor = color.copy(alpha = 0.1f)
           )
       }
   }
}

@Composable
fun ChapterProgressItem(
   title: String,
   progress: Float,
   onClick: () -> Unit,
   modifier: Modifier = Modifier
) {
   Card(
       onClick = onClick,
       modifier = modifier.fillMaxWidth(),
       colors = CardDefaults.cardColors(
           containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
       )
   ) {
       Column(
           modifier = Modifier.padding(AppSpacing.medium)
       ) {
           Text(
               text = title,
               style = MaterialTheme.typography.titleMedium,
               color = MaterialTheme.colorScheme.onSurface,
               fontWeight = FontWeight.SemiBold
           )
           
           Spacer(modifier = Modifier.height(AppSpacing.small))
           
           Row(
               verticalAlignment = Alignment.CenterVertically
           ) {
               SimpleProgressBar(
                   progress = progress,
                   progressColor = MaterialTheme.colorScheme.primary,
                   modifier = Modifier
                       .weight(1f)
                       .height(8.dp)
               )
               
               Spacer(modifier = Modifier.width(AppSpacing.medium))
               
               Text(
                   text = "${(progress * 100).toInt()}%",
                   style = MaterialTheme.typography.bodySmall,
                   color = MaterialTheme.colorScheme.primary,
                   fontWeight = FontWeight.Bold
               )
           }
       }
   }
}

@Composable
fun ActionItem(
   title: String,
   subtitle: String,
   icon: ImageVector,
   onClick: () -> Unit,
   color: Color = MaterialTheme.colorScheme.primary,
   modifier: Modifier = Modifier,
   showForwardIcon: Boolean = true,
   elevation: Dp = 0.dp
) {
   Card(
       modifier = modifier
           .fillMaxWidth()
           .clickable(onClick = onClick),
       colors = CardDefaults.cardColors(
           containerColor = color.copy(alpha = 0.1f)
       ),
       elevation = if (elevation > 0.dp) CardDefaults.cardElevation(defaultElevation = elevation) else CardDefaults.cardElevation()
   ) {
       Row(
           modifier = Modifier
               .padding(16.dp)
               .fillMaxWidth(),
           verticalAlignment = Alignment.CenterVertically
       ) {
           Icon(
               imageVector = icon,
               contentDescription = null,
               tint = color,
               modifier = Modifier.size(24.dp)
           )
           
           Spacer(modifier = Modifier.width(16.dp))
           
           Column(
               modifier = Modifier.weight(1f)
           ) {
               Text(
                   text = title,
                   style = MaterialTheme.typography.titleMedium,
                   color = MaterialTheme.colorScheme.onSurface
               )
               
               Text(
                   text = subtitle,
                   style = MaterialTheme.typography.bodyMedium,
                   color = MaterialTheme.colorScheme.onSurfaceVariant
               )
           }
           
           if (showForwardIcon) {
               Icon(
                   imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                   contentDescription = null,
                   tint = color,
                   modifier = Modifier.size(20.dp)
               )
           }
       }
   }
}

@Composable
fun SyllabusCard(
   title: String,
   subtitle: String,
   onClick: () -> Unit,
   modifier: Modifier = Modifier,
   progress: Float? = null
) {
   Card(
       modifier = modifier
           .fillMaxWidth()
           .clickable(onClick = onClick),
       colors = CardDefaults.cardColors(
           containerColor = ThemeConfig.AppColors.getSurfaceColor(0),
       )
   ) {
       Column(
           modifier = Modifier.padding(16.dp)
       ) {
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
           
           if (progress != null) {
               Spacer(modifier = Modifier.height(8.dp))
               LinearProgressIndicator(
                   progress = { progress },
                   modifier = Modifier.fillMaxWidth(),
                   color = ThemeConfig.AppColors.study,
                   trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f)
               )
           }
       }
   }
}

@Composable
fun SyllabusSection(
   title: String,
   content: @Composable () -> Unit,
   modifier: Modifier = Modifier
) {
   ElevatedCard(
       modifier = modifier.fillMaxWidth(),
       colors = CardDefaults.elevatedCardColors(
           containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
       )
   ) {
       Column(
           modifier = Modifier.padding(16.dp),
           verticalArrangement = Arrangement.spacedBy(8.dp)
       ) {
           Text(
               text = title,
               style = MaterialTheme.typography.titleLarge,
               color = ThemeConfig.AppColors.study
           )
           
           Spacer(modifier = Modifier.height(8.dp))
           content()
       }
   }
}