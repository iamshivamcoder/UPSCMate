package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * A card component displaying a statistic with an icon, value, and title
 *
 * @param title The label describing what this statistic represents
 * @param value The value of the statistic to display
 * @param icon The icon representing this statistic type
 * @param color The accent color for the card theme
 * @param modifier Optional modifier for the card
 */
@Composable
fun StatCard(
   title: String,
   value: String,
   icon: ImageVector,
   color: Color = ThemeConfig.AppColors.practice,
   modifier: Modifier = Modifier
) {
   Card(
       modifier = modifier,
       colors = CardDefaults.cardColors(
           containerColor = color.copy(alpha = 0.1f)
       )
   ) {
       Column(
           modifier = Modifier.padding(16.dp),
           horizontalAlignment = Alignment.CenterHorizontally
       ) {
           Icon(
               imageVector = icon,
               contentDescription = null,
               tint = color,
               modifier = Modifier.size(24.dp)
           )
           
           Text(
               text = value,
               style = MaterialTheme.typography.titleLarge,
               color = color,
               fontWeight = FontWeight.Bold
           )
           
           Text(
               text = title,
               style = MaterialTheme.typography.bodyMedium,
               color = color.copy(alpha = 0.7f),
               textAlign = TextAlign.Center
           )
       }
   }
}