package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.TextIconButton
import com.example.upscmate.ui.components.profile.SectionHeader
import com.example.upscmate.ui.components.profile.StatCard
import com.example.upscmate.ui.components.profile.StatusBadge
import com.example.upscmate.ui.components.profile.ThemedCard
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.OnboardingState
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    Timber.d("ProfileScreen composable called")
    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)
    
    // Use derived state to minimize UI updates
    val uiState by viewModel.uiState.collectAsState()
    Timber.d("ProfileScreen - uiState: $uiState")
    
    // Only collect these states if we need them (when uiState is Success)
    val onboardingState by viewModel.onboardingState.collectAsState()
    Timber.d("ProfileScreen - onboardingState: $onboardingState")
    val userProfile = if (uiState is ProfileUiState.Success) {
        viewModel.userProfile.collectAsState().value
    } else {
        null
    }
    Timber.d("ProfileScreen - userProfile: ${userProfile?.name}")
    val studyStats = if (uiState is ProfileUiState.Success) {
        viewModel.studyStats.collectAsState().value
    } else {
        null
    }
    
    // Only trigger navigation once per onboarding state change
    DisposableEffect(onboardingState) {
        if (onboardingState == OnboardingState.Required) {
            // Allow user to view profile temporarily, but will show onboarding next time
            /*
            navController.navigate("profile/onboarding") {
                launchSingleTop = true
                // Don't pop up the profile screen so we can return to it
                // popUpTo(Screen.Profile.route) { inclusive = true }
            }
            */
        }
        onDispose { }
    }

    if (uiState is ProfileUiState.Loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ThemeConfig.AppColors.focus)
        }
        return
    }

    if (uiState is ProfileUiState.Error) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = (uiState as ProfileUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = { 
                    // Don't navigate - just reload the data
                    viewModel.refreshData()
                }) {
                    Text("Try Again")
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Profile",
                        color = ThemeConfig.AppColors.focus,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor
                ),
                actions = {
                    CustomIconButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "Settings",
                        onClick = { navController.navigate(Screen.MyPreferences.route) },
                        color = ThemeConfig.AppColors.focus
                    )
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Profile Header with Streak
            item {
                ProfileHeader(
                    userName = userProfile?.name ?: "User",
                    streakDays = studyStats?.streakDays ?: 0,
                    modifier = Modifier
                )
            }

            // Stats Overview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "Study Hours",
                        value = studyStats?.studyHours.toString(),
                        icon = Icons.Default.Schedule,
                        color = ThemeConfig.AppColors.study,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Questions",
                        value = studyStats?.questionsAnswered.toString(),
                        icon = Icons.Default.Quiz,
                        color = ThemeConfig.AppColors.practice,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Tests",
                        value = studyStats?.testsCompleted.toString(),
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        color = ThemeConfig.AppColors.analysis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Progress Overview Widget
            item {
                com.example.upscmate.ui.components.common.progress.ProgressOverviewWidget(
                    onViewDetailsClick = { navController.navigate("syllabus_progress") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Profile Options
            item {
                ThemedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Settings",
                            color = ThemeConfig.AppColors.focus
                        )
                        
                        ProfileOptionButton(
                            icon = Icons.Default.Settings,
                            text = "My Preferences",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate(Screen.MyPreferences.route) }
                        )
                        ProfileOptionButton(
                            icon = Icons.Default.Analytics,
                            text = "Performance Analytics",
                            color = ThemeConfig.AppColors.analysis,
                            onClick = { navController.navigate(Screen.Analytics.route) }
                        )
                        ProfileOptionButton(
                            icon = Icons.Default.Edit,
                            text = "Edit Profile",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate(Screen.EditProfile.route) }
                        )
                        ProfileOptionButton(
                            icon = Icons.Default.NotificationsActive,
                            text = "Notifications",
                            color = ThemeConfig.AppColors.important,
                            onClick = { navController.navigate(Screen.Notifications.route) }
                        )
                        ProfileOptionButton(
                            icon = Icons.Default.Security,
                            text = "Privacy & Security",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate(Screen.Privacy.route) }
                        )
                        ProfileOptionButton(
                            icon = Icons.Default.Info,
                            text = "About",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate(Screen.About.route) }
                        )
                       // Admin Tools option - only visible to admin users
                       // In a real app, you'd check user permissions first
                       ProfileOptionButton(
                           icon = Icons.Default.Settings,
                           text = "Admin Tools",
                           color = ThemeConfig.AppColors.important,
                           onClick = { navController.navigate(Screen.AdminTools.route) }
                       )
                    }
                }
            }

            // User UPSC Details
            item {
                ThemedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "UPSC Details",
                            color = ThemeConfig.AppColors.study
                        )
                        
                        // Target exam and year
                        ProfileDetailItem(
                            label = "Target Exam",
                            value = userProfile?.examType ?: "Not set"
                        )
                        ProfileDetailItem(
                            label = "Exam Year",
                            value = userProfile?.targetYear?.toString() ?: "Not set"
                        )
                        ProfileDetailItem(
                            label = "Attempt Number",
                            value = userProfile?.attemptNumber?.toString() ?: "Not set"
                        )
                        ProfileDetailItem(
                            label = "Optional Subject",
                            value = userProfile?.optionalSubject ?: "Not set"
                        )
                        ProfileDetailItem(
                            label = "Preparation Stage",
                            value = userProfile?.preparationStage ?: "Not set"
                        )
                        
                        if (onboardingState == OnboardingState.Required) {
                            Button(
                                onClick = {
                                    navController.navigate("profile/onboarding") {
                                        launchSingleTop = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ThemeConfig.AppColors.important
                                )
                            ) {
                                Text("Complete Profile Setup")
                            }
                        } else {
                            // Show edit button
                            EditDetailsButton(onClick = {
                                navController.navigate("profile/onboarding") {
                                    launchSingleTop = true
                                }
                            })
                        }
                    }
                }
            }

            // Study Goals
            item {
                ThemedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Study Goals",
                            color = ThemeConfig.AppColors.creativity
                        )
                        
                        ProfileDetailItem(
                            label = "Daily Target",
                            value = formatStudyTime(userProfile?.dailyGoalMinutes ?: 0)
                        )
                        ProfileDetailItem(
                            label = "Weekly Target",
                            value = "${userProfile?.weeklyGoalHours ?: 0} hours"
                        )
                        
                        // Show edit button
                        EditDetailsButton(onClick = {
                            navController.navigate("profile/onboarding") {
                                launchSingleTop = true
                            }
                        })
                    }
                }
            }

            // App Info Section
            item {
                ThemedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(
                            title = "App Info",
                            color = ThemeConfig.AppColors.focus
                        )
                        
                        ProfileInfoButton(
                            text = "App Version: 1.0.0",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate(Screen.AppVersion.route) }
                        )
                        ProfileInfoButton(
                            text = "About Developer",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate(Screen.AboutDeveloper.route) }
                        )
                        ProfileInfoButton(
                            text = "Contact",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate(Screen.Contact.route) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomIconButton(
    icon: ImageVector, 
    contentDescription: String, 
    onClick: () -> Unit, 
    color: androidx.compose.ui.graphics.Color, 
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ProfileOptionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    TextIconButton(
        text = text,
        icon = icon,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = color,
        isOutlined = true
    )
}

@Composable
private fun ProfileInfoButton(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = color.copy(alpha = 0.7f)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = color.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun ProfileHeader(
    userName: String = "User", 
    streakDays: Int = 0,
    modifier: Modifier = Modifier
) {
    val focusColor = ThemeConfig.AppColors.focus
    val successColor = ThemeConfig.AppColors.success
    
    ThemedCard(
        modifier = modifier.fillMaxWidth(),
        color = focusColor.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileAvatar(
                modifier = Modifier.size(80.dp),
                backgroundColor = focusColor.copy(alpha = 0.2f),
                iconTint = focusColor
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleLarge,
                    color = focusColor,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(
                    text = "$streakDays-day streak",
                    color = successColor,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileAvatar(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    iconTint: Color
) {
    Surface(
        modifier = modifier.clip(CircleShape),
        color = backgroundColor
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Profile Picture",
            modifier = Modifier.padding(16.dp),
            tint = iconTint
        )
    }
}

@Composable
fun ProfileDetailItem(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun EditDetailsButton(
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Edit Details",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

fun formatStudyTime(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) {
        "$hours hours ${remainingMinutes} minutes"
    } else {
        "$remainingMinutes minutes"
    }
}