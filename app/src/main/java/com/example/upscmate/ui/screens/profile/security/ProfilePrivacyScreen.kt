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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
fun ProfilePrivacyScreen(
    navController: NavController,
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    
    // Local state for visibility options
    var selectedVisibility by remember { mutableStateOf("friends") }
    var showRealName by remember { mutableStateOf(true) }
    var showEmail by remember { mutableStateOf(false) }
    var showBio by remember { mutableStateOf(true) }
    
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
                        "Profile Privacy",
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
                // Info card explaining profile privacy
                InfoCard(
                    title = "Control Your Profile Visibility",
                    message = "Choose who can see your profile information and what details are visible to other users.",
                    icon = Icons.Filled.Shield,
                    iconTint = ThemeConfig.AppColors.special
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Profile visibility options
                ThemedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Who can see your profile",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        
                        VisibilityOption(
                            title = "Everyone",
                            description = "Your profile is visible to all users",
                            icon = Icons.Filled.Public,
                            selected = selectedVisibility == "everyone",
                            onClick = { selectedVisibility = "everyone" }
                        )
                        
                        VisibilityOption(
                            title = "Friends Only",
                            description = "Only users you've connected with can see your profile",
                            icon = Icons.Filled.Person,
                            selected = selectedVisibility == "friends",
                            onClick = { selectedVisibility = "friends" }
                        )
                        
                        VisibilityOption(
                            title = "Study Partners",
                            description = "Only users you're studying with can see your profile",
                            icon = Icons.Filled.School,
                            selected = selectedVisibility == "partners",
                            onClick = { selectedVisibility = "partners" }
                        )
                        
                        VisibilityOption(
                            title = "Private",
                            description = "Your profile is hidden from other users",
                            icon = Icons.Filled.RemoveCircle,
                            selected = selectedVisibility == "private",
                            onClick = { selectedVisibility = "private" }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Information visibility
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
                            text = "Information Visibility",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        
                        InfoVisibilitySwitch(
                            title = "Display Real Name",
                            checked = showRealName,
                            onCheckedChange = { showRealName = it }
                        )
                        
                        InfoVisibilitySwitch(
                            title = "Show Email Address",
                            checked = showEmail,
                            onCheckedChange = { showEmail = it }
                        )
                        
                        InfoVisibilitySwitch(
                            title = "Show Bio/About Me",
                            checked = showBio,
                            onCheckedChange = { showBio = it }
                        )
                        
                        Button(
                            onClick = { 
                                val privacySettings = mapOf(
                                    "visibility" to selectedVisibility,
                                    "show_name" to showRealName.toString(),
                                    "show_email" to showEmail.toString(),
                                    "show_bio" to showBio.toString()
                                )
                                viewModel.onEvent(SecurityEvent.UpdatePrivacySettings(
                                    "profile_privacy_settings", 
                                    privacySettings.toString()
                                ))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemeConfig.AppColors.special
                            )
                        ) {
                            Text("Save Privacy Settings")
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Public profile preview info
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.getSurfaceColor(2)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Profile Preview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        
                        Text(
                            text = "This is how others will see your profile based on current settings",
                            style = MaterialTheme.typography.bodySmall,
                            color = ThemeConfig.AppColors.textSecondary
                        )
                        
                        if (selectedVisibility == "private") {
                            Text(
                                text = "Your profile is currently set to private. No information is visible to other users.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.textPrimary
                            )
                        } else {
                            Text(
                                text = buildString {
                                    append("Visible to: ")
                                    append(
                                        when (selectedVisibility) {
                                            "everyone" -> "All users"
                                            "friends" -> "Friends only"
                                            "partners" -> "Study partners"
                                            else -> "Unknown"
                                        }
                                    )
                                    append("\n\nVisible information: ")
                                    if (showRealName) append("\n• Real name") else append("\n• Username only")
                                    if (showEmail) append("\n• Email address") else append("\n• Email hidden")
                                    if (showBio) append("\n• Bio/About me") else append("\n• Bio hidden")
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.textPrimary
                            )
                        }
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
                        color = ThemeConfig.AppColors.special
                    )
                }
            }
        }
    }
}

@Composable
private fun VisibilityOption(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) ThemeConfig.AppColors.special else ThemeConfig.AppColors.textSecondary,
            modifier = Modifier
                .padding(start = 4.dp, end = 12.dp)
                .size(20.dp)
        )
        
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (selected) ThemeConfig.AppColors.special else ThemeConfig.AppColors.textPrimary
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = ThemeConfig.AppColors.textSecondary
            )
        }
    }
}

@Composable
private fun InfoVisibilitySwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.textPrimary
        )
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}