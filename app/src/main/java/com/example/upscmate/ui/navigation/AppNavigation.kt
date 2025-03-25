package com.example.upscmate.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.upscmate.ui.screens.admin.AdminToolsScreen
import com.example.upscmate.ui.screens.ai.AISearchScreen
import com.example.upscmate.ui.screens.auth.AuthScreen
import com.example.upscmate.ui.screens.debug.FirebaseDebugScreenFactory
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.practice.custom.CustomPracticeScreen
import com.example.upscmate.ui.screens.practice.daily.DailyChallengeScreen
import com.example.upscmate.ui.screens.practice.mock.MockTestScreen
import com.example.upscmate.ui.screens.practice.questions.AddQuestionScreen
import com.example.upscmate.ui.screens.profile.AboutDeveloperScreen
import com.example.upscmate.ui.screens.profile.AboutScreen
import com.example.upscmate.ui.screens.profile.AnalyticsScreen
import com.example.upscmate.ui.screens.profile.AppVersionScreen
import com.example.upscmate.ui.screens.profile.ContactScreen
import com.example.upscmate.ui.screens.profile.EditProfileScreen
import com.example.upscmate.ui.screens.profile.MyPreferencesScreen
import com.example.upscmate.ui.screens.profile.NotificationsScreen
import com.example.upscmate.ui.screens.profile.PrivacyScreen
import com.example.upscmate.ui.screens.profile.ProfileOnboardingScreen
import com.example.upscmate.ui.screens.profile.ProfileScreen
import com.example.upscmate.ui.screens.profile.StatsScreen
import com.example.upscmate.ui.screens.profile.security.ActivityStatusScreen
import com.example.upscmate.ui.screens.profile.security.ChangePasswordScreen
import com.example.upscmate.ui.screens.profile.security.DataCollectionScreen
import com.example.upscmate.ui.screens.profile.security.DeleteAccountScreen
import com.example.upscmate.ui.screens.profile.security.ExportDataScreen
import com.example.upscmate.ui.screens.profile.security.LoginHistoryScreen
import com.example.upscmate.ui.screens.profile.security.ProfilePrivacyScreen
import com.example.upscmate.ui.screens.profile.security.StudyPrivacyScreen
import com.example.upscmate.ui.screens.profile.security.TwoFactorAuthScreen
import com.example.upscmate.ui.screens.study.StudyScreen
import com.example.upscmate.ui.screens.study.SummarizerScreen
import com.example.upscmate.ui.screens.study.flashcards.AIFlashcardGeneratorScreen
import com.example.upscmate.ui.screens.study.flashcards.FlashcardsScreen
import com.example.upscmate.ui.screens.study.flashcards.LeaderboardScreen
import com.example.upscmate.ui.screens.study.focus.FocusTimerScreen
import com.example.upscmate.ui.screens.study.mindmap.MindMapScreen
import com.example.upscmate.ui.screens.study.notes.NotesScreen
import com.example.upscmate.ui.screens.study.pyq.PYQScreen
import com.example.upscmate.ui.screens.study.recall.ActiveRecallScreen
import com.example.upscmate.ui.screens.study.resources.ResourceBankScreen
import com.example.upscmate.ui.screens.study.resources.ResourceDetailScreen
import com.example.upscmate.ui.screens.study.revision.RevisionTrackerScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsSubjectScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalSubjectScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.PreliminaryScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.PreliminarySubjectScreen
import com.example.upscmate.ui.screens.syllabus.progress.SyllabusProgressScreen
import com.example.upscmate.ui.screens.syllabus.topic.TopicDetailScreen
import com.example.upscmate.ui.viewmodel.auth.AuthUiState
import com.example.upscmate.ui.viewmodel.auth.AuthViewModel
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import timber.log.Timber

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState = authViewModel.uiState.collectAsState().value
    val isAuthenticated = authState is AuthUiState.Success

    // Debug logging for authentication state
    LaunchedEffect(authState) {
        when (authState) {
            is AuthUiState.Success -> Timber.d("Auth state: Success - User: ${authState.user.name}")
            is AuthUiState.Loading -> Timber.d("Auth state: Loading")
            is AuthUiState.Error -> Timber.d("Auth state: Error - ${authState.message}")
            is AuthUiState.Initial -> Timber.d("Auth state: Initial")
        }
    }

    NavHost(
        navController = navController,
        startDestination = "auth_graph",
        modifier = modifier.fillMaxSize()
    ) {
        authScreens(navController)

        // These main navigation screens should ALWAYS be registered
        // to ensure bottom navigation works properly
        composable(Screen.Study.route) {
            if (isAuthenticated) {
                StudyScreen(navController = navController)
            } else {
                // Redirect to auth if not authenticated
                LaunchedEffect(Unit) {
                    navController.navigate("auth_graph") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }
        composable(Screen.Practice.route) {
            if (isAuthenticated) {
                PracticeScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("auth_graph") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }
        composable(Screen.Syllabus.route) {
            if (isAuthenticated) {
                SyllabusScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("auth_graph") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }
        composable(Screen.Profile.route) {
            Timber.d("Profile route composable called - isAuthenticated: $isAuthenticated")
            if (isAuthenticated) {
                Timber.d("Navigating to Profile Screen")
                val profileViewModel: ProfileViewModel = hiltViewModel()
                val onboardingState = profileViewModel.onboardingState.collectAsState().value

                LaunchedEffect(onboardingState) {
                    if (onboardingState == ProfileViewModel.OnboardingState.Required) {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route
                        if (currentRoute != "profile/onboarding") {
                            Timber.d("Onboarding required, redirecting to onboarding screen")
                            // Don't add a delay - we already know onboarding is required
                            // Check again before navigating
                            if (profileViewModel.onboardingState.value == ProfileViewModel.OnboardingState.Required) {
                                navController.navigate("profile/onboarding") {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }

                ProfileScreen(
                    navController = navController,
                    viewModel = profileViewModel
                )
            } else {
                Timber.d("User not authenticated, redirecting from Profile to auth_graph")
                LaunchedEffect(Unit) {
                    navController.navigate("auth_graph") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }

        if (isAuthenticated) {
            // Only include other protected screens if authenticated
            practiceScreens(navController)
            studyScreens(navController)
            profileScreens(navController)
            syllabusScreens(navController)
            composable("debug/firebase") {
                FirebaseDebugScreenFactory()
            }
        }
    }
}

private fun NavGraphBuilder.authScreens(
    navController: NavHostController
) {
    composable("auth_graph") {
        AuthScreen(
            onSignedIn = {
                // Navigate to main screen and clear backstack
                navController.navigate(Screen.Study.route) {
                    popUpTo("auth_graph") { inclusive = true }
                }
            }
        )
    }
}

private fun NavGraphBuilder.studyScreens(
    navController: NavHostController
) {
    // Basic study screens
    composable(Screen.Notes.route) {
        NotesScreen(navController = navController)
    }

    // Resource Bank with deep linking support
    composable(
        route = "${Screen.ResourceBank.route}?category={category}&subject={subject}&type={type}",
        arguments = listOf(
            navArgument("category") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("subject") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("type") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { entry ->
        ResourceBankScreen(
            navController = navController,
            category = entry.arguments?.getString("category"),
            subject = entry.arguments?.getString("subject"),
            type = entry.arguments?.getString("type")
        )
    }

    // Resource Detail Screen
    composable(
        route = "resource_detail/{resourceId}",
        arguments = listOf(
            navArgument("resourceId") {
                type = NavType.StringType
            }
        )
    ) {
        ResourceDetailScreen(
            navController = navController
        )
    }

    // Other study screens
    composable(Screen.ActiveRecall.route) {
        ActiveRecallScreen(navController = navController)
    }
    composable(Screen.Flashcards.route) {
        FlashcardsScreen(navController = navController)
    }

    // AI Flashcard Generator route
    composable(
        route = "flashcards/ai-generator",
        arguments = listOf()
    ) {
        AIFlashcardGeneratorScreen(
            navController = navController
        )
    }

    // AI Flashcard Generator route with source text parameter
    composable(
        route = "flashcards/ai-generator?sourceText={sourceText}",
        arguments = listOf(
            navArgument("sourceText") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { entry ->
        val sourceText = entry.arguments?.getString("sourceText")
        AIFlashcardGeneratorScreen(
            navController = navController,
            initialText = sourceText
        )
    }

    // AI Flashcard Generator route with deck ID
    composable(
        route = "flashcards/ai-generator/{deckId}",
        arguments = listOf(
            navArgument("deckId") {
                type = NavType.LongType
                defaultValue = 0L
            }
        )
    ) { entry ->
        val deckId = entry.arguments?.getLong("deckId") ?: 0L
        AIFlashcardGeneratorScreen(
            navController = navController
        )
    }

    // Flashcard Leaderboard
    composable("flashcards/leaderboard") {
        LeaderboardScreen(
            navController = navController
        )
    }

    composable(Screen.PYQ.route) {
        PYQScreen(navController = navController)
    }
    composable(Screen.MindMap.route) {
        MindMapScreen(navController = navController)
    }
    composable(Screen.RevisionTracker.route) {
        RevisionTrackerScreen(navController = navController)
    }
    composable(Screen.Summarizer.route) {
        SummarizerScreen(navController = navController)
    }
    composable(Screen.FocusTimer.route) {
        FocusTimerScreen(onDismiss = { navController.navigateUp() })
    }
    composable(Screen.OptionalPaperII.route) {
        OptionalSubjectScreen(navController = navController, subjectId = 22L) 
    }
    composable(Screen.CSAT.route) {
        PreliminarySubjectScreen(subjectId = 8L, navController = navController) // CSAT
    }
    // AI Features
    composable(Screen.AISearch.route) {
        AISearchScreen(
            navigateBack = { navController.navigateUp() }
        )
    }

    // Mind Map generator from source text
    composable(
        route = "mindmap/generate?sourceText={sourceText}",
        arguments = listOf(
            navArgument("sourceText") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { entry ->
        val sourceText = entry.arguments?.getString("sourceText")
        MindMapScreen(
            navController = navController,
            initialText = sourceText
        )
    }
}

private fun NavGraphBuilder.practiceScreens(
    navController: NavHostController
) {
    composable(Screen.DailyChallenge.route) {
        DailyChallengeScreen(navController = navController)
    }
    composable(Screen.CustomPractice.route) {
        CustomPracticeScreen(navController = navController)
    }
    composable(
        route = "${Screen.MockTest.route}/{difficulty}",
        arguments = listOf(
            navArgument("difficulty") {
                type = NavType.StringType
                defaultValue = "medium"
            }
        )
    ) { entry ->
        MockTestScreen(
            navController = navController,
            difficulty = entry.arguments?.getString("difficulty") ?: "medium"
        )
    }
    composable(Screen.AddQuestion.route) {
        AddQuestionScreen(navController = navController)
    }
    composable(Screen.SpacedRepetition.route) {
        com.example.upscmate.ui.screens.practice.recall.SpacedRepetitionScreen(navController = navController)
    }
}

private fun NavGraphBuilder.profileScreens(
    navController: NavHostController
) {
    // Debug logging - profile screens function called
    Timber.d("profileScreens function called")
    composable(Screen.EditProfile.route) {
        EditProfileScreen(navController = navController)
    }
    composable("profile/onboarding") {
        ProfileOnboardingScreen(navController = navController)
    }
    composable(Screen.Analytics.route) {
        AnalyticsScreen(navController = navController)
    }
    composable(Screen.Stats.route) {
        StatsScreen(navController = navController)
    }
    composable(Screen.Notifications.route) {
        NotificationsScreen(navController = navController)
    }
    composable(Screen.Privacy.route) {
        PrivacyScreen(navController = navController)
    }
    composable(Screen.About.route) {
        AboutScreen(navController = navController)
    }
    composable(Screen.AppVersion.route) {
        AppVersionScreen(navController = navController)
    }
    composable(Screen.AboutDeveloper.route) {
        AboutDeveloperScreen(navController = navController)
    }
    composable(Screen.Contact.route) {
        ContactScreen(navController = navController)
    }
    composable(Screen.MyPreferences.route) {
        MyPreferencesScreen(navController = navController)
    }
    composable(Screen.AdminTools.route) {
       AdminToolsScreen(navController = navController)
   }
   // Security & Privacy screens
   composable(Screen.ChangePassword.route) {
       ChangePasswordScreen(navController = navController)
   }
   composable(Screen.TwoFactorAuth.route) {
       TwoFactorAuthScreen(navController = navController)
   }
   composable(Screen.LoginHistory.route) {
       LoginHistoryScreen(navController = navController)
   }
   composable(Screen.DataCollection.route) {
       DataCollectionScreen(navController = navController)
   }
   composable(Screen.DeleteAccount.route) {
       DeleteAccountScreen(navController = navController)
   }
   composable(Screen.ExportData.route) {
       ExportDataScreen(navController = navController)
   }
   composable(Screen.ProfilePrivacy.route) {
       ProfilePrivacyScreen(navController = navController)
   }
   composable(Screen.StudyPrivacy.route) {
       StudyPrivacyScreen(navController = navController)
   }
   composable(Screen.ActivityStatus.route) {
       ActivityStatusScreen(navController = navController)
   }
}

private fun NavGraphBuilder.syllabusScreens(
    navController: NavHostController
) {
    // Progress screen
    composable("syllabus_progress") {
        SyllabusProgressScreen(navController = navController)
    }

    // Topic Detail Screen
    composable(
        route = "topic_detail/{topicId}",
        arguments = listOf(
            navArgument("topicId") {
                type = NavType.LongType
            }
        )
    ) { entry ->
        val topicId = entry.arguments?.getLong("topicId") ?: return@composable
        TopicDetailScreen(
            topicId = topicId,
            onBackClick = { navController.navigateUp() }
        )
    }

    // Subject detail screen with topic progress
    composable(
        route = "subject_detail/{subjectId}",
        arguments = listOf(
            navArgument("subjectId") {
                type = NavType.LongType
                defaultValue = 1L
            }
        )
    ) { entry ->
        // Determine the subject type based on ID range and use the appropriate screen
        val subjectId = entry.arguments?.getLong("subjectId") ?: 1L

        when (// Preliminary subjects have IDs 1-10
            subjectId) {
            in 1L..10L -> {
                PreliminarySubjectScreen(
                    subjectId = subjectId,
                    navController = navController,
                )
            }
            // Mains subjects have IDs 11-20
            in 11L..20L -> {
                MainsSubjectScreen(
                    subjectId = subjectId,
                    navController = navController
                )
            }
            // Optional subjects have IDs 21-30
            else -> {
                OptionalSubjectScreen(
                    subjectId = subjectId,
                    navController = navController
                )
            }
        }
    }

    // Preliminary screens
    composable(Screen.Preliminary.route) {
        PreliminaryScreen(navController = navController)
    }

    Screen.preliminarySubjects.forEach { screen ->
        composable(screen.route) {
            // Use subject ID based on screen
            val subjectId = when (screen) {
                Screen.History -> 1L
                Screen.Geography -> 2L
                Screen.Economy -> 4L
                Screen.Polity -> 3L
                Screen.ScienceTech -> 6L
                Screen.Environment -> 5L
                Screen.CurrentAffairs -> 7L
                Screen.CSAT -> 8L
                else -> 1L
            }
            PreliminarySubjectScreen(subjectId = subjectId, navController = navController)
        }
    }

    // Mains screens
    composable(Screen.Mains.route) {
        MainsScreen(navController = navController)
    }
    Screen.mainsPapers.forEach { screen ->
        composable(screen.route) {
            // Use subject ID based on screen
            val subjectId = when (screen) {
                Screen.MainsGSI -> 11L
                Screen.MainsGSII -> 12L
                Screen.MainsGSIII -> 13L
                Screen.MainsGSIV -> 14L
                Screen.MainsEssay -> 15L
                else -> 11L
            }
            MainsSubjectScreen(subjectId = subjectId, navController = navController)
        }
    }

    // Optional papers
    composable(Screen.Optional.route) {
        OptionalScreen(navController = navController)
    }
    Screen.optionalPapers.forEach { screen ->
        composable(screen.route) {
            // Use subject ID based on screen
            val subjectId = when (screen) {
                Screen.OptionalPaperI -> 21L
                Screen.OptionalPaperII -> 22L
                else -> 21L
            }
            OptionalSubjectScreen(subjectId = subjectId, navController = navController)
        }
    }
}