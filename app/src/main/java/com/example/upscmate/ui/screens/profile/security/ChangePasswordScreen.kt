package com.example.upscmate.ui.screens.profile.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.common.SecurityEvent
import com.example.upscmate.ui.viewmodel.common.SecurityUiState
import com.example.upscmate.ui.viewmodel.common.SecurityViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(
    navController: NavController,
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Form state
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    
    // Form validation
    var currentPasswordError by remember { mutableStateOf<String?>(null) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    
    // Handle UI state changes
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(uiState) {
        when (uiState) {
            is SecurityUiState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar((uiState as SecurityUiState.Error).message)
                }
                viewModel.onEvent(SecurityEvent.ClearState)
            }
            is SecurityUiState.Success -> {
                scope.launch {
                    snackbarHostState.showSnackbar((uiState as SecurityUiState.Success).message)
                }
                // Return to previous screen after success
                delay(1000)
                navController.navigateUp()
                viewModel.onEvent(SecurityEvent.ClearState)
            }
            else -> { /* No action needed */ }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Change Password",
                        color = ThemeConfig.AppColors.important,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.important
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                )
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Description
                Text(
                    text = "Update your account password. You'll need to provide your current password for verification.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ThemeConfig.AppColors.textSecondary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Current Password
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { 
                        currentPassword = it
                        currentPasswordError = null 
                    },
                    label = { Text("Current Password") },
                    placeholder = { Text("Enter current password") },
                    singleLine = true,
                    isError = currentPasswordError != null,
                    supportingText = {
                        if (currentPasswordError != null) {
                            Text(
                                text = currentPasswordError ?: "",
                                text = requireNotNull(currentPasswordError),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    visualTransformation = if (currentPasswordVisible) VisualTransformation.None 
                                         else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { currentPasswordVisible = !currentPasswordVisible }) {
                            Icon(
                                if (currentPasswordVisible) Icons.Default.Visibility 
                                else Icons.Default.VisibilityOff,
                                contentDescription = if (currentPasswordVisible) "Hide password" 
                                                    else "Show password",
                                tint = ThemeConfig.AppColors.textSecondary
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = ThemeConfig.AppColors.important
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.important,
                        focusedLabelColor = ThemeConfig.AppColors.important,
                        cursorColor = ThemeConfig.AppColors.important
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // New Password
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { 
                        newPassword = it
                        newPasswordError = null
                        if (confirmPassword.isNotEmpty() && it != confirmPassword) {
                            confirmPasswordError = "Passwords don't match"
                        } else {
                            confirmPasswordError = null
                        }
                    },
                    label = { Text("New Password") },
                    placeholder = { Text("Enter new password") },
                    singleLine = true,
                    isError = newPasswordError != null,
                    supportingText = {
                        if (newPasswordError != null) {
                            Text(
                                text = newPasswordError ?: "",
                                text = requireNotNull(newPasswordError),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    visualTransformation = if (newPasswordVisible) VisualTransformation.None 
                                         else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                            Icon(
                                if (newPasswordVisible) Icons.Default.Visibility 
                                else Icons.Default.VisibilityOff,
                                contentDescription = if (newPasswordVisible) "Hide password" 
                                                    else "Show password",
                                tint = ThemeConfig.AppColors.textSecondary
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = ThemeConfig.AppColors.important
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.important,
                        focusedLabelColor = ThemeConfig.AppColors.important,
                        cursorColor = ThemeConfig.AppColors.important
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Confirm Password
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { 
                        confirmPassword = it
                        confirmPasswordError = if (it != newPassword) "Passwords don't match" else null
                    },
                    label = { Text("Confirm Password") },
                    placeholder = { Text("Confirm new password") },
                    singleLine = true,
                    isError = confirmPasswordError != null,
                    supportingText = {
                        if (confirmPasswordError != null) {
                            Text(
                                text = confirmPasswordError ?: "",
                                text = requireNotNull(confirmPasswordError),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None 
                                         else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                if (confirmPasswordVisible) Icons.Default.Visibility 
                                else Icons.Default.VisibilityOff,
                                contentDescription = if (confirmPasswordVisible) "Hide password" 
                                                    else "Show password",
                                tint = ThemeConfig.AppColors.textSecondary
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = ThemeConfig.AppColors.important
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.important,
                        focusedLabelColor = ThemeConfig.AppColors.important,
                        cursorColor = ThemeConfig.AppColors.important
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Password requirements
                Text(
                    text = "Password must be at least 8 characters with at least one uppercase letter, lowercase letter, number, and special character.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeConfig.AppColors.textSecondary,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Update Button
                Button(
                    onClick = {
                        // Validate inputs
                        var isValid = true
                        
                        if (currentPassword.isBlank()) {
                            currentPasswordError = "Current password is required"
                            isValid = false
                        }
                        
                        if (newPassword.isBlank()) {
                            newPasswordError = "New password is required"
                            isValid = false
                        } else if (newPassword.length < 8) {
                            newPasswordError = "Password must be at least 8 characters"
                            isValid = false
                        } else if (!newPassword.matches(".*[A-Z].*".toRegex())) {
                            newPasswordError = "Password must contain at least one uppercase letter"
                            isValid = false
                        } else if (!newPassword.matches(".*[a-z].*".toRegex())) {
                            newPasswordError = "Password must contain at least one lowercase letter"
                            isValid = false
                        } else if (!newPassword.matches(".*\\d.*".toRegex())) {
                            newPasswordError = "Password must contain at least one number"
                            isValid = false
                        } else if (!newPassword.matches(".*[!@#\$%^&*()].*".toRegex())) {
                            newPasswordError = "Password must contain at least one special character"
                            isValid = false
                        }
                        
                        if (confirmPassword != newPassword) {
                            confirmPasswordError = "Passwords don't match"
                            isValid = false
                        }
                        
                        if (isValid) {
                            viewModel.onEvent(SecurityEvent.ChangePassword(currentPassword, newPassword))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState !is SecurityUiState.Loading
                ) {
                    if (uiState is SecurityUiState.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text("Update Password")
                    }
                }
            }
            
            // Loading indicator
            if (uiState is SecurityUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = ThemeConfig.AppColors.important
                    )
                }
            }
        }
    }
}