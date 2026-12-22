package com.example.upscmate.ui.base

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.navigation.NavController
import com.example.upscmate.ui.components.Accessibility
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseScreen(
    title: String,
    navController: NavController,
    modifier: Modifier = Modifier,
    canNavigateBack: Boolean = true,
    navigationIcon: (@Composable () -> Unit)? = if (canNavigateBack) {
        {
            IconButton(
                onClick = { navController.navigateUp() },
                modifier = Modifier.semantics {
                    contentDescription = Accessibility.Navigation.backButton(title)
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null // contentDescription already set on the button
                )
            }
        }
    } else null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier.semantics {
            contentDescription = "$title screen"
        },
        topBar = {
            (if (canNavigateBack) navigationIcon else null)?.let {
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            modifier = Modifier.semantics {
                                contentDescription = "Screen title: $title"
                            }
                        )
                    },
                    navigationIcon = it,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = ThemeConfig.AppColors.study
                    ),
                    actions = actions
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics(mergeDescendants = true) {
                    contentDescription = "$title screen content"
                }
        ) {
            content(paddingValues)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenTopBar(
    title: String,
    navController: NavController,
    actions: @Composable (RowScope.() -> Unit)
) {
    TopAppBar(
        title = { Text(text = title) },
        navigationIcon = {
            IconButton(onClick = { navController.navigateUp() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back"
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = ThemeConfig.AppColors.study
        )
    )
}