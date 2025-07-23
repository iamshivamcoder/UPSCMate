package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A themed card component for consistent styling across profile screens
 *
 * @param modifier Optional modifier for customizing the card
 * @param color Background color of the card
 * @param elevation Card elevation, used to cast a shadow
 * @param shape The shape of the card's corners
 * @param content The content to display within the card
 */
@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    elevation: androidx.compose.material3.CardElevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    shape: CornerBasedShape = MaterialTheme.shapes.medium,
    content: @Composable (() -> Unit)
) {
   Card(
       modifier = modifier,
       colors = CardDefaults.cardColors(
           containerColor = color
       ),
       elevation = elevation,
       shape = shape
   ) {
       content()
   }
}

