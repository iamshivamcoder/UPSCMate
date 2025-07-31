package com.example.upscmate.ui.screens.profile

import android.annotation.SuppressLint
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.upscmate.UPSCMateApplication
import com.example.upscmate.ui.components.dialogs.ConsentDialog
import com.example.upscmate.ui.components.profile.ProfileStatCard
import com.example.upscmate.ui.components.profile.ProfileStatType
import com.example.upscmate.ui.components.profile.SectionHeader
import com.example.upscmate.ui.components.profile.StatCard
import com.example.upscmate.ui.components.profile.StatusBadge
import com.example.upscmate.ui.components.profile.ThemedCard
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.OnboardingState
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import kotlinx.coroutines.launch
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    Timber.d("ProfileScreen composable called")
    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)
    val context = LocalContext.current
    val app = context.applicationContext as UPSCMateApplication
    val consentManager = app.consentManager
    val coroutineScope = rememberCoroutineScope()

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

    // Move state declaration to use remember
    var showAnalyticsConsentDialog by remember { mutableStateOf(false) }

    // Observe consent state
    val hasAnalyticsConsent by consentManager.hasUserConsented.collectAsState()

    // Refresh data automatically when the screen is displayed and when we return to this screen from another screen
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val shouldRefresh = navController.currentBackStackEntry?.savedStateHandle?.get<Boolean>("refresh_profile")
                if (shouldRefresh == true) {
                    Timber.d("ProfileScreen: Refreshing on resume after edit.")
                    viewModel.refreshData()
                    navController.currentBackStackEntry?.savedStateHandle?.set("refresh_profile", false)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }


    // Only trigger navigation once per onboarding state change
    DisposableEffect(onboardingState) {
        if (onboardingState == OnboardingState.Required) {
            Timber.d("Onboarding is required - showing prompt in UI")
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
            verticalArrangement = Arrangement.spacedBy(
                androidx.compose.ui.unit.max(16.dp, 
                    (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / 40).dp)
            )
        ) {
            // Profile Header with Streak
            item {
                ProfileHeader(
                    userName = userProfile?.name ?: "User",
                    streakDays = studyStats?.streakDays ?: 0,
                    modifier = Modifier,
                    onRefresh = { viewModel.refreshData() },
                    photoUrl = userProfile?.photoUrl
                )
            }

            // Stats Overview
            item {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 120.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp), // Slightly increased height for better spacing
                    horizontalArrangement = Arrangement.spacedBy(16.dp), // More spacing
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        if (studyStats != null) {
                            ProfileStatCard(
                                statType = ProfileStatType.STUDY_HOURS,
                                studyStats = studyStats,
                                icon = Icons.Default.Schedule,
                                color = ThemeConfig.AppColors.study,
                                modifier = Modifier.fillMaxSize().padding(8.dp)
                            )
                        } else {
                            StatCard(
                                title = "Study Hours",
                                value = "-",
                                icon = Icons.Default.Schedule,
                                color = ThemeConfig.AppColors.study,
                                modifier = Modifier.fillMaxSize().padding(8.dp)
                            )
                        }
                    }
                    item {
                        if (studyStats != null) {
                            ProfileStatCard(
                                statType = ProfileStatType.QUESTIONS,
                                studyStats = studyStats,
                                icon = Icons.Default.Quiz,
                                color = ThemeConfig.AppColors.practice,
                                modifier = Modifier.fillMaxSize().padding(8.dp)
                            )
                        } else {
                            StatCard(
                                title = "Questions",
                                value = "-",
                                icon = Icons.Default.Quiz,
                                color = ThemeConfig.AppColors.practice,
                                modifier = Modifier.fillMaxSize().padding(8.dp)
                            )
                        }
                    }
                    item {
                        if (studyStats != null) {
                            ProfileStatCard(
                                statType = ProfileStatType.TESTS,
                                studyStats = studyStats,
                                icon = Icons.AutoMirrored.Filled.Assignment,
                                color = ThemeConfig.AppColors.analysis,
                                modifier = Modifier.fillMaxSize().padding(8.dp)
                            )
                        } else {
                            StatCard(
                                title = "Tests",
                                value = "-",
                                icon = Icons.AutoMirrored.Filled.Assignment,
                                color = ThemeConfig.AppColors.analysis,
                                modifier = Modifier.fillMaxSize().padding(8.dp)
                            )
                        }
                    }
                }
            }

            // Profile Options
            item {
                ThemedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium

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
                            onClick = { navController.navigate(Screen.Analytics.route) },
                            description = "View your progress, stats and analytics"
                        )
                        ProfileOptionButton(
                            icon = Icons.Default.Edit,
                            text = "Edit Profile",
                            color = ThemeConfig.AppColors.focus,
                            onClick = {
                                navController.currentBackStackEntry?.savedStateHandle?.set(
                                    "refresh_profile",
                                    true
                                )
                                navController.navigate(Screen.EditProfile.route)
                            }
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
                        // New Analytics Consent Option
                        ProfileOptionButton(
                            icon = Icons.Default.Analytics,
                            text = "Analytics Consent",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { showAnalyticsConsentDialog = true },
                            description = if (hasAnalyticsConsent) "Analytics are currently enabled" else "Analytics are currently disabled"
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

            // Show incomplete profile notification if needed
            if (onboardingState == OnboardingState.Required) {
                item {
                    ThemedCard(
                        modifier = Modifier.fillMaxWidth(),
                        color = ThemeConfig.AppColors.important.copy(alpha = 0.1f),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Complete your UPSC profile",
                                style = MaterialTheme.typography.titleMedium,
                                color = ThemeConfig.AppColors.important,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Set your exam preferences, optional subject and study goals",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.textSecondary
                            )
                            Text(
                                text = "To fully utilize the app, please set your exam type, target year, and optional subject",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.textSecondary
                            )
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
                                Text("Complete Onboarding")
                            }
                        }
                    }
                }
            }

            // App Info Section
            item {
                ThemedCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = MaterialTheme.shapes.medium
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
    if (showAnalyticsConsentDialog) {
        ConsentDialog(onConsentResult = { consented ->
            coroutineScope.launch {
                consentManager.setUserConsent(consented)
            }
            showAnalyticsConsentDialog = false
            if (consented) {
                app.initializeAnalyticsWithConsent()
            } else {
                app.disableAnalytics()
            }
        })
    }
}

@Composable
fun CustomIconButton(
    icon: ImageVector, 
    contentDescription: String, 
    onClick: () -> Unit, 
    color: Color,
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
    icon: ImageVector,
    text: String,
    color: Color,
    onClick: () -> Unit,
    description: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color
        )
        Column {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = color.copy(alpha = 0.7f)
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = color.copy(alpha = 0.5f)
                )
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = color.copy(alpha = 0.5f)
        )
    }

}

@Composable
private fun ProfileInfoButton(
    text: String,
    color: Color,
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
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
    onRefresh: () -> Unit,
    photoUrl: String? = null
) {
    val focusColor = ThemeConfig.AppColors.focus
    val successColor = ThemeConfig.AppColors.success
    
    ThemedCard(
        modifier = modifier.fillMaxWidth(),
        color = focusColor.copy(alpha = 0.03f), // Even softer background
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), // Use CardElevation type
        shape = MaterialTheme.shapes.large // More rounded corners
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp), // More adaptive padding
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileAvatar(
                modifier = Modifier.size(72.dp), // Slightly smaller for better scaling
                backgroundColor = focusColor.copy(alpha = 0.15f),
                iconTint = focusColor,
                photoUrl = photoUrl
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
                IconButton(onClick = {
                    Timber.d("Manual profile refresh requested by user")
                    onRefresh()
                }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = focusColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    iconTint: Color,
    photoUrl: String? = null
) {
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .border(
                width = 2.dp,
                color = ThemeConfig.AppColors.focus.copy(alpha = 0.3f),
                shape = CircleShape
            ),
        color = backgroundColor
    ) {
        if (photoUrl != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(photoUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile Picture",
                modifier = Modifier.padding(16.dp),
                tint = iconTint
            )
        }
    }
}