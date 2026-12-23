package com.example.upscmate.ui.screens.profile.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.ui.components.profile.SettingsSwitchItem
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.common.SecurityEvent
import com.example.upscmate.ui.viewmodel.common.SecurityUiState
import com.example.upscmate.ui.viewmodel.common.SecurityViewModel
import com.example.upscmate.util.consent.ConsentManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataCollectionScreen(
    navController: NavController,
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val settings by viewModel.dataCollectionSettings.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is SecurityUiState.Success -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.onEvent(SecurityEvent.ClearState)
            }
            is SecurityUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.onEvent(SecurityEvent.ClearState)
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Data Collection",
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Text(
                    text = "Control what diagnostics and analytics UPSCMate collects. Changes stay in sync with your Analytics Consent prompt and Crashlytics.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            SettingsSwitchItem(
                title = "Usage Statistics",
                description = "Allow anonymous usage telemetry to improve app workflows",
                isChecked = settings.usageStats,
                onCheckedChange = {
                    viewModel.onEvent(SecurityEvent.UpdatePrivacySettings(ConsentManager.KEY_USAGE_STATS, it))
                }
            )

            SettingsSwitchItem(
                title = "Study Analytics",
                description = "Track study patterns for personalized insights",
                isChecked = settings.studyAnalytics,
                onCheckedChange = {
                    viewModel.onEvent(SecurityEvent.UpdatePrivacySettings(ConsentManager.KEY_STUDY_ANALYTICS, it))
                }
            )

            SettingsSwitchItem(
                title = "Performance Tracking",
                description = "Collect anonymous performance metrics to keep screens smooth",
                isChecked = settings.perfTracking,
                onCheckedChange = {
                    viewModel.onEvent(SecurityEvent.UpdatePrivacySettings(ConsentManager.KEY_PERF_TRACKING, it))
                }
            )

            SettingsSwitchItem(
                title = "Crash Reports",
                description = "Send anonymous crash reports to improve stability",
                isChecked = settings.crashReports,
                onCheckedChange = {
                    viewModel.onEvent(SecurityEvent.UpdatePrivacySettings(ConsentManager.KEY_CRASH_REPORTS, it))
                }
            )

            SettingsSwitchItem(
                title = "Third-party Analytics",
                description = "Allow third-party analytics without sharing personal data",
                isChecked = settings.thirdPartyAnalytics,
                onCheckedChange = {
                    viewModel.onEvent(SecurityEvent.UpdatePrivacySettings(ConsentManager.KEY_THIRD_PARTY, it))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}