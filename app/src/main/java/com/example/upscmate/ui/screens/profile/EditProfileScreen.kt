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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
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
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    // SnackBar state for error messages
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Image picker launcher
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            viewModel.uploadProfileImage(uri)
        }
    }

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
                // Show success message but don't navigate back automatically
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Profile updated successfully",
                        duration = SnackbarDuration.Short
                    )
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
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 8.dp)
                ) {
                    Card(
                        shape = CircleShape,
                        modifier = Modifier.sizeIn(
                            minWidth = 100.dp, 
                            maxWidth = 140.dp, 
                            minHeight = 100.dp, 
                            maxHeight = 140.dp
                        ).clip(CircleShape),
                        colors = CardDefaults.cardColors(
                            containerColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f)
                        )
                    ) {
                        if (selectedImageUri != null || photoUrl != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(selectedImageUri ?: photoUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Profile Picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                tint = ThemeConfig.AppColors.focus
                            )
                        }
                    }
                    IconButton(
                        onClick = { 
                            imagePicker.launch("image/*") 
                        },
                        modifier = Modifier
                            .offset(x = (-8).dp, y = (-8).dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ThemeConfig.AppColors.focus)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Change profile picture",
                            tint = Color.White,
                            modifier = Modifier.padding(8.dp)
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

                // Target Exam
                OutlinedTextField(
                    value = userProfile?.examType ?: "Not set",
                    onValueChange = { /* Will be implemented through profile onboarding */ },
                    label = { 
                        Text(
                            "Target Exam",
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

                // Target Year
                OutlinedTextField(
                    value = userProfile?.targetYear?.toString() ?: "Not set",
                    onValueChange = { /* Will be implemented through profile onboarding */ },
                    label = { 
                        Text(
                            "Exam Year",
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

                // Optional Subject
                OutlinedTextField(
                    value = userProfile?.optionalSubject ?: "Not set",
                    onValueChange = { /* Will be implemented through profile onboarding */ },
                    label = { 
                        Text(
                            "Optional Subject",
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

                // Preparation Stage
                OutlinedTextField(
                    value = userProfile?.preparationStage ?: "Not set",
                    onValueChange = { /* Will be implemented through profile onboarding */ },
                    label = { 
                        Text(
                            "Preparation Stage",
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

                // Complete UPSC Profile button
                Button(
                    onClick = {
                        navController.navigate("profile/onboarding") {
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Complete UPSC Profile")
                }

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
                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Please enter a valid email address",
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