package com.example.upscmate.ui.screens.profile.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import com.example.upscmate.ui.components.common.InfoCard
import com.example.upscmate.ui.components.profile.ThemedCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.security.SecurityEvent
import com.example.upscmate.ui.viewmodel.security.SecurityUiState
import com.example.upscmate.ui.viewmodel.security.SecurityViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPrivacyScreen(
    navController: NavController,
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val studyProgressVisibility by viewModel.studyProgressVisibility.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    
    // Local state for privacy settings
    var showSyllabusProgress by remember { mutableStateOf(true) }
    var showTestScores by remember { mutableStateOf(false) }
    var showStudyHours by remember { mutableStateOf(true) }
    var showCompletedTopics by remember { mutableStateOf(true) }
    var enableLeaderboard by remember { mutableStateOf(false) }
    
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
                        "Study Progress Visibility",
                        color = ThemeConfig.AppColors.special,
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
                            tint = ThemeConfig.AppColors.special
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
                // Info card explaining study visibility
                InfoCard(
                    title = "Control Your Progress Visibility",
                    message = "Choose which aspects of your study progress and performance are visible to other users. Your study data helps create a collaborative learning environment.",
                    icon = Icons.Default.Shield,
                    iconTint = ThemeConfig.AppColors.special
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Main visibility toggle
                ThemedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = ThemeConfig.AppColors.special,
                                    modifier = Modifier.size(24.dp)
                                )
                                
                                Text(
                                    text = "Share Study Progress",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                            
                            Switch(
                                checked = studyProgressVisibility,
                                onCheckedChange = { 
                                    viewModel.onEvent(SecurityEvent.UpdatePrivacySettings("study_progress", it))
                                }
                            )
                        }
                        
                        Text(
                            text = if (studyProgressVisibility) 
                                "Others can see your study progress based on settings below" 
                            else 
                                "Your study progress is completely hidden from other users",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Visibility options
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "What Others Can See",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        
                        StudyVisibilityItem(
                            title = "Syllabus Coverage",
                            description = "Show how much of the syllabus you've completed",
                            icon = Icons.Default.Timeline,
                            checked = showSyllabusProgress && studyProgressVisibility,
                            onCheckedChange = { showSyllabusProgress = it },
                            enabled = studyProgressVisibility
                        )
                        
                        StudyVisibilityItem(
                            title = "Test Scores",
                            description = "Show your performance on tests and quizzes",
                            icon = Icons.Default.Analytics,
                            checked = showTestScores && studyProgressVisibility,
                            onCheckedChange = { showTestScores = it },
                            enabled = studyProgressVisibility
                        )
                        
                        StudyVisibilityItem(
                            title = "Study Hours",
                            description = "Show how much time you spend studying",
                            icon = Icons.Default.School,
                            checked = showStudyHours && studyProgressVisibility,
                            onCheckedChange = { showStudyHours = it },
                            enabled = studyProgressVisibility
                        )
                        
                        StudyVisibilityItem(
                            title = "Completed Topics",
                            description = "Show which specific topics you've completed",
                            icon = Icons.Default.Person,
                            checked = showCompletedTopics && studyProgressVisibility,
                            onCheckedChange = { showCompletedTopics = it },
                            enabled = studyProgressVisibility
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Leaderboard participation
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = ThemeConfig.AppColors.special,
                                    modifier = Modifier.size(24.dp)
                                )
                                
                                Column(modifier = Modifier.padding(start = 12.dp)) {
                                    Text(
                                        text = "Show in Leaderboards",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    
                                    Text(
                                        text = "Your progress will be included in community leaderboards",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ThemeConfig.AppColors.textSecondary
                                    )
                                }
                            }
                            
                            Switch(
                                checked = enableLeaderboard && studyProgressVisibility,
                                onCheckedChange = { enableLeaderboard = it },
                                enabled = studyProgressVisibility
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Privacy note
                InfoCard(
                    title = "Privacy Note",
                    message = "Sharing your study progress can help motivate others and create a collaborative learning community. You can change these settings at any time.",
                    icon = Icons.Default.Info,
                    iconTint = ThemeConfig.AppColors.textSecondary
                )
            }
            
            // Show loading indicator during operations
            if (uiState is SecurityUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = ThemeConfig.AppColors.special
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyVisibilityItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) ThemeConfig.AppColors.special else ThemeConfig.AppColors.textSecondary,
                modifier = Modifier.size(24.dp)
            )
            
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (enabled) ThemeConfig.AppColors.textPrimary else ThemeConfig.AppColors.textSecondary
                )
                
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeConfig.AppColors.textSecondary
                )
            }
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}