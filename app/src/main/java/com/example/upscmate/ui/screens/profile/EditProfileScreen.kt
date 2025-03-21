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
    var photoUrl by remember { mutableStateOf<String?>(null) }
    var examType by remember { mutableStateOf("") }
    var targetYear by remember { mutableStateOf("") }
    var attemptNumber by remember { mutableStateOf("") }
    var optionalSubject by remember { mutableStateOf("") }
    var preparationStage by remember { mutableStateOf("") }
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
            // Get the actual email from authentication if possible
            val authEmail = viewModel.getAuthenticatedUserEmail()
            email = authEmail ?: it.email
            photoUrl = it.photoUrl
            examType = it.examType ?: ""
            targetYear = it.targetYear?.toString() ?: ""
            attemptNumber = it.attemptNumber?.toString() ?: ""
            optionalSubject = it.optionalSubject ?: ""
            preparationStage = it.preparationStage ?: ""
            
            // Log values to verify they're correctly loaded
            Timber.d("Profile values loaded: " +
                    "examType=${it.examType}, " +
                    "targetYear=${it.targetYear}, " +
                    "attemptNumber=${it.attemptNumber}, " +
                    "optionalSubject=${it.optionalSubject}, " +
                    "preparationStage=${it.preparationStage}")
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
                // Explicitly refresh profile data after successful update
                viewModel.refreshData()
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
                    onValueChange = { 
                        examType = it
                        userProfile?.let { profile ->
                            viewModel.completeOnboarding(
                                examType = it,
                                targetYear = targetYear.toIntOrNull() ?: profile.targetYear ?: 2025,
                                attemptNumber = attemptNumber.toIntOrNull() ?: profile.attemptNumber ?: 1,
                                optionalSubject = optionalSubject,
                                preparationStage = preparationStage,
                                dailyGoalMinutes = profile.dailyGoalMinutes ?: 120,
                                weeklyGoalHours = profile.weeklyGoalHours ?: 10
                            )
                        }
                    },
                    options = listOf("Civil Services Exam", "IFS Exam", "Other UPSC Exam"),
                    fieldType = FieldType.DROPDOWN
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Target Year - Use dropdown for years 2023-2030
                ProfileEditField(
                    label = "Exam Year",
                    value = targetYear,
                    placeholder = "Not set",
                    onValueChange = { 
                        targetYear = it
                        userProfile?.let { profile ->
                            viewModel.completeOnboarding(
                                examType = examType,
                                targetYear = it.toIntOrNull() ?: profile.targetYear ?: 2025,
                                attemptNumber = attemptNumber.toIntOrNull() ?: profile.attemptNumber ?: 1,
                                optionalSubject = optionalSubject,
                                preparationStage = preparationStage,
                                dailyGoalMinutes = profile.dailyGoalMinutes ?: 120,
                                weeklyGoalHours = profile.weeklyGoalHours ?: 10
                            )
                        }
                    },
                    options = listOf(
                        "2023",
                        "2024",
                        "2025",
                        "2026",
                        "2027",
                        "2028",
                        "2029",
                        "2030"
                    ),
                    fieldType = FieldType.DROPDOWN
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Exam Attempt Count - Use dropdown for 1-10 attempts
                ProfileEditField(
                    label = "Exam Attempt Count",
                    value = attemptNumber,
                    placeholder = "Not set",
                    onValueChange = { 
                        attemptNumber = it
                        userProfile?.let { profile ->
                            viewModel.completeOnboarding(
                                examType = examType,
                                targetYear = targetYear.toIntOrNull() ?: profile.targetYear ?: 2025,
                                attemptNumber = it.toIntOrNull() ?: profile.attemptNumber ?: 1,
                                optionalSubject = optionalSubject,
                                preparationStage = preparationStage,
                                dailyGoalMinutes = profile.dailyGoalMinutes ?: 120,
                                weeklyGoalHours = profile.weeklyGoalHours ?: 10
                            )
                        }
                    },
                    options = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "10"),
                    fieldType = FieldType.DROPDOWN
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Optional Subject
                val optionalSubjects = listOf(
                    "Agriculture", "Animal Husbandry and Veterinary Science", 
                    "Anthropology", "Botany", "Chemistry", "Civil Engineering",
                    "Commerce and Accountancy", "Economics", "Electrical Engineering",
                    "Geography", "Geology", "History", "Law", "Management",
                    "Mathematics", "Mechanical Engineering", "Medical Science",
                    "Philosophy", "Physics", "Political Science and International Relations",
                    "Psychology", "Public Administration", "Sociology", "Statistics",
                    "Zoology"
                )
                
                ProfileEditField(
                    label = "Optional Subject",
                    value = optionalSubject,
                    placeholder = "Not set",
                    onValueChange = { 
                        optionalSubject = it
                        userProfile?.let { profile ->
                            viewModel.completeOnboarding(
                                examType = examType,
                                targetYear = targetYear.toIntOrNull() ?: profile.targetYear ?: 2025,
                                attemptNumber = attemptNumber.toIntOrNull() ?: profile.attemptNumber ?: 1,
                                optionalSubject = it,
                                preparationStage = preparationStage,
                                dailyGoalMinutes = profile.dailyGoalMinutes ?: 120,
                                weeklyGoalHours = profile.weeklyGoalHours ?: 10
                            )
                        }
                    },
                    options = optionalSubjects,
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
                    onValueChange = { 
                        preparationStage = it
                        userProfile?.let { profile ->
                            viewModel.completeOnboarding(
                                examType = examType,
                                targetYear = targetYear.toIntOrNull() ?: profile.targetYear ?: 2025,
                                attemptNumber = attemptNumber.toIntOrNull() ?: profile.attemptNumber ?: 1,
                                optionalSubject = optionalSubject,
                                preparationStage = it,
                                dailyGoalMinutes = profile.dailyGoalMinutes ?: 120,
                                weeklyGoalHours = profile.weeklyGoalHours ?: 10
                            )
                        }
                    },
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
                        // Log values being submitted
                        Timber.d(
                            "Saving profile changes - " +
                                    "name: $name, " +
                                    "examType: $examType, " +
                                    "targetYear: $targetYear, " +
                                    "attemptNumber: $attemptNumber, " +
                                    "optionalSubject: $optionalSubject, " +
                                    "preparationStage: $preparationStage"
                        )
                        // Show loading indicator
                        viewModel.updateBasicProfile(name, email, photoUrl)

                        // Also update UPSC details all at once to ensure consistency
                        userProfile?.let { profile ->
                            viewModel.completeOnboarding(
                                examType = examType.ifEmpty { profile.examType ?: "" },
                                targetYear = targetYear.toIntOrNull() ?: profile.targetYear ?: 0,
                                attemptNumber = attemptNumber.toIntOrNull() ?: profile.attemptNumber
                                ?: 0,
                                optionalSubject = optionalSubject.ifEmpty {
                                    profile.optionalSubject ?: ""
                                },
                                preparationStage = preparationStage.ifEmpty {
                                    profile.preparationStage ?: ""
                                },
                                dailyGoalMinutes = profile.dailyGoalMinutes ?: 120,
                                weeklyGoalHours = profile.weeklyGoalHours ?: 10
                            )
                        }

                        // Set flag to refresh profile screen when we return to it
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "refresh_profile",
                            true
                        )

                        // Navigate back after saving to see the updated profile
                        navController.navigateUp()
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