package com.example.upscmate.ui.screens.auth

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.upscmate.ui.auth.AuthContext
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.viewmodel.auth.AuthUiEvent
import com.example.upscmate.ui.viewmodel.auth.AuthUiState
import com.example.upscmate.ui.viewmodel.auth.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AuthScreen(
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val context = LocalContext.current
    val firebaseAuth = remember { FirebaseAuth.getInstance() }
    val authContext = remember { AuthContext(context, firebaseAuth) }

    if (uiState is AuthUiState.Success) {
        onSignedIn()
        return
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                navController = navController,
                authContext = authContext,
                viewModel = viewModel
            )
        }
        
        composable(Screen.Register.route) {
            SignUpScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onNavigateToSignIn = { navController.navigate(Screen.Login.route) },
                modifier = Modifier
            )
        }
        
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                uiState = uiState,
                onEvent = viewModel::onEvent,
                onNavigateBack = { navController.navigateUp() },
                modifier = Modifier
            )
        }
    }
}