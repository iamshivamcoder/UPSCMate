package com.example.upscmate.ui.components.layout

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.components.core.TitleText
import com.example.upscmate.ui.components.core.SubtitleText

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    SubtitleText(
        text = title,
        color = color,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun PageHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    TitleText(
        text = title,
        color = color,
        modifier = modifier.padding(vertical = 16.dp)
    )
}

@Composable
fun ContentSection(
    modifier: Modifier = Modifier,
    verticalSpacing: Int = 16,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing.dp)
    ) {
        content()
    }
}

@Composable
fun RowSection(
    modifier: Modifier = Modifier,
    horizontalSpacing: Int = 16,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing.dp)
    ) {
        content()
    }
}

@Composable
fun CardSection(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}