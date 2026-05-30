package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.NotificationsViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    navController: NavController,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences = uiState.preferences

    LaunchedEffect(Unit) {
        viewModel.loadNotificationPreferences()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Notifications",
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
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Notification Preferences",
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.important,
                    fontWeight = FontWeight.Medium
                )
            }
            
            item {
                NotificationPreference(
                    title = "Study Reminders",
                    description = "Get reminders for your daily study schedule",
                    initialState = preferences.studyRemindersEnabled,
                    color = ThemeConfig.AppColors.study,
                    onToggle = { enabled ->
                        viewModel.updateNotificationPreference(
                            "study_reminders",
                            enabled
                        )
                    }
                )
            }
            
            item {
                NotificationPreference(
                    title = "Goal Updates",
                    description = "Receive updates about your study goals",
                    initialState = preferences.goalUpdatesEnabled,
                    color = ThemeConfig.AppColors.energy,
                    onToggle = { enabled ->
                        viewModel.updateNotificationPreference(
                            "goal_updates",
                            enabled
                        )
                    }
                )
            }
            
            item {
                NotificationPreference(
                    title = "Revision Alerts",
                    description = "Get notified when it's time to revise topics",
                    initialState = preferences.revisionAlertsEnabled,
                    color = ThemeConfig.AppColors.memory,
                    onToggle = { enabled ->
                        viewModel.updateNotificationPreference(
                            "revision_alerts",
                            enabled
                        )
                    }
                )
            }
            
            item {
                NotificationPreference(
                    title = "Test Results",
                    description = "Notifications for quiz and test results",
                    initialState = preferences.testResultsEnabled,
                    color = ThemeConfig.AppColors.analysis,
                    onToggle = { enabled ->
                        viewModel.updateNotificationPreference(
                            "test_results",
                            enabled
                        )
                    }
                )
            }
            
            item {
                NotificationPreference(
                    title = "New Content",
                    description = "Updates about new study materials and resources",
                    initialState = preferences.newContentEnabled,
                    color = ThemeConfig.AppColors.creativity,
                    onToggle = { enabled ->
                        viewModel.updateNotificationPreference(
                            "new_content",
                            enabled
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun NotificationPreference(
    title: String,
    description: String,
    initialState: Boolean,
    color: Color,
    onToggle: (Boolean) -> Unit
) {
    var isEnabled by remember { mutableStateOf(initialState) }
    
    // Sync local state when ViewModel state changes externally
    LaunchedEffect(initialState) {
        isEnabled = initialState
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.padding(end = 16.dp)
                )
                
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.textSecondary
                    )
                }
            }
            Switch(
                checked = isEnabled,
                onCheckedChange = { 
                    isEnabled = it
                    onToggle(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = color,
                    checkedTrackColor = color.copy(alpha = 0.5f),
                    uncheckedThumbColor = ThemeConfig.AppColors.inactive,
                    uncheckedTrackColor = ThemeConfig.AppColors.inactive.copy(alpha = 0.5f)
                )
            )
        }
    }
}