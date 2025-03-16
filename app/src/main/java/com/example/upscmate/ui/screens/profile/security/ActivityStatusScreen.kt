package com.example.upscmate.ui.screens.profile.security

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
fun ActivityStatusScreen(
    navController: NavController,
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val activityStatus by viewModel.activityStatusVisibility.collectAsState()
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
                        "Activity Status",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Info card explaining activity status
            InfoCard(
                title = "Control Your Visibility",
                message = "Activity status shows other users when you're online and when you were last active in the app. Control who can see this information.",
                icon = Icons.Default.Info,
                iconTint = ThemeConfig.AppColors.special
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Main activity status toggle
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
                                imageVector = if (activityStatus) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = ThemeConfig.AppColors.special,
                                modifier = Modifier.size(24.dp)
                            )
                            
                            Text(
                                text = "Show Activity Status",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                        
                        Switch(
                            checked = activityStatus,
                            onCheckedChange = { 
                                viewModel.onEvent(SecurityEvent.UpdatePrivacySettings("activity_status", it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ThemeConfig.AppColors.special,
                                checkedTrackColor = ThemeConfig.AppColors.special.copy(alpha = 0.5f)
                            )
                        )
                    }
                    
                    Text(
                        text = if (activityStatus) 
                            "Others can see when you're online or when you were last active" 
                        else 
                            "Your online status and last activity time will be hidden",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.textSecondary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Status indicators explained
            ThemedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Status Indicators",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    
                    StatusIndicatorExplanation(
                        title = "Active Now",
                        description = "Shows when you're currently using the app",
                        icon = Icons.Default.Visibility,
                        color = ThemeConfig.AppColors.success
                    )
                    
                    StatusIndicatorExplanation(
                        title = "Recently Active",
                        description = "Shows when you were active in the last 24 hours",
                        icon = Icons.Default.Schedule,
                        color = ThemeConfig.AppColors.focus
                    )
                    
                    StatusIndicatorExplanation(
                        title = "Offline",
                        description = "No indication of your activity time",
                        icon = Icons.Default.VisibilityOff,
                        color = ThemeConfig.AppColors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusIndicatorExplanation(
    title: String,
    description: String,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        
        Column(
            modifier = Modifier.padding(start = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = color
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = ThemeConfig.AppColors.textSecondary
            )
        }
    }
}