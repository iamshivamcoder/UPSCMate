package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * A small badge-style component for displaying status information
 *
 * @param text The text to display within the badge
 * @param color The primary color for the badge theme
 * @param modifier Optional modifier for customizing the badge
 */
@Composable
fun StatusBadge(
   text: String,
   color: Color = ThemeConfig.AppColors.success,
   modifier: Modifier = Modifier
) {
   Surface(
       modifier = modifier,
       shape = RoundedCornerShape(16.dp),
       color = color.copy(alpha = 0.1f)
   ) {
       Text(
           text = text,
           style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
           color = color,
           modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
       )
   }
}