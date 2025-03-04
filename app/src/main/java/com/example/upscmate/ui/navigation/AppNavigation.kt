package com.example.upscmate.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import com.example.upscmate.ui.screens.study.mindmap.MindMapScreen
import com.example.upscmate.ui.screens.study.revision.RevisionTrackerScreen
import com.example.upscmate.ui.screens.study.notes.NotesScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusProgressScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.type
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.upscmate.navigation.AppNavigator
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.practice.custom.CustomPracticeScreen
import com.example.upscmate.ui.screens.practice.daily.DailyChallengeScreen
import com.example.upscmate.ui.screens.practice.mock.MockTestScreen
import com.example.upscmate.ui.screens.practice.questions.AddQuestionScreen
import com.example.upscmate.ui.screens.practice.recall.SpacedRepetitionScreen
import com.example.upscmate.ui.screens.practice.review.PerformanceReviewScreen
import com.example.upscmate.ui.screens.profile.AboutDeveloperScreen
import com.example.upscmate.ui.screens.profile.AboutScreen
import com.example.upscmate.ui.screens.profile.AnalyticsScreen
import com.example.upscmate.ui.screens.profile.AppVersionScreen
import com.example.upscmate.ui.screens.profile.ContactScreen
import com.example.upscmate.ui.screens.profile.EditProfileScreen
import com.example.upscmate.ui.screens.profile.MyPreferencesScreen
import com.example.upscmate.ui.screens.profile.NotificationsScreen
import com.example.upscmate.ui.screens.profile.PrivacyScreen
import com.example.upscmate.ui.screens.profile.ProfileScreen
import com.example.upscmate.ui.screens.profile.StatsScreen
import com.example.upscmate.ui.screens.study.StudyScreen
import com.example.upscmate.ui.screens.study.SummarizerScreen
import com.example.upscmate.ui.screens.study.flashcards.FlashcardsScreen
import com.example.upscmate.ui.screens.study.mindmap.MindMapScreen
import com.example.upscmate.ui.screens.study.pyq.PYQScreen
import com.example.upscmate.ui.screens.study.recall.ActiveRecallScreen
import com.example.upscmate.ui.screens.study.resources.ResourceBankScreen
import com.example.upscmate.ui.screens.study.revision.RevisionTrackerScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsGSIScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsGSIIScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsGSIIIScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsGSIVScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsEssayScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalPaperIScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalPaperIIScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.CSATScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.CurrentAffairsScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.EconomyScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.EnvironmentScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.GeographyScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.HistoryScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.PreliminaryScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.PolityScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.ScienceTechScreen
import com.example.upscmate.ui.screens.study.resources.ResourceDetailScreen
import com.example.upscmate.ui.screens.syllabus.SubjectDetailScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navigationManager = rememberNavigationManager(navController)
    
    NavHost(
        navController = navController,
        startDestination = Screen.Study.route,
        modifier = modifier.fillMaxSize()
    ) {
        mainScreens(navController, navigationManager)
        practiceScreens(navController, navigationManager)
        studyScreens(navController, navigationManager)
        profileScreens(navController, navigationManager)
        syllabusScreens(navController, navigationManager)
    }
}

private fun NavGraphBuilder.mainScreens(
    navController: NavHostController,
    navigationManager: NavigationManager
) {
    // Main navigation screens
    composable(Screen.Study.route) {
        StudyScreen(navController = navController)
    }
    composable(Screen.Practice.route) {
        PracticeScreen(navController = navController)
    }
    composable(Screen.Syllabus.route) {
        SyllabusScreen(navController = navController)
    }
}

private fun NavGraphBuilder.studyScreens(
    navController: NavHostController,
    navigationManager: NavigationManager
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
    composable(Screen.OptionalPaperII.route) { 
        OptionalPaperIIScreen(navController = navController)
    }
    composable(Screen.CSAT.route) {
        CSATScreen(navController = navController)
    }
    composable(Screen.Profile.route) {
        ProfileScreen(navController = navController)
    }
}

private fun NavGraphBuilder.practiceScreens(
    navController: NavHostController,
    navigationManager: NavigationManager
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
}

private fun NavGraphBuilder.profileScreens(
    navController: NavHostController,
    navigationManager: NavigationManager
) {
    composable(Screen.Profile.route) {
        ProfileScreen(navController = navController)
    }
    composable(Screen.EditProfile.route) {
        EditProfileScreen(navController = navController)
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
}

private fun NavGraphBuilder.syllabusScreens(
    navController: NavHostController,
    navigationManager: NavigationManager
) {
    // Progress screen
    composable("syllabus_progress") {
        SyllabusProgressScreen(navController = navController)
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
        SubjectDetailScreen(
            subjectId = entry.arguments?.getLong("subjectId") ?: 1L,
            navController = navController,
            navigator = AppNavigator(navController)
        )
    }

    // Preliminary screens
    composable(Screen.Preliminary.route) {
        PreliminaryScreen(navController = navController)
    }
    
    Screen.preliminarySubjects.forEach { screen ->
        composable(screen.route) {
            when (screen) {
                Screen.History -> HistoryScreen(navController = navController)
                Screen.Geography -> GeographyScreen(navController = navController)
                Screen.Economy -> EconomyScreen(navController = navController)
                Screen.Polity -> PolityScreen(navController = navController)
                Screen.ScienceTech -> ScienceTechScreen(navController = navController)
                Screen.Environment -> EnvironmentScreen(navController = navController)
                Screen.CurrentAffairs -> CurrentAffairsScreen(navController = navController)
                Screen.CSAT -> CSATScreen(navController = navController)
                else -> {}
            }
        }
    }
    
    // Mains screens
    Screen.mainsPapers.forEach { screen ->
        composable(screen.route) {
            when (screen) {
                Screen.MainsGSI -> MainsGSIScreen(navController = navController)
                Screen.MainsGSII -> MainsGSIIScreen(navController = navController)
                Screen.MainsGSIII -> MainsGSIIIScreen(navController = navController)
                Screen.MainsGSIV -> MainsGSIVScreen(navController = navController)
                Screen.MainsEssay -> MainsEssayScreen(navController = navController)
                else -> {}
            }
        }
    }
    
    // Optional papers
    Screen.optionalPapers.forEach { screen ->
        composable(screen.route) {
            when (screen) {
                Screen.OptionalPaperI -> OptionalPaperIScreen(navController = navController)
                Screen.OptionalPaperII -> OptionalPaperIIScreen(navController = navController)
                else -> {}
            }
        }
    }
}