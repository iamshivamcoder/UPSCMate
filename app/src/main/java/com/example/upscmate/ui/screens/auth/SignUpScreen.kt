package com.example.upscmate.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.PrimaryButton
import com.example.upscmate.ui.components.auth.AppLogo
import com.example.upscmate.ui.components.auth.EmailTextField
import com.example.upscmate.ui.components.auth.NameTextField
import com.example.upscmate.ui.components.auth.PasswordTextField
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.auth.AuthUiEvent
import com.example.upscmate.ui.viewmodel.auth.AuthUiState

@Composable
fun SignUpScreen(
    uiState: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit,
    onNavigateToSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    
    val focusManager = LocalFocusManager.current
    
    fun validateInputs(): Boolean {
        var isValid = true
        
        if (name.isBlank()) {
            nameError = "Name is required"
            isValid = false
        }
        
        if (email.isBlank()) {
            emailError = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Enter a valid email address"
            isValid = false
        }
        
        if (password.isBlank()) {
            passwordError = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            passwordError = "Password must be at least 6 characters"
            isValid = false
        }
        
        return isValid
    }
    
    fun onSignUp() {
        if (validateInputs()) {
            focusManager.clearFocus()
            onEvent(AuthUiEvent.SignUp(name, email, password))
        }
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
            text = "Create an Account",
            style = MaterialTheme.typography.headlineMedium,
            color = ThemeConfig.AppColors.study,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Join UPSCMate and start your preparation journey",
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
                NameTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        nameError = null
                        if (uiState is AuthUiState.Error) {
                            onEvent(AuthUiEvent.ClearError)
                        }
                    },
                    errorMessage = nameError,
                    enabled = uiState !is AuthUiState.Loading,
                    onImeAction = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                )
                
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
                    onImeAction = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                )
                
                PasswordTextField(
                    value = password,
                    onValueChange = { 
                        password = it
                        passwordError = null
                        if (uiState is AuthUiState.Error) {
                            onEvent(AuthUiEvent.ClearError)
                        }
                    },
                    errorMessage = passwordError,
                    enabled = uiState !is AuthUiState.Loading,
                    onImeAction = { 
                        focusManager.clearFocus()
                        onSignUp()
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
                    text = "Sign Up",
                    onClick = { onSignUp() },
                    enabled = uiState !is AuthUiState.Loading && name.isNotBlank() && 
                              email.isNotBlank() && password.isNotBlank(),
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
        
        Spacer(modifier = Modifier.height(24.dp))
        
        ClickableText(
            text = buildAnnotatedString {
                append("Already have an account? ")
                withStyle(style = SpanStyle(color = ThemeConfig.AppColors.study)) {
                    append("Sign In")
                }
            },
            onClick = { onNavigateToSignIn() },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}