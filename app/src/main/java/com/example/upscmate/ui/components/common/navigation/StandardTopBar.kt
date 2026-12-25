package com.example.upscmate.ui.components.common.navigation

import android.annotation.SuppressLint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Reusable centered top app bar with optional search, filter, and overflow actions.
 */
@Composable
fun StandardTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: () -> Unit,
    onSearchClick: (() -> Unit)? = null,
    onFilterClick: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = ThemeConfig.AppColors.focus,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    CenteredAppBar(
        title = title,
        subtitle = subtitle,
        navigationIcon = {
            BackButton(
                onClick = onBackClick,
                tint = contentColor
            )
        },
        actions = {
            if (onSearchClick != null) {
                ActionButton(
                    icon = Icons.Outlined.Search,
                    contentDescription = "Search",
                    onClick = onSearchClick,
                    tint = contentColor
                )
            }
            if (onFilterClick != null) {
                ActionButton(
                    icon = Icons.Outlined.FilterList,
                    contentDescription = "Filter",
                    onClick = onFilterClick,
                    tint = contentColor
                )
            }
            if (onMoreClick != null) {
                ActionButton(
                    icon = Icons.Default.MoreVert,
                    contentDescription = "More options",
                    onClick = onMoreClick,
                    tint = contentColor
                )
            }
        },
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        modifier = modifier
    )
}
