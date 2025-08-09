package com.example.upscmate.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.upscmate.ui.components.profile.FieldType
import com.example.upscmate.ui.components.profile.ProfileEditField
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import kotlinx.coroutines.launch
import timber.log.Timber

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
    var photoUrl by remember { mutableStateOf<String?>(null) } // Holds the URL for display and submission
    var examType by remember { mutableStateOf("") }
    var targetYear by remember { mutableStateOf("") }
    var attemptNumber by remember { mutableStateOf("") }
    var preparationStage by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) } // Holds local URI of a newly selected image

    // SnackBar state for error messages
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Image picker launcher
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri // Keep local URI to display preview immediately
            // photoUrl = uri.toString() // This was incorrect, uploadProfileImage will set the downloadable photoUrl
            viewModel.uploadProfileImage(uri) // Upload and get downloadable URL
        }
    }

    // Set initial values from profile when available
    LaunchedEffect(userProfile) {
        userProfile?.let {
            name = it.name
            val authEmail = viewModel.getAuthenticatedUserEmail()
            email = authEmail ?: it.email
            photoUrl = it.photoUrl // Initialize photoUrl from profile
            examType = it.examType ?: ""
            targetYear = it.targetYear?.toString() ?: ""
            attemptNumber = it.attemptNumber?.toString() ?: ""
            preparationStage = it.preparationStage ?: ""
            
            Timber.d("Profile values loaded: " +
                    "name=${it.name}, " +
                    "photoUrl=${it.photoUrl}, " +
                    "examType=${it.examType}, " +
                    "targetYear=${it.targetYear}, " +
                    "attemptNumber=${it.attemptNumber}, " +
                    "preparationStage=${it.preparationStage}")
        }
    }

    // Handle UI state changes, especially after image upload updates photoUrl
    LaunchedEffect(uiState, userProfile) {
        when (val currentState = uiState) {
            is ProfileUiState.Success -> {
                // Update local photoUrl if it changed in the viewModel
                // This is important if an image upload finished and updated the userProfile
                if (userProfile?.photoUrl != photoUrl) {
                    photoUrl = userProfile?.photoUrl
                    selectedImageUri = null // Clear selected URI after successful upload and URL update
                }
                // Snackbar for general success can be shown here or handled more specifically
                // For now, let's assume the snackbar from save button is enough.
            }
            is ProfileUiState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = currentState.message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
            else -> { /* Do nothing for other states like Loading */ }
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
                        modifier = Modifier
                            .sizeIn(
                                minWidth = 100.dp,
                                maxWidth = 140.dp,
                                minHeight = 100.dp,
                                maxHeight = 140.dp
                            )
                            .clip(CircleShape),
                        colors = CardDefaults.cardColors(
                            containerColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f)
                        )
                    ) {
                        // Display selectedImageUri first for immediate preview, then fallback to photoUrl
                        val displayUri = selectedImageUri ?: photoUrl
                        if (displayUri != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(displayUri)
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

                // Name Edit Field
                ProfileEditField(
                    label = "Name",
                    value = name,
                    onValueChange = { name = it }
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                // Email Edit Field
                ProfileEditField(
                    label = "Email",
                    value = email,
                    onValueChange = { /* Email is not editable */ },
                    isEditable = false // Email should not be directly editable
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "UPSC Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.study,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Target Exam
                ProfileEditField(
                    label = "Target Exam",
                    value = examType,
                    placeholder = "Not set",
                    onValueChange = { examType = it },
                    options = listOf("Civil Services Exam", "IFS Exam", "Other UPSC Exam"),
                    fieldType = FieldType.DROPDOWN
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Target Year - Use dropdown for years 2023-2030
                ProfileEditField(
                    label = "Exam Year",
                    value = targetYear,
                    placeholder = "Not set",
                    onValueChange = { targetYear = it },
                    options = (2023..2030).map { it.toString() },
                    fieldType = FieldType.DROPDOWN
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Exam Attempt Count - Use dropdown for 1-10 attempts
                ProfileEditField(
                    label = "Exam Attempt Count",
                    value = attemptNumber,
                    placeholder = "Not set",
                    onValueChange = { attemptNumber = it },
                    options = (1..10).map { it.toString() },
                    fieldType = FieldType.DROPDOWN
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Preparation Stage
                val preparationStages = listOf(
                    "Beginner", "Intermediate", "Advanced", "Revision", "Test Series"
                )
                
                ProfileEditField(
                    label = "Preparation Stage",
                    value = preparationStage,
                    placeholder = "Not set",
                    onValueChange = { preparationStage = it },
                    options = preparationStages,
                    fieldType = FieldType.DROPDOWN
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Save Button
                Button(
                    onClick = { 
                        if (name.isBlank()) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Name cannot be empty",
                                    duration = SnackbarDuration.Short
                                )
                            }
                            return@Button
                        }
                        
                        Timber.d(
                            "Calling updateBasicProfile with - " +
                                    "name: $name, " +
                                    "photoUrl: $photoUrl, " + // Log current photoUrl state
                                    "examType: $examType, " +
                                    "targetYear: $targetYear, " +
                                    "attemptNumber: $attemptNumber, " +
                                    "preparationStage: $preparationStage"
                        )

                        viewModel.updateBasicProfile(
                            name = name,
                            photoUrl = photoUrl, // Pass the current photoUrl state
                            examType = examType,
                            targetYear = targetYear.toIntOrNull(),
                            attemptNumber = attemptNumber.toIntOrNull(),
                            preparationStage = preparationStage
                        )
                        
                        // Show success message and navigate back
                        // The actual success/failure will be handled by LaunchedEffect(uiState)
                        // but we can optimistically navigate or show a local snackbar.
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Profile update initiated...",
                                duration = SnackbarDuration.Short
                            )
                        }

                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "refresh_profile",
                            true
                        )
                        navController.navigateUp()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp), 
                    enabled = uiState !is ProfileUiState.Loading && name.isNotBlank(), // Email is not editable, so no need to check email.isNotBlank()
                    shape = MaterialTheme.shapes.large, 
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.focus,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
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
                        ),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}