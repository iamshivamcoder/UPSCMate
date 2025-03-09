package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.ThemeConfig

/**
* Consolidated profile components for the UPSCMate app
* 
* This file contains all UI components specific to the profile section
* including stat cards, badges, and other profile-specific UI elements.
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
           style = MaterialTheme.typography.bodySmall,
           color = color,
           modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
       )
   }
}

@Composable
fun SectionHeader(
   title: String,
   color: Color = MaterialTheme.colorScheme.primary,
   modifier: Modifier = Modifier
) {
   Text(
       text = title,
       style = MaterialTheme.typography.titleMedium.copy(
           fontWeight = FontWeight.Bold
       ),
       color = color,
       modifier = modifier.padding(vertical = AppSpacing.small)
   )
}

@Composable
fun ThemedCard(
   modifier: Modifier = Modifier,
   color: Color = MaterialTheme.colorScheme.surface,
   content: @Composable () -> Unit
) {
   Card(
       modifier = modifier,
       colors = CardDefaults.cardColors(
           containerColor = color
       )
   ) {
       content()
   }
}

/**
* UI components for tracking user mood and mental state
*/
@Composable
fun MoodSelector(
   selectedMood: Int,
   onMoodSelected: (Int) -> Unit,
   modifier: Modifier = Modifier
) {
   Row(
       modifier = modifier.fillMaxWidth(),
       horizontalArrangement = Arrangement.SpaceEvenly
   ) {
       // Mood levels from 1-5 (bad to excellent)
       for (mood in 1..5) {
           MoodButton(
               mood = mood,
               selected = mood == selectedMood,
               onClick = { onMoodSelected(mood) }
           )
       }
   }
}

@Composable
private fun MoodButton(
   mood: Int,
   selected: Boolean,
   onClick: () -> Unit
) {
   val color = when (mood) {
       1 -> MaterialTheme.colorScheme.error
       2 -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
       3 -> MaterialTheme.colorScheme.primary
       4 -> MaterialTheme.colorScheme.tertiary
       else -> ThemeConfig.AppColors.success
   }
   
   val backgroundColor = if (selected) {
       color.copy(alpha = 0.2f)
   } else {
       MaterialTheme.colorScheme.surface
   }
   
   Surface(
       modifier = Modifier.size(48.dp),
       shape = RoundedCornerShape(24.dp),
       color = backgroundColor,
       onClick = onClick
   ) {
       Box(
           contentAlignment = Alignment.Center
       ) {
           Text(
               text = when (mood) {
                   1 -> "😞"
                   2 -> "😐"
                   3 -> "🙂"
                   4 -> "😊"
                   else -> "😁"
               },
               style = MaterialTheme.typography.titleLarge
           )
       }
   }
}

@Composable
fun ProfileStatRow(
   label: String,
   value: String,
   icon: ImageVector,
   color: Color = MaterialTheme.colorScheme.primary,
   modifier: Modifier = Modifier
) {
   Row(
       modifier = modifier
           .fillMaxWidth()
           .padding(vertical = AppSpacing.small),
       verticalAlignment = Alignment.CenterVertically
   ) {
       Icon(
           imageVector = icon,
           contentDescription = null,
           tint = color,
           modifier = Modifier.size(24.dp)
       )
       
       Spacer(modifier = Modifier.width(AppSpacing.medium))
       
       Column(modifier = Modifier.weight(1f)) {
           Text(
               text = label,
               style = MaterialTheme.typography.bodySmall,
               color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
           )
           
           Text(
               text = value,
               style = MaterialTheme.typography.bodyLarge,
               color = MaterialTheme.colorScheme.onSurface
           )
       }
   }
}