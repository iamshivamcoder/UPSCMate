package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.OnboardingState
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileOnboardingScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val auth = FirebaseAuth.getInstance()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val onboardingState by viewModel.onboardingState.collectAsStateWithLifecycle()

    // Navigate back when onboarding is completed
    LaunchedEffect(onboardingState) {
        if (onboardingState == OnboardingState.Completed) {
            Timber.d("Onboarding completed, navigating back to Profile")
            navController.previousBackStackEntry?.savedStateHandle?.set("refresh_profile", true)
            navController.popBackStack()
        }
    }

    var examType by remember { mutableStateOf("Civil Services Exam") }
    var targetYear by remember { mutableStateOf(2025) }
    var attemptNumber by remember { mutableStateOf(1) }
    var optionalSubject by remember { mutableStateOf("Public Administration") }
    var preparationStage by remember { mutableStateOf("Beginner") }
    var dailyGoalMinutes by remember { mutableStateOf(120) } 
    var weeklyGoalHours by remember { mutableStateOf(14) }  

    var examTypeExpanded by remember { mutableStateOf(false) }
    var optionalSubjectExpanded by remember { mutableStateOf(false) }
    var preparationStageExpanded by remember { mutableStateOf(false) }
    var targetYearExpanded by remember { mutableStateOf(false) }

    val examTypes = listOf("Civil Services Exam", "State Services", "Other Competitive Exam")
    val optionalSubjects = listOf(
        "Agriculture", "Animal Husbandry & Veterinary Science", "Anthropology", "Botany", 
        "Chemistry", "Civil Engineering", "Commerce & Accountancy", "Economics", 
        "Electrical Engineering", "Geography", "Geology", "History", "Law", "Management", 
        "Mathematics", "Mechanical Engineering", "Medical Science", "Philosophy", 
        "Physics", "Political Science & International Relations", "Psychology", 
        "Public Administration", "Sociology", "Statistics", "Zoology", "Literature"
    )
    val preparationStages = listOf("Beginner", "Intermediate", "Advanced", "Revision", "Test Series")

    // Handle navigation when profile setup is successful
    LaunchedEffect(onboardingState) {
        if (onboardingState == OnboardingState.Completed) {
            Timber.d("Onboarding completed successfully, navigating back")
            navController.popBackStack()
        }
    }

    // Pre-populate fields if profile data exists
    LaunchedEffect(userProfile) {
        userProfile?.let { profile ->
            profile.examType?.let { examType = it }
            profile.targetYear?.let { targetYear = it }
            profile.attemptNumber?.let { attemptNumber = it }
            profile.optionalSubject?.let { optionalSubject = it }
            profile.preparationStage?.let { if (it.isNotBlank()) preparationStage = it }
            if (profile.dailyGoalMinutes > 0) dailyGoalMinutes = profile.dailyGoalMinutes
            if (profile.weeklyGoalHours > 0) weeklyGoalHours = profile.weeklyGoalHours
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Complete Your Profile",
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            Text(
                text = "Tell us about your UPSC preparation journey",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            // Error message
            if (uiState is ProfileUiState.Error) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = (uiState as ProfileUiState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            
            // Exam Type Dropdown
            ExposedDropdownMenuBox(
                expanded = examTypeExpanded,
                onExpandedChange = { examTypeExpanded = !examTypeExpanded }
            ) {
                OutlinedTextField(
                    value = examType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Exam Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = examTypeExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                
                ExposedDropdownMenu(
                    expanded = examTypeExpanded,
                    onDismissRequest = { examTypeExpanded = false }
                ) {
                    examTypes.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(text = item) },
                            onClick = {
                                examType = item
                                examTypeExpanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Target Year
            ExposedDropdownMenuBox(
                expanded = targetYearExpanded,
                onExpandedChange = { targetYearExpanded = !targetYearExpanded }
            ) {
                OutlinedTextField(
                    value = targetYear.toString(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Target Year") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = targetYearExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                
                ExposedDropdownMenu(
                    expanded = targetYearExpanded,
                    onDismissRequest = { targetYearExpanded = false }
                ) {
                    (2024..2030).forEach { year ->
                        DropdownMenuItem(
                            text = { Text(text = year.toString()) },
                            onClick = {
                                targetYear = year
                                targetYearExpanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Attempt Number
            OutlinedTextField(
                value = attemptNumber.toString(),
                onValueChange = { 
                    val attempt = it.toIntOrNull() ?: return@OutlinedTextField
                    if (attempt > 0) attemptNumber = attempt
                },
                label = { Text("Attempt Number") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ExposedDropdownMenuBox(
                expanded = optionalSubjectExpanded,
                onExpandedChange = { optionalSubjectExpanded = !optionalSubjectExpanded }
            ) {
                OutlinedTextField(
                    value = optionalSubject,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Optional Subject") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = optionalSubjectExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                
                ExposedDropdownMenu(
                    expanded = optionalSubjectExpanded,
                    onDismissRequest = { optionalSubjectExpanded = false }
                ) {
                    optionalSubjects.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(text = item) },
                            onClick = {
                                optionalSubject = item
                                optionalSubjectExpanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Preparation Stage Dropdown
            ExposedDropdownMenuBox(
                expanded = preparationStageExpanded,
                onExpandedChange = { preparationStageExpanded = !preparationStageExpanded }
            ) {
                OutlinedTextField(
                    value = preparationStage,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Preparation Stage") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = preparationStageExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                
                ExposedDropdownMenu(
                    expanded = preparationStageExpanded,
                    onDismissRequest = { preparationStageExpanded = false }
                ) {
                    preparationStages.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(text = item) },
                            onClick = {
                                preparationStage = item
                                preparationStageExpanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Daily Goal
            Text(
                text = "Daily Study Goal: $dailyGoalMinutes minutes",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Slider(
                value = dailyGoalMinutes.toFloat(),
                onValueChange = { dailyGoalMinutes = it.toInt() },
                valueRange = 30f..480f,
                steps = 14,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Weekly Goal
            Text(
                text = "Weekly Study Goal: $weeklyGoalHours hours",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Slider(
                value = weeklyGoalHours.toFloat(),
                onValueChange = { weeklyGoalHours = it.toInt() },
                valueRange = 7f..56f,
                steps = 6,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    Timber.d("Onboarding form submitted - examType: $examType, targetYear: $targetYear, optionalSubject: $optionalSubject")

                    val finalOptionalSubject =
                        if (optionalSubject.isBlank()) "Public Administration" else optionalSubject

                    Timber.d("Final optional subject being sent to ViewModel: $finalOptionalSubject")

                    viewModel.completeOnboarding(
                        displayName = auth.currentUser?.displayName ?: "New User", // Changed name to displayName
                        photoUrl = auth.currentUser?.photoUrl?.toString(),
                        examType = examType,
                        targetYear = targetYear,
                        attemptNumber = attemptNumber,
                        optionalSubject = finalOptionalSubject,
                        preparationStage = preparationStage,
                        dailyGoalMinutes = dailyGoalMinutes,
                        weeklyGoalHours = weeklyGoalHours
                    )
                },
                enabled = uiState !is ProfileUiState.Loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState is ProfileUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Complete Profile Setup")
                if (!(uiState is ProfileUiState.Loading)) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null
                    )
                }
            }
        }
    }
}
