package com.example.upscmate.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.auth.AuthContext
import com.example.upscmate.ui.auth.rememberAuthState
import com.example.upscmate.ui.components.common.buttons.PrimaryButton
import com.example.upscmate.ui.components.auth.AppLogo
import com.example.upscmate.ui.components.auth.AuthStatusBar
import com.example.upscmate.ui.components.auth.EmailTextField
import com.example.upscmate.ui.components.auth.PasswordTextField
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * A simple sign in screen that uses AuthContext directly
 */
@Composable
fun SignInScreen(
    authContext: AuthContext,
    onSignInSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    modifier: Modifier = Modifier
) {
    val authState by rememberAuthState(authContext)
    val scope = rememberCoroutineScope()
    
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val focusManager = LocalFocusManager.current
    
    // Check if already signed in
    if (authState.isLoggedIn && !authState.isLoading) {
        onSignInSuccess()
        return
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppLogo(modifier = Modifier.padding(vertical = 16.dp))
        
        Text(
            text = "Sign In with AuthContext",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Show AuthStatusBar
        AuthStatusBar(authContext = authContext)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        EmailTextField(
            value = email,
            onValueChange = { 
                email = it 
                errorMessage = null
            },
            enabled = !isLoading && !authState.isLoading
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        PasswordTextField(
            value = password,
            onValueChange = { 
                password = it 
                errorMessage = null
            },
            enabled = !isLoading && !authState.isLoading,
            onImeAction = {
                if (!isLoading && !authState.isLoading) {
                    scope.launch {
                        isLoading = true
                        try {
                            authContext.signInWithEmailAndPassword(email, password)
                                .onSuccess {
                                    errorMessage = null
                                    Timber.d("Sign in successful")
                                    onSignInSuccess()
                                }
                                .onFailure { error ->
                                    errorMessage = error.message ?: "Sign in failed"
                                    Timber.e(error, "Sign in failed")
                                }
                        } finally {
                            isLoading = false
                        }
                    }
                }
            }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        PrimaryButton(
            text = "Sign In",
            onClick = {
                focusManager.clearFocus()
                scope.launch {
                    isLoading = true
                    try {
                        authContext.signInWithEmailAndPassword(email, password)
                            .onSuccess {
                                errorMessage = null
                                Timber.d("Sign in successful")
                                onSignInSuccess()
                            }
                            .onFailure { error ->
                                errorMessage = error.message ?: "Sign in failed"
                                Timber.e(error, "Sign in failed")
                            }
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading && !authState.isLoading && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            color = ThemeConfig.AppColors.study
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (isLoading || authState.isLoading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        Text(
            text = "Forgot Password?",
            color = ThemeConfig.AppColors.focus,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onNavigateToForgotPassword
            )
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Don't have an account? Sign Up",
            color = ThemeConfig.AppColors.focus,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onNavigateToSignUp
            )
        )
    }
}