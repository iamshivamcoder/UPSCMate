package com.example.upscmate.ui.screens.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.upscmate.BuildConfig
import com.example.upscmate.UPSCMateApplication
import com.example.upscmate.ui.components.common.buttons.CustomIconButton
import com.example.upscmate.ui.components.common.buttons.ProfileInfoButton
import com.example.upscmate.ui.components.common.buttons.ProfileOptionButton
import com.example.upscmate.ui.components.common.cards.ProfileStatCard
import com.example.upscmate.ui.components.common.cards.ProfileStatType
import com.example.upscmate.ui.components.common.dialogs.ConsentDialog
import com.example.upscmate.ui.components.profile.SectionHeader
import com.example.upscmate.ui.components.profile.StatusBadge
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.auth.AuthUiEvent
import com.example.upscmate.ui.viewmodel.auth.AuthViewModel
import com.example.upscmate.ui.viewmodel.profile.OnboardingState
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import kotlinx.coroutines.launch
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)
    val context = LocalContext.current
    val app = context.applicationContext as? UPSCMateApplication
    val consentManager = app?.consentManager
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val onboardingState by viewModel.onboardingState.collectAsStateWithLifecycle()
    val collectedProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val userProfile = if (uiState is ProfileUiState.Success) collectedProfile else null
    val studyStats by viewModel.studyStats.collectAsStateWithLifecycle()

    var showAnalyticsConsentDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    val hasAnalyticsConsent = consentManager?.hasUserConsented?.collectAsStateWithLifecycle()?.value ?: false

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val shouldRefresh = navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.get<Boolean>("refresh_profile")
                if (shouldRefresh == true) {
                    Timber.d("ProfileScreen: Refreshing on resume after edit.")
                    viewModel.refreshData()
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_profile", false)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surfaceColor),
                actions = {
                    CustomIconButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "Settings",
                        onClick = { navController.navigate(Screen.MyPreferences.route) },
                        color = ThemeConfig.AppColors.focus
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(180))
            },
            label = "profile_ui_state",
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { state ->
            when (state) {
                is ProfileUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ThemeConfig.AppColors.focus)
                    }
                }

                is ProfileUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ElevatedCard(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Button(
                                    onClick = { viewModel.refreshData() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ThemeConfig.AppColors.focus
                                    )
                                ) {
                                    Text("Try Again")
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            AnimatedVisibility(
                                visible = onboardingState == OnboardingState.Required,
                                enter = fadeIn() + slideInVertically(),
                                exit = fadeOut()
                            ) {
                                ElevatedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { navController.navigate("profile/onboarding") },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.elevatedCardColors(
                                        containerColor = ThemeConfig.AppColors.important.copy(alpha = 0.12f)
                                    ),
                                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = ThemeConfig.AppColors.important.copy(alpha = 0.18f),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Complete Profile",
                                                tint = ThemeConfig.AppColors.important,
                                                modifier = Modifier.padding(9.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 12.dp)
                                        ) {
                                            Text(
                                                text = "Complete Your Profile",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ThemeConfig.AppColors.important
                                            )
                                            Text(
                                                text = "Set up your exam target, year, and optional subject",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = ThemeConfig.AppColors.important
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            ProfileHeader(
                                userName = userProfile?.displayName?.takeIf { it.isNotBlank() } ?: "Aspirant",
                                email = userProfile?.email?.takeIf { it.isNotBlank() },
                                targetSummary = buildTargetSummary(
                                    examType = userProfile?.examType,
                                    targetYear = userProfile?.targetYear,
                                    optionalSubject = userProfile?.optionalSubject
                                ),
                                streakDays = studyStats.streakDays,
                                photoUrl = userProfile?.photoUrl,
                                isRefreshing = isRefreshing,
                                onRefresh = { viewModel.refreshData() },
                                onEditProfile = {
                                    navController.currentBackStackEntry?.savedStateHandle?.set(
                                        "refresh_profile",
                                        true
                                    )
                                    navController.navigate(Screen.EditProfile.route)
                                }
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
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
                            }
                        }

                        item {
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                ),
                                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SectionHeader(
                                        title = "Settings",
                                        color = ThemeConfig.AppColors.focus
                                    )
                                    ProfileOptionButton(
                                        icon = Icons.Default.Settings,
                                        text = "My Preferences",
                                        color = ThemeConfig.AppColors.focus,
                                        onClick = { navController.navigate(Screen.MyPreferences.route) },
                                        description = "Theme, exam target, and study goals"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ProfileOptionButton(
                                        icon = Icons.Default.Analytics,
                                        text = "Performance Analytics",
                                        color = ThemeConfig.AppColors.analysis,
                                        onClick = { navController.navigate(Screen.Analytics.route) },
                                        description = "View your progress, stats, and trends"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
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
                                        },
                                        description = "Photo, name, exam year, and optional"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ProfileOptionButton(
                                        icon = Icons.Default.NotificationsActive,
                                        text = "Notifications",
                                        color = ThemeConfig.AppColors.important,
                                        onClick = { navController.navigate(Screen.Notifications.route) },
                                        description = "Study reminders and revision alerts"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ProfileOptionButton(
                                        icon = Icons.Default.Security,
                                        text = "Privacy & Security",
                                        color = ThemeConfig.AppColors.focus,
                                        onClick = { navController.navigate(Screen.Privacy.route) },
                                        description = "Password, MFA status, export, and deletion"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ProfileOptionButton(
                                        icon = Icons.Default.Analytics,
                                        text = "Analytics Consent",
                                        color = ThemeConfig.AppColors.focus,
                                        onClick = { showAnalyticsConsentDialog = true },
                                        description = if (hasAnalyticsConsent) "Analytics are enabled" else "Analytics are disabled"
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ProfileOptionButton(
                                        icon = Icons.Default.Info,
                                        text = "About",
                                        color = ThemeConfig.AppColors.focus,
                                        onClick = { navController.navigate(Screen.About.route) }
                                    )
                                    if (BuildConfig.DEBUG) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        ProfileOptionButton(
                                            icon = Icons.Default.Settings,
                                            text = "Admin Tools",
                                            color = ThemeConfig.AppColors.important,
                                            onClick = { navController.navigate(Screen.AdminTools.route) },
                                            description = "Debug-only tools"
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                ),
                                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SectionHeader(
                                        title = "App Info",
                                        color = ThemeConfig.AppColors.focus
                                    )
                                    ProfileInfoButton(
                                        text = "App Version: ${BuildConfig.VERSION_NAME}",
                                        color = ThemeConfig.AppColors.focus,
                                        onClick = { navController.navigate(Screen.AppVersion.route) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ProfileInfoButton(
                                        text = "About Developer",
                                        color = ThemeConfig.AppColors.focus,
                                        onClick = { navController.navigate(Screen.AboutDeveloper.route) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ProfileInfoButton(
                                        text = "Contact & Support",
                                        color = ThemeConfig.AppColors.focus,
                                        onClick = { navController.navigate(Screen.Contact.route) }
                                    )
                                }
                            }
                        }

                        item {
                            OutlinedButton(
                                onClick = { showSignOutDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Sign Out",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Sign Out?") },
            text = {
                Text("Your local study progress remains saved. Sign back in anytime to sync across devices.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        authViewModel.onEvent(AuthUiEvent.SignOut)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAnalyticsConsentDialog) {
        ConsentDialog(
            onConsentResult = { consented ->
                coroutineScope.launch {
                    consentManager?.setUserConsent(consented)
                }
                showAnalyticsConsentDialog = false
                if (consented) {
                    app?.initializeAnalyticsWithConsent()
                } else {
                    app?.disableAnalytics()
                }
            }
        )
    }
}

private fun buildTargetSummary(
    examType: String?,
    targetYear: Int?,
    optionalSubject: String?
): String? {
    val parts = buildList {
        if (!examType.isNullOrBlank()) {
            add(if (targetYear != null && targetYear > 0) "$examType $targetYear" else examType)
        } else if (targetYear != null && targetYear > 0) {
            add("Target $targetYear")
        }
        if (!optionalSubject.isNullOrBlank()) {
            add(optionalSubject)
        }
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" • ")
}

@Composable
private fun ProfileHeader(
    userName: String,
    email: String?,
    targetSummary: String?,
    streakDays: Int,
    photoUrl: String?,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onEditProfile: () -> Unit
) {
    val focusColor = ThemeConfig.AppColors.focus
    val successColor = ThemeConfig.AppColors.success

    val infiniteTransition = rememberInfiniteTransition(label = "profile_refresh_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "refresh_angle"
    )

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                ProfileAvatar(
                    modifier = Modifier
                        .size(76.dp)
                        .clickable(onClick = onEditProfile),
                    backgroundColor = focusColor.copy(alpha = 0.14f),
                    iconTint = focusColor,
                    photoUrl = photoUrl
                )
                Surface(
                    shape = CircleShape,
                    color = focusColor,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable(onClick = onEditProfile)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit profile",
                        tint = Color.White,
                        modifier = Modifier.padding(5.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleLarge,
                    color = focusColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(
                    text = "$streakDays-day streak",
                    color = successColor
                )
                IconButton(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh profile",
                        tint = focusColor,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(if (isRefreshing) spinAngle else 0f)
                    )
                }
            }
            if (!email.isNullOrBlank()) {
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!targetSummary.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = focusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = targetSummary,
                        style = MaterialTheme.typography.labelMedium,
                        color = focusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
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
                color = ThemeConfig.AppColors.focus.copy(alpha = 0.35f),
                shape = CircleShape
            ),
        color = backgroundColor
    ) {
        if (!photoUrl.isNullOrBlank()) {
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