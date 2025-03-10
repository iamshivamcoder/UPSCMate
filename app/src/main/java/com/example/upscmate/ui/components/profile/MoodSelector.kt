package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * A mood selection component that lets users record their emotional state
 *
 * @param selectedMood The currently selected mood level (1-5)
 * @param onMoodSelected Callback when a mood is selected
 * @param modifier Optional modifier for customizing the component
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

/**
 * A single mood button used within the MoodSelector
 */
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