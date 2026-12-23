package com.example.upscmate.ui.screens.auth

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.viewmodel.auth.AuthUiEvent
import com.example.upscmate.ui.viewmodel.auth.AuthUiState
import com.example.upscmate.ui.viewmodel.auth.AuthViewModel

@Composable
fun AuthScreen(
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onSignedIn()
        }
    }

    if (uiState is AuthUiState.Success) {
        return
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier,
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 16 } },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(200)) + slideInHorizontally(tween(200)) { -it / 16 } },
        popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 16 } }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable(Screen.Register.route) {
            SignUpScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onNavigateToSignIn = {
                    viewModel.onEvent(AuthUiEvent.ClearError)
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Login.route) {
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onNavigateBack = {
                    viewModel.onEvent(AuthUiEvent.ClearError)
                    navController.popBackStack()
                },
                modifier = Modifier
            )
        }
    }
}