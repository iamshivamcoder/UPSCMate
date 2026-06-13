package com.example.upscmate.ui.screens.profile.security

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeviceUnknown
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.InfoCard
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.profile.ThemedCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.common.SecurityUiState
import com.example.upscmate.ui.viewmodel.common.SecurityViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginHistoryScreen(
    navController: NavController,
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Sample login history data
    val loginHistory = listOf(
        LoginEntry("Android", "New Delhi, India", System.currentTimeMillis()),
        LoginEntry("Windows", "Mumbai, India", System.currentTimeMillis() - 3 * 24 * 60 * 60 * 1000),
        LoginEntry("iOS", "Bangalore, India", System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000),
        LoginEntry("Unknown", "Chennai, India", System.currentTimeMillis() - 14 * 24 * 60 * 60 * 1000)
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Login History",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Info card explaining login history
                InfoCard(
                    title = "Recent Activities",
                    message = "Review your recent login history to ensure no unauthorized access to your account.",
                    icon = Icons.Default.History,
                    iconTint = ThemeConfig.AppColors.important
                )
                
                // Login history list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    // PERFORMANCE: Provide a unique key to LazyColumn items to prevent unnecessary re-renders
                    // and improve scrolling performance, especially when items might be reordered or filtered.
                    items(items = loginHistory, key = { it.timestamp }) { entry ->
                        LoginHistoryItem(entry)
                    }
                }
            }
            
            // Show loading indicator during operations
            if (uiState is SecurityUiState.Loading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator()
                }
            }
        }
    }
}

@Composable
private fun LoginHistoryItem(entry: LoginEntry) {
    ThemedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Device type row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = when (entry.deviceType) {
                        "Android" -> Icons.Default.Smartphone
                        "iOS" -> Icons.Default.Smartphone
                        "Windows" -> Icons.Default.DeviceUnknown
                        else -> Icons.Default.DeviceUnknown
                    },
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.important,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "${entry.deviceType} Device",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            
            // Location row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.focus,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = entry.location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ThemeConfig.AppColors.textPrimary
                )
            }
            
            // Time row
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.focus,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = formatTimestamp(entry.timestamp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ThemeConfig.AppColors.textSecondary
                )
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val date = Date(timestamp)
    val formatter = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    return formatter.format(date)
}

data class LoginEntry(
    val deviceType: String,
    val location: String,
    val timestamp: Long
)