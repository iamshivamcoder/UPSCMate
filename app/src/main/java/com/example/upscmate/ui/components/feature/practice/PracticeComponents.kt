package com.example.upscmate.ui.components.feature.practice

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.components.core.*
import com.example.upscmate.ui.components.cards.ThemedCard
import com.example.upscmate.ui.components.navigation.BackNavigationIcon
import com.example.upscmate.ui.components.navigation.TopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeTopBar(
    title: String,
    onNavigateUp: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopBar(
        title = title,
        navigationIcon = if (onNavigateUp != null) {
            { BackNavigationIcon(onClick = onNavigateUp, tint = ThemeConfig.AppColors.practice) }
        } else {
            {}
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = ThemeConfig.AppColors.practice
        )
    )
}

@Composable
fun PracticeCard(
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.practice,
    content: @Composable ColumnScope.() -> Unit
) {
    ThemedCard(
        modifier = modifier,
        color = color,
        content = content
    )
}

@Composable
fun QuestionOption(
    text: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onSelect,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) 
                ThemeConfig.AppColors.practice.copy(alpha = 0.1f)
            else 
                MaterialTheme.colorScheme.surface,
            contentColor = if (selected)
                ThemeConfig.AppColors.practice
            else
                MaterialTheme.colorScheme.onSurface
        ),
        border = ButtonDefaults.outlinedButtonBorder
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(8.dp)
        )
    }
}

@Composable
fun TimerDisplay(
    timeRemaining: Int, // in minutes
    modifier: Modifier = Modifier
) {
    Text(
        text = String.format(
            "%02d:%02d",
            timeRemaining / 60,
            timeRemaining % 60
        ),
        style = MaterialTheme.typography.headlineMedium,
        color = ThemeConfig.AppColors.important,
        modifier = modifier
    )
}

@Composable
fun ProgressDisplay(
    current: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            progress = { current.toFloat() / total },
            color = ThemeConfig.AppColors.practice,
            trackColor = ThemeConfig.AppColors.practice.copy(alpha = 0.2f)
        )
        Text(
            text = "Question $current of $total",
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.practice
        )
    }
}