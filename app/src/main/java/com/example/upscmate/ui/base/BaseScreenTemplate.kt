package com.example.upscmate.ui.base

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.ErrorMessage
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.Accessibility
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.launch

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
fun <T> BaseScreenWithViewModel(
    title: String,
    navController: NavController,
    viewModel: BaseViewModel,
    uiState: UiState<T>,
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
    onError: @Composable (String) -> Unit = { message ->
        ErrorMessage(
            message = message,
            onRetry = { /* Handle retry */ }
        )
    },
    onLoading: @Composable () -> Unit = { LoadingIndicator() },
    content: @Composable (T) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Handle events
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
                is UiEvent.ShowError -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
                is UiEvent.NavigateBack -> {
                    navController.navigateUp()
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.semantics {
            contentDescription = "$title screen with ${when(uiState) {
                is UiState.Loading -> "loading"
                is UiState.Error -> "error"
                is UiState.Success -> "content"
            }} state"
        },
        topBar = {
            if (navigationIcon != null) {
                TopAppBar(
                    title = {
                        Text(
                            text = title,
                            modifier = Modifier.semantics {
                                contentDescription = "Screen title: $title"
                            }
                        )
                    },
                    navigationIcon = navigationIcon,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = ThemeConfig.AppColors.study
                    ),
                    actions = actions
                )
            }
        },
        snackbarHost = { 
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.semantics {
                    contentDescription = "Notification area"
                }
            ) 
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .semantics(mergeDescendants = true) {
                    contentDescription = when(uiState) {
                        is UiState.Success -> "$title screen content"
                        is UiState.Error -> "Error: ${uiState.message}"
                        is UiState.Loading -> "Loading $title content"
                    }
                }
        ) {
            when (uiState) {
                is UiState.Success -> content(uiState.data)
                is UiState.Error -> onError(uiState.message)
                is UiState.Loading -> onLoading()
            }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestScreen(
    title: String,
    navController: NavController,
    actions: @Composable (RowScope.() -> Unit)
) {
    // Template screen for testing purposes
    Scaffold(
        topBar = {
            ScreenTopBar(
                title = title,
                navController = navController,
                actions = actions
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Text("Test Screen: $title")
        }
    }
}