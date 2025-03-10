package com.example.upscmate.ui.components.profile

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * A themed card component for consistent styling across profile screens
 *
 * @param modifier Optional modifier for customizing the card
 * @param color Background color of the card
 * @param content The content to display within the card
 */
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