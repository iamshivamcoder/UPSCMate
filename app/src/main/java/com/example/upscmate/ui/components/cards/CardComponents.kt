package com.example.upscmate.ui.components.cards

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.components.core.*

@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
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

@Composable
fun IconTitleCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.practice,
    content: @Composable ColumnScope.() -> Unit
) {
    ThemedCard(
        modifier = modifier,
        color = color
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SubtitleText(
                text = title,
                color = color
            )
            MediumIcon(
                icon = icon,
                contentDescription = null,
                tint = color
            )
        }
        content()
    }
}

@Composable
fun FeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.practice
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MediumIcon(
                icon = icon,
                contentDescription = null,
                tint = color
            )
            Column {
                TitleText(
                    text = title,
                    color = color
                )
                BodyText(
                    text = description,
                    color = color.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun StatCard(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.practice
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            MediumIcon(
                icon = icon,
                contentDescription = null,
                tint = color
            )
            TitleText(
                text = value,
                color = color
            )
            CaptionText(
                text = label,
                color = color.copy(alpha = 0.7f)
            )
        }
    }
}