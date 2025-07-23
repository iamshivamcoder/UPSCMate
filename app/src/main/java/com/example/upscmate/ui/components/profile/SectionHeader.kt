package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.upscmate.ui.theme.AppSpacing

/**
 * A reusable section header component for profile screens.
 *
 * @param title The text displayed as the header.
 * @param color The color of the header text (default is primary color).
 * @param modifier Modifier for additional styling and layout adjustments.
 */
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
        textAlign = TextAlign.Start,
        modifier = modifier.padding(vertical = AppSpacing.small)
    )
}

@Preview(showBackground = true)
@Composable
fun SectionHeaderPreview() {
    SectionHeader(title = "Profile Section")
}
