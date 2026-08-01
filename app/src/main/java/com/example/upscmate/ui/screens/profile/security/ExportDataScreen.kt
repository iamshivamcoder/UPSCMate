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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.example.upscmate.ui.viewmodel.common.SecurityEvent
import com.example.upscmate.ui.viewmodel.common.SecurityUiState
import com.example.upscmate.ui.viewmodel.common.SecurityViewModel
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportDataScreen(
    navController: NavController,
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var exportStarted by remember { mutableStateOf(false) }
    
    LaunchedEffect(uiState) {
        when (uiState) {
            is SecurityUiState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar((uiState as SecurityUiState.Error).message)
                }
                viewModel.onEvent(SecurityEvent.ClearState)
                exportStarted = false
            }
            is SecurityUiState.Success -> {
                scope.launch {
                    snackbarHostState.showSnackbar((uiState as SecurityUiState.Success).message)
                }
                viewModel.onEvent(SecurityEvent.ClearState)
                exportStarted = true
            }
            else -> { /* No action needed */ }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Export Your Data",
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
                // Info card explaining data export
                InfoCard(
                    title = "Export Your Data",
                    message = "You can download a copy of your personal data to keep or use elsewhere. The export includes your profile, study progress, notes, and other account data.",
                    icon = Icons.Default.Info,
                    iconTint = ThemeConfig.AppColors.focus
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // What's included section
                ThemedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "What's included in your data export:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        
                        DataExportItem("Profile information")
                        DataExportItem("Study progress and statistics")
                        DataExportItem("Notes and annotations")
                        DataExportItem("Test results and performance data")
                        DataExportItem("Settings and preferences")
                        DataExportItem("Learning history")
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Export options
                ThemedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Export Options",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        
                        Text(
                            text = "Your data will be exported as a ZIP file containing JSON files with your account information. The export may take a few minutes to prepare.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary
                        )
                        
                        Button(
                            onClick = { 
                                viewModel.onEvent(SecurityEvent.ExportData) 
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !exportStarted && uiState !is SecurityUiState.Loading
                        ) {
                            if (uiState is SecurityUiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = if (exportStarted) Icons.Default.Check else Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = if (exportStarted) "Export Started" else "Export My Data"
                                )
                            }
                        }
                        
                        if (exportStarted) {
                            Text(
                                text = "Your data is being prepared for download. You will receive an email with a link to download your data once it's ready.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ThemeConfig.AppColors.success
                            )
                        }
                        
                        Text(
                            text = "Privacy Note: This export contains your personal data. Store it securely and be careful when sharing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ThemeConfig.AppColors.textSecondary
                        )
                    }
                }
            }
            
            // Show loading indicator during operations
            if (uiState is SecurityUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = ThemeConfig.AppColors.focus
                    )
                }
            }
        }
    }
}

@Composable
private fun DataExportItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = ThemeConfig.AppColors.success,
            modifier = Modifier.size(16.dp)
        )
        
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.textPrimary
        )
    }
}