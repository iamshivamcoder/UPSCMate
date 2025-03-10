package com.example.upscmate.ui.components.syllabus.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.AppSpacing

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