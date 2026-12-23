package com.example.upscmate.ui.screens.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.OnboardingState
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import java.util.Calendar
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileOnboardingScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val onboardingState by viewModel.onboardingState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }

    var submitted by remember { mutableStateOf(false) }

    LaunchedEffect(onboardingState, submitted) {
        if (submitted && onboardingState == OnboardingState.Completed) {
            navController.previousBackStackEntry?.savedStateHandle?.set("refresh_profile", true)
            navController.popBackStack()
        } else if (onboardingState is OnboardingState.Error && submitted) {
            submitted = false
            snackbarHostState.showSnackbar((onboardingState as OnboardingState.Error).message)
            viewModel.resetErrorState()
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is ProfileUiState.Error) {
            submitted = false
            snackbarHostState.showSnackbar((uiState as ProfileUiState.Error).message)
            viewModel.resetErrorState()
        }
    }

    var initialized by remember { mutableStateOf(false) }
    var examType by remember { mutableStateOf("Civil Services Exam") }
    var targetYear by remember { mutableIntStateOf(currentYear + 1) }
    var attemptNumberText by remember { mutableStateOf("1") }
    var optionalSubject by remember { mutableStateOf("Public Administration") }
    var preparationStage by remember { mutableStateOf("Beginner") }
    var dailyGoalMinutes by remember { mutableIntStateOf(120) }
    var weeklyGoalHours by remember { mutableIntStateOf(14) }

    var examTypeExpanded by remember { mutableStateOf(false) }
    var optionalSubjectExpanded by remember { mutableStateOf(false) }
    var preparationStageExpanded by remember { mutableStateOf(false) }
    var targetYearExpanded by remember { mutableStateOf(false) }

    val examTypes = listOf("Civil Services Exam", "IFS Exam", "State Services", "Other Competitive Exam")
    val optionalSubjects = remember {
        listOf(
            "Agriculture", "Animal Husbandry & Veterinary Science", "Anthropology", "Botany",
            "Chemistry", "Civil Engineering", "Commerce & Accountancy", "Economics",
            "Electrical Engineering", "Geography", "Geology", "History", "Law", "Management",
            "Mathematics", "Mechanical Engineering", "Medical Science", "Philosophy",
            "Physics", "Political Science & International Relations", "Psychology",
            "Public Administration", "Sociology", "Statistics", "Zoology", "Literature"
        )
    }
    val preparationStages = listOf("Beginner", "Intermediate", "Advanced", "Revision", "Test Series")

    LaunchedEffect(userProfile) {
        if (!initialized && userProfile != null) {
            userProfile?.let { profile ->
                profile.examType?.takeIf { it.isNotBlank() }?.let { examType = it }
                profile.targetYear?.takeIf { it > 0 }?.let { targetYear = it }
                profile.attemptNumber?.takeIf { it > 0 }?.let { attemptNumberText = it.toString() }
                profile.optionalSubject?.takeIf { it.isNotBlank() }?.let { optionalSubject = it }
                profile.preparationStage?.takeIf { it.isNotBlank() }?.let { preparationStage = it }
                if (profile.dailyGoalMinutes > 0) dailyGoalMinutes = profile.dailyGoalMinutes.coerceIn(30, 480)
                if (profile.weeklyGoalHours > 0) weeklyGoalHours = profile.weeklyGoalHours.coerceIn(7, 56)
                initialized = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Complete Your Profile",
                        color = ThemeConfig.AppColors.focus,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Personalize your UPSC preparation roadmap",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            AnimatedVisibility(visible = uiState is ProfileUiState.Error) {
                if (uiState is ProfileUiState.Error) {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = (uiState as ProfileUiState.Error).message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = examTypeExpanded,
                            onDismissRequest = { examTypeExpanded = false }
                        ) {
                            examTypes.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = { examType = item; examTypeExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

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
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = targetYearExpanded,
                            onDismissRequest = { targetYearExpanded = false }
                        ) {
                            (currentYear..(currentYear + 5)).forEach { year ->
                                DropdownMenuItem(
                                    text = { Text(year.toString()) },
                                    onClick = { targetYear = year; targetYearExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = attemptNumberText,
                        onValueChange = { input ->
                            if (input.isEmpty() || (input.length <= 2 && input.all { it.isDigit() })) {
                                attemptNumberText = input
                            }
                        },
                        label = { Text("Attempt Number") },
                        placeholder = { Text("e.g., 1") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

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
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = optionalSubjectExpanded,
                            onDismissRequest = { optionalSubjectExpanded = false }
                        ) {
                            optionalSubjects.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = { optionalSubject = item; optionalSubjectExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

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
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = preparationStageExpanded,
                            onDismissRequest = { preparationStageExpanded = false }
                        ) {
                            preparationStages.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = { preparationStage = item; preparationStageExpanded = false }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val dailyHrs = dailyGoalMinutes / 60
                    val dailyRem = dailyGoalMinutes % 60
                    val dailyLabel = when {
                        dailyHrs > 0 && dailyRem > 0 -> "${dailyHrs}h ${dailyRem}m"
                        dailyHrs > 0 -> "${dailyHrs}h"
                        else -> "${dailyRem}m"
                    }
                    Text(
                        text = "Daily Study Goal: $dailyLabel",
                        style = MaterialTheme.typography.titleSmall,
                        color = ThemeConfig.AppColors.focus
                    )
                    Slider(
                        value = dailyGoalMinutes.toFloat(),
                        onValueChange = { dailyGoalMinutes = ((it / 30f).roundToInt() * 30).coerceIn(30, 480) },
                        valueRange = 30f..480f,
                        steps = 14,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Weekly Study Goal: $weeklyGoalHours hours",
                        style = MaterialTheme.typography.titleSmall,
                        color = ThemeConfig.AppColors.focus
                    )
                    Slider(
                        value = weeklyGoalHours.toFloat(),
                        onValueChange = { weeklyGoalHours = it.roundToInt().coerceIn(7, 56) },
                        valueRange = 7f..56f,
                        steps = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val isLoading = uiState is ProfileUiState.Loading
            Button(
                onClick = {
                    submitted = true
                    viewModel.completeOnboarding(
                        displayName = userProfile?.displayName?.takeIf { it.isNotBlank() } ?: "Aspirant",
                        photoUrl = userProfile?.photoUrl,
                        examType = examType,
                        targetYear = targetYear,
                        attemptNumber = attemptNumberText.toIntOrNull()?.takeIf { it > 0 } ?: 1,
                        optionalSubject = optionalSubject.ifBlank { "Public Administration" },
                        preparationStage = preparationStage,
                        dailyGoalMinutes = dailyGoalMinutes,
                        weeklyGoalHours = weeklyGoalHours
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ThemeConfig.AppColors.focus),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                AnimatedContent(
                    targetState = isLoading,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "onboarding_btn"
                ) { loading ->
                    androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saving...")
                        } else {
                            Text("Complete Profile Setup", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(imageVector = Icons.Default.Check, contentDescription = null)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
