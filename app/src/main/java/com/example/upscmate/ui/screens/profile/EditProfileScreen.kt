package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    // Get current profile data from ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    // Local state for form fields
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf<String?>(null) }

    // SnackBar state for error messages
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Set initial values from profile when available
    LaunchedEffect(userProfile) {
        userProfile?.let {
            name = it.name
            email = it.email
            photoUrl = it.photoUrl
        }
    }

    // Handle UI state changes
    LaunchedEffect(uiState) {
        when (uiState) {
            is ProfileUiState.Success -> {
                // Show success message and wait before navigating back
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Profile updated successfully",
                        duration = SnackbarDuration.Short
                    )
                    delay(1000)  // Give user time to see the message
                    navController.navigateUp()
                }
            }
            is ProfileUiState.Error -> {
                // Show error message
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = (uiState as ProfileUiState.Error).message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
            else -> { /* Do nothing for other states */ }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Edit Profile",
                        color = ThemeConfig.AppColors.focus,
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
                            tint = ThemeConfig.AppColors.focus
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Show loading indicator if loading
            if (uiState is ProfileUiState.Loading) {
                CircularProgressIndicator(
                    color = ThemeConfig.AppColors.focus,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Profile Picture Edit
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Card(
                        shape = CircleShape,
                        modifier = Modifier.size(120.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .size(120.dp)
                                .padding(16.dp),
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                    IconButton(
                        onClick = { /* TODO: Implement image picker */ },
                        modifier = Modifier.offset(x = (-8).dp, y = (-8).dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Change profile picture",
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Basic Information",
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.textPrimary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Name Edit
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { 
                        Text(
                            "Name",
                            color = ThemeConfig.AppColors.textSecondary
                        ) 
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ThemeConfig.AppColors.textPrimary,
                        unfocusedTextColor = ThemeConfig.AppColors.textPrimary,
                        cursorColor = ThemeConfig.AppColors.focus,
                        focusedBorderColor = ThemeConfig.AppColors.focus,
                        unfocusedBorderColor = ThemeConfig.AppColors.border
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { 
                        Text(
                            "Email",
                            color = ThemeConfig.AppColors.textSecondary
                        ) 
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ThemeConfig.AppColors.textPrimary,
                        unfocusedTextColor = ThemeConfig.AppColors.textPrimary,
                        cursorColor = ThemeConfig.AppColors.focus,
                        focusedBorderColor = ThemeConfig.AppColors.focus,
                        unfocusedBorderColor = ThemeConfig.AppColors.border
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "UPSC Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.study,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Exam Attempt Count
                OutlinedTextField(
                    value = userProfile?.attemptNumber?.toString() ?: "",
                    onValueChange = { /* Will be implemented through profile onboarding */ },
                    label = { 
                        Text(
                            "Exam Attempt Count",
                            color = ThemeConfig.AppColors.textSecondary
                        ) 
                    },
                    trailingIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                navController.navigate("profile/onboarding")
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = ThemeConfig.AppColors.study
                            )
                        }
                    },
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ThemeConfig.AppColors.textPrimary,
                        unfocusedTextColor = ThemeConfig.AppColors.textPrimary,
                        cursorColor = ThemeConfig.AppColors.study,
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        unfocusedBorderColor = ThemeConfig.AppColors.border
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Study Goals",
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.creativity,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Daily Study Goal
                OutlinedTextField(
                    value = formatStudyMinutes(userProfile?.dailyGoalMinutes ?: 0),
                    onValueChange = { /* Will be implemented through profile onboarding */ },
                    label = { 
                        Text(
                            "Daily Study Goal",
                            color = ThemeConfig.AppColors.textSecondary
                        ) 
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = ThemeConfig.AppColors.creativity
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                navController.navigate("profile/onboarding")
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = ThemeConfig.AppColors.creativity
                            )
                        }
                    },
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ThemeConfig.AppColors.textPrimary,
                        unfocusedTextColor = ThemeConfig.AppColors.textPrimary,
                        cursorColor = ThemeConfig.AppColors.creativity,
                        focusedBorderColor = ThemeConfig.AppColors.creativity,
                        unfocusedBorderColor = ThemeConfig.AppColors.border
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Save Button
                Button(
                    onClick = { 
                        if (name.isNullOrBlank()) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Name cannot be empty",
                                    duration = SnackbarDuration.Short
                                )
                            }
                            return@Button
                        }
                        // Show loading indicator
                        viewModel.updateBasicProfile(name, email, photoUrl) 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState !is ProfileUiState.Loading && name.isNotBlank() && email.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.focus,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (uiState is ProfileUiState.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        if (uiState is ProfileUiState.Loading) "Saving..." else "Save Changes",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

// Helper function to format minutes in a readable format
fun formatStudyMinutes(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) {
        "$hours hour${if (hours > 1) "s" else ""} $remainingMinutes minute${if (remainingMinutes != 1) "s" else ""}"
    } else {
        "$remainingMinutes minute${if (remainingMinutes != 1) "s" else ""}"
    }
}