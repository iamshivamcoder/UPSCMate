package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Privacy & Security",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PrivacySection(
                    title = "Account Security",
                    icon = Icons.Default.Lock,
                    options = listOf(
                        "Change Password",
                        "Two-Factor Authentication",
                        "Login History"
                    ),
                    color = ThemeConfig.AppColors.important,
                    navController = navController
                )
            }
            
            item {
                PrivacySection(
                    title = "Data Privacy",
                    icon = Icons.Default.Security,
                    options = listOf(
                        "Data Collection Settings",
                        "Delete Account Data",
                        "Export Your Data"
                    ),
                    color = ThemeConfig.AppColors.focus,
                    navController = navController
                )
            }
            
            item {
                PrivacySection(
                    title = "Profile Visibility",
                    icon = Icons.Default.Visibility,
                    options = listOf(
                        "Profile Privacy",
                        "Study Progress Visibility",
                        "Activity Status"
                    ),
                    color = ThemeConfig.AppColors.special,
                    navController = navController
                )
            }
        }
    }
}

@Composable
private fun PrivacySection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    options: List<String>,
    color: androidx.compose.ui.graphics.Color,
    navController: NavController
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            options.forEach { option ->
                PrivacyOption(
                    text = option,
                    color = color,
                    onClick = {
                        when (option) {
                            // Account Security
                            "Change Password" -> navController.navigate(Screen.ChangePassword.route)
                            "Two-Factor Authentication" -> navController.navigate(Screen.TwoFactorAuth.route)
                            "Login History" -> navController.navigate(Screen.LoginHistory.route)
                            
                            // Data Privacy
                            "Data Collection Settings" -> navController.navigate(Screen.DataCollection.route)
                            "Delete Account Data" -> navController.navigate(Screen.DeleteAccount.route)
                            "Export Your Data" -> navController.navigate(Screen.ExportData.route)
                            
                            // Profile Visibility
                            "Profile Privacy" -> navController.navigate(Screen.ProfilePrivacy.route)
                            "Study Progress Visibility" -> navController.navigate(Screen.StudyPrivacy.route)
                            "Activity Status" -> navController.navigate(Screen.ActivityStatus.route)
                        }
                    }
                )
                if (option != options.last()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = ThemeConfig.AppColors.border.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyOption(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.textPrimary
        )
        IconButton(
            onClick = onClick
        ) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = color.copy(alpha = 0.7f)
            )
        }
    }
}