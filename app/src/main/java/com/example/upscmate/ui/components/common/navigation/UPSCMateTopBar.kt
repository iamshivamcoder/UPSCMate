package com.example.upscmate.ui.components.common.navigation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Unified TopAppBar component for the entire app
 * Eliminates duplicate TopAppBar implementations across 45+ screens
 * 
 * Usage:
 * ```kotlin
 * UPSCMateTopBar(
 *     title = "My Screen",
 *     onBackClick = { navController.navigateUp() },
 *     accentColor = ThemeConfig.AppColors.study
 * )
 * ```
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UPSCMateTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    accentColor: Color = ThemeConfig.AppColors.focus,
    showBackButton: Boolean = onBackClick != null,
    backIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    backContentDescription: String = "Back",
    containerColor: Color = MaterialTheme.colorScheme.surface,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                color = accentColor,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        },
        navigationIcon = {
            if (showBackButton && onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = backIcon,
                        contentDescription = backContentDescription,
                        tint = accentColor
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = accentColor

        )
    )
}

/**
 * TopAppBar variant with transparent background
 * Useful for screens with custom backgrounds
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UPSCMateTransparentTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    accentColor: Color = ThemeConfig.AppColors.focus,
    actions: @Composable RowScope.() -> Unit = {}
) {
    UPSCMateTopBar(
        title = title,
        onBackClick = onBackClick,
        accentColor = accentColor,
        containerColor = Color.Transparent,
        actions = actions
    )
}

/**
 * TopAppBar variant for Study screens
 */
@Composable
fun StudyTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    UPSCMateTopBar(
        title = title,
        onBackClick = onBackClick,
        accentColor = ThemeConfig.AppColors.study,
        actions = actions
    )
}

/**
 * TopAppBar variant for Practice screens
 */
@Composable
fun PracticeTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    UPSCMateTopBar(
        title = title,
        onBackClick = onBackClick,
        accentColor = ThemeConfig.AppColors.practice,
        actions = actions
    )
}

/**
 * TopAppBar variant for Profile screens
 */
@Composable
fun ProfileTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    UPSCMateTopBar(
        title = title,
        onBackClick = onBackClick,
        accentColor = ThemeConfig.AppColors.important,
        actions = actions
    )
}

/**
 * TopAppBar variant for Syllabus screens
 */
@Composable
fun SyllabusTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    UPSCMateTopBar(
        title = title,
        onBackClick = onBackClick,
        accentColor = ThemeConfig.AppColors.focus,
        actions = actions
    )
}

/**
 * TopAppBar variant for Analysis/Stats screens
 */
@Composable
fun AnalysisTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    UPSCMateTopBar(
        title = title,
        onBackClick = onBackClick,
        accentColor = ThemeConfig.AppColors.analysis,
        actions = actions
    )
}
