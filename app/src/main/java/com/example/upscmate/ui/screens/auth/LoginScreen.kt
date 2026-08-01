
package com.example.upscmate.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.BuildConfig
import com.example.upscmate.ui.auth.AuthContext
import com.example.upscmate.ui.auth.rememberAuthState
import com.example.upscmate.ui.components.auth.AppLogo
import com.example.upscmate.ui.components.auth.AuthStatusBar
import com.example.upscmate.ui.components.auth.EmailTextField
import com.example.upscmate.ui.components.auth.PasswordTextField
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.auth.AuthUiEvent
import com.example.upscmate.ui.viewmodel.auth.AuthUiState
import com.example.upscmate.ui.viewmodel.auth.AuthViewModel
import kotlinx.coroutines.launch
import timber.log.Timber
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel(),
    authContext: AuthContext
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    rememberAuthState(authContext)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    // Check if user is already logged in
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            // Navigate to main screen
            navController.navigate(Screen.Study.route) {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    // Validate login inputs
    fun validateInputs(): Boolean {
        var isValid = true
        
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
        }

        return isValid
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App logo
            AppLogo(
                modifier = Modifier
                    .size(100.dp)
                    .padding(bottom = 16.dp)
            )

            // App name
            Text(
                text = "UPSC MATE",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.focus
            )

            Spacer(modifier = Modifier.height(8.dp))

            // App description
            Text(
                text = "Your UPSC Preparation Partner",
                fontSize = 16.sp,
                color = ThemeConfig.AppColors.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Display auth status
            AuthStatusBar(
                authContext = authContext,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Error message
            if (uiState is AuthUiState.Error) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = (uiState as AuthUiState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Email field
            EmailTextField(
                value = email,
                onValueChange = { 
                    email = it
                    emailError = null
                    if (uiState is AuthUiState.Error) {
                        viewModel.onEvent(AuthUiEvent.ClearError)
                    }
                },
                errorMessage = emailError,
                enabled = uiState !is AuthUiState.Loading
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password field
            PasswordTextField(
                value = password,
                onValueChange = { 
                    password = it
                    passwordError = null
                    if (uiState is AuthUiState.Error) {
                        viewModel.onEvent(AuthUiEvent.ClearError)
                    }
                },
                errorMessage = passwordError,
                enabled = uiState !is AuthUiState.Loading,
                onImeAction = {
                    if (validateInputs()) {
                        focusManager.clearFocus()
                        viewModel.onEvent(AuthUiEvent.SignIn(email, password))
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Forgot password link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { navController.navigate(Screen.ForgotPassword.route) }) {
                    Text(
                        text = "Forgot Password?",
                        color = ThemeConfig.AppColors.focus,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Login Button
            Button(
                onClick = {
                    if (validateInputs()) {
                        focusManager.clearFocus()
                        viewModel.onEvent(AuthUiEvent.SignIn(email, password))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp, max = 56.dp)
                    .padding(vertical = 8.dp),
                enabled = uiState !is AuthUiState.Loading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.focus,
                    contentColor = Color.White
                )
            ) {
                if (uiState is AuthUiState.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Login", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Register Link
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Don't have an account?")
                TextButton(onClick = { navController.navigate(Screen.Register.route) }) {
                    Text(
                        "Register",
                        color = ThemeConfig.AppColors.focus,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // DEBUG ONLY: Offline Testing Mode Button
            if (BuildConfig.DEBUG) {
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = { 
                        Timber.d("Enabling offline testing mode")
                        viewModel.onEvent(AuthUiEvent.EnableOfflineMode) 
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp, max = 56.dp)
                        .padding(vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Gray,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Offline Testing Mode", fontSize = 16.sp)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "For development testing only",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (uiState is AuthUiState.Loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        }
    }
}