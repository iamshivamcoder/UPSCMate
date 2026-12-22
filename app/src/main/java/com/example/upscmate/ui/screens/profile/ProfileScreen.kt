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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Analytics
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.upscmate.BuildConfig
import com.example.upscmate.UPSCMateApplication
import com.example.upscmate.ui.components.common.buttons.CustomIconButton
import com.example.upscmate.ui.components.common.buttons.ProfileInfoButton
import com.example.upscmate.ui.components.common.buttons.ProfileOptionButton
import com.example.upscmate.ui.components.common.dialogs.ConsentDialog
import com.example.upscmate.ui.components.common.cards.ProfileStatCard
import com.example.upscmate.ui.components.common.cards.ProfileStatType
import com.example.upscmate.ui.components.profile.SectionHeader
import com.example.upscmate.ui.components.common.cards.StatCard
import com.example.upscmate.ui.components.profile.StatusBadge
import com.example.upscmate.ui.components.profile.ThemedCard
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.OnboardingState
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import kotlinx.coroutines.launch
import timber.log.Timber
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    Timber.d("ProfileScreen composable called")
    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)
    val context = LocalContext.current
    val app = context.applicationContext as? UPSCMateApplication
    val consentManager = app?.consentManager
    val coroutineScope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Timber.d("ProfileScreen - uiState: $uiState")

    val onboardingState by viewModel.onboardingState.collectAsStateWithLifecycle()
    Timber.d("ProfileScreen - onboardingState: $onboardingState")
    val collectedProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val userProfile = if (uiState is ProfileUiState.Success) collectedProfile else null
    Timber.d("ProfileScreen - userProfile: ${userProfile?.displayName}")
    val collectedStats by viewModel.studyStats.collectAsStateWithLifecycle()
    val studyStats = if (uiState is ProfileUiState.Success) collectedStats else null

    var showAnalyticsConsentDialog by remember { mutableStateOf(false) }
    val hasAnalyticsConsent = consentManager?.hasUserConsented?.collectAsStateWithLifecycle()?.value ?: false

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
            // Onboarding Required Banner
            if (onboardingState == OnboardingState.Required) {
                item {
                    ThemedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable { navController.navigate("profile/onboarding") },
                        color = ThemeConfig.AppColors.important.copy(alpha = 0.1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Complete Profile",
                                tint = ThemeConfig.AppColors.important,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp)
                            ) {
                                Text(
                                    text = "Complete Your Profile",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemeConfig.AppColors.important
                                )
                                Text(
                                    text = "Set up your exam preferences to personalize your experience",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            item {
                ProfileHeader(
                    userName = userProfile?.displayName ?: "User", // Changed to displayName
                    streakDays = studyStats?.streakDays ?: 0,
                    modifier = Modifier,
                    onRefresh = { viewModel.refreshData() },
                    photoUrl = userProfile?.photoUrl
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (studyStats != null) {
                        ProfileStatCard(
                            modifier = Modifier.weight(1f),
                            statType = ProfileStatType.STUDY_HOURS,
                            studyStats = studyStats,
                            icon = Icons.Default.Schedule,
                            color = ThemeConfig.AppColors.study
                        )
                        ProfileStatCard(
                            modifier = Modifier.weight(1f),
                            statType = ProfileStatType.QUESTIONS,
                            studyStats = studyStats,
                            icon = Icons.Default.Quiz,
                            color = ThemeConfig.AppColors.practice
                        )
                        ProfileStatCard(
                            modifier = Modifier.weight(1f),
                            statType = ProfileStatType.TESTS,
                            studyStats = studyStats,
                            icon = Icons.AutoMirrored.Filled.Assignment,
                            color = ThemeConfig.AppColors.analysis
                        )
                    } else {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            title = "Study Hours",
                            value = "-",
                            icon = Icons.Default.Schedule,
                            color = ThemeConfig.AppColors.study
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            title = "Questions",
                            value = "-",
                            icon = Icons.Default.Quiz,
                            color = ThemeConfig.AppColors.practice
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            title = "Tests",
                            value = "-",
                            icon = Icons.AutoMirrored.Filled.Assignment,
                            color = ThemeConfig.AppColors.analysis
                        )
                    }
                }
            }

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
                        ProfileOptionButton(
                            icon = Icons.Default.Analytics,
                            text = "Analytics Consent",
                            color = ThemeConfig.AppColors.focus,
                            onClick = { showAnalyticsConsentDialog = true },
                            description = if (hasAnalyticsConsent) "Analytics are currently enabled" else "Analytics are currently disabled"
                        )
                       if (BuildConfig.DEBUG) {
                           ProfileOptionButton(
                               icon = Icons.Default.Settings,
                               text = "Admin Tools",
                               color = ThemeConfig.AppColors.important,
                               onClick = { navController.navigate(Screen.AdminTools.route) }
                           )
                       }
                    }
                }
            }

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
                consentManager?.setUserConsent(consented)
            }
            showAnalyticsConsentDialog = false
            if (consented) {
                app?.initializeAnalyticsWithConsent()
            } else {
                app?.disableAnalytics()
            }
        })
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
        color = focusColor.copy(alpha = 0.03f),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileAvatar(
                modifier = Modifier.size(72.dp),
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