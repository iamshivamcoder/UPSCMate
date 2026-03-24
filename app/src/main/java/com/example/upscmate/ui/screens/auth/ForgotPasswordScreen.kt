package com.example.upscmate.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.common.buttons.PrimaryButton
import com.example.upscmate.ui.components.auth.AppLogo
import com.example.upscmate.ui.components.auth.EmailTextField
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.auth.AuthUiEvent
import com.example.upscmate.ui.viewmodel.auth.AuthUiState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun ForgotPasswordScreen(
    uiState: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    
    var isResetEmailSent by remember { mutableStateOf(false) }
    
    val focusManager = LocalFocusManager.current
    
    fun validateEmail(email: String): Boolean {
        if (email.isBlank()) {
            return false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return false
        }
        return true
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppLogo(
            modifier = Modifier.size(120.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Reset Password",
            style = MaterialTheme.typography.headlineMedium,
            color = ThemeConfig.AppColors.study,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Enter your email to receive a password reset link",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isResetEmailSent) {
                    Text(
                        text = "Password reset email sent! Please check your inbox.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ThemeConfig.AppColors.success,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    EmailTextField(
                        value = email,
                        onValueChange = { 
                            email = it
                            emailError = null
                            if (uiState is AuthUiState.Error) {
                                onEvent(AuthUiEvent.ClearError)
                            }
                        },
                        errorMessage = emailError,
                        enabled = uiState !is AuthUiState.Loading,
                        onImeAction = { 
                            focusManager.clearFocus()
                            if (validateEmail(email)) {
                                onEvent(AuthUiEvent.ForgotPassword(email))
                                isResetEmailSent = true
                            } else {
                                emailError = if (email.isBlank()) "Email is required" else "Enter a valid email address"
                            }
                        }
                    )
                    
                    AnimatedVisibility(visible = uiState is AuthUiState.Error) {
                        Text(
                            text = if (uiState is AuthUiState.Error) uiState.message else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    PrimaryButton(
                        text = "Send Reset Link",
                        onClick = {
                            if (validateEmail(email)) {
                                focusManager.clearFocus()
                                onEvent(AuthUiEvent.ForgotPassword(email))
                                isResetEmailSent = true
                            } else {
                                emailError = if (email.isBlank()) "Email is required" else "Enter a valid email address"
                            }
                        },
                        enabled = uiState !is AuthUiState.Loading && email.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        color = ThemeConfig.AppColors.study
                    )
                    
                    if (uiState is AuthUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(8.dp),
                            color = ThemeConfig.AppColors.study
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        ClickableText(
            text = buildAnnotatedString {
                append("Back to ")
                withStyle(style = SpanStyle(color = ThemeConfig.AppColors.study)) {
                    append("Sign In")
                }
            },
            onClick = { onNavigateBack() },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}