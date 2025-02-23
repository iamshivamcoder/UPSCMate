package com.example.upscmate.ui.navigation

import ResourceBankScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.screens.study.RevisionTrackerScreen
import com.example.upscmate.ui.screens.study.SummarizerScreen
import com.example.upscmate.ui.screens.practice.ActiveRecallScreen
import com.example.upscmate.ui.screens.practice.CustomPracticeScreen
import com.example.upscmate.ui.screens.practice.DailyChallengeScreen
import com.example.upscmate.ui.screens.practice.MockTestScreen
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.practice.SpacedRepetitionScreen
import com.example.upscmate.ui.screens.profile.AboutScreen
import com.example.upscmate.ui.screens.profile.EditProfileScreen
import com.example.upscmate.ui.screens.profile.MyPreferencesScreen
import com.example.upscmate.ui.screens.profile.NotificationsScreen
import com.example.upscmate.ui.screens.profile.PrivacyScreen
import com.example.upscmate.ui.screens.profile.ProfileScreen
import com.example.upscmate.ui.screens.study.StudyScreen
import com.example.upscmate.ui.screens.study.NotesScreen
import com.example.upscmate.ui.screens.study.TrackerScreen
import com.example.upscmate.ui.screens.syllabus.MainsGSScreen
import com.example.upscmate.ui.screens.syllabus.MainsScreen
import com.example.upscmate.ui.screens.syllabus.OptionalScreen
import com.example.upscmate.ui.screens.syllabus.PreliminaryScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsEssayScreen
import com.example.upscmate.ui.screens.syllabus.OptionalPaperScreen
import com.example.upscmate.ui.screens.study.flashcards.FlashcardsScreen
import com.example.upscmate.ui.screens.study.mindmap.MindMapScreen

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Study.route,
        modifier = modifier
    ) {
        // Main sections
        composable(Screen.Study.route) {
            StudyScreen(navController)
        }
        composable(Screen.Practice.route) {
            PracticeScreen(navController)
        }
        composable(Screen.Syllabus.route) {
            SyllabusScreen(navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }

        // Practice section
        composable("daily_challenge") {
            DailyChallengeScreen(navController)
        }
        composable("custom_practice") {
            CustomPracticeScreen(navController)
        }
        composable(
            "mock_test/{difficulty}",
            arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
        ) { backStackEntry ->
            MockTestScreen(
                navController = navController,
                difficulty = backStackEntry.arguments?.getString("difficulty") ?: "medium"
            )
        }

        // Study section
        composable("tracker") {
            TrackerScreen(navController)
        }
        composable("notes") {
            NotesScreen(navController)
        }
        composable(Screen.MindMap.route) {
            MindMapScreen(navController)
        }
        
        composable(Screen.ActiveRecall.route) {
            ActiveRecallScreen(navController)
        }

        composable(Screen.RevisionTracker.route) {
            RevisionTrackerScreen(navController)

        }
        composable(Screen.ResourceBank.route) {
            ResourceBankScreen(navController)
        }
        composable("spaced_repetition") {
            SpacedRepetitionScreen(navController)
        }
        composable("summarizer") {
            SummarizerScreen(navController)
        }

        // Profile section
        composable("edit_profile") {
            EditProfileScreen(navController)
        }
        composable("preferences") {
            MyPreferencesScreen(navController)
        }
        composable("notifications") {
            NotificationsScreen(navController)
        }
        composable("privacy") {
            PrivacyScreen(navController)
        }
        composable("about") {
            AboutScreen(navController)
        }

        // Syllabus section
        composable("syllabus/preliminary") {
            PreliminaryScreen(navController)
        }
        composable("syllabus/mains") {
            MainsScreen(navController)
        }
        composable("syllabus/optional") {
            OptionalScreen(navController)
        }

        // Mains sub-sections
        composable(Screen.MainsGSI.route) {
            MainsGSScreen(
                navController = navController,
                paperTitle = "General Studies I"
            )
        }

        composable(Screen.MainsGSII.route) {
            MainsGSScreen(
                navController = navController,
                paperTitle = "General Studies II"
            )
        }

        composable(Screen.MainsGSIII.route) {
            MainsGSScreen(
                navController = navController,
                paperTitle = "General Studies III"
            )
        }

        composable(Screen.MainsGSIV.route) {
            MainsGSScreen(
                navController = navController,
                paperTitle = "General Studies IV"
            )
        }

        composable(Screen.MainsEssay.route) {
            MainsEssayScreen(navController)
        }

        // Optional sub-sections
        composable(Screen.OptionalPaperI.route) {
            OptionalScreen(navController)
        }

        composable(Screen.OptionalPaperII.route) {
            OptionalScreen(navController)
        }

        // Study tracking route
        composable("study/{nodeId}") { backStackEntry ->
            val nodeId = backStackEntry.arguments?.getString("nodeId")
            // Handle nodeId here
            TrackerScreen(navController)
        }

        // Study Features
        composable(Screen.ActiveRecall.route) {
            ActiveRecallScreen(navController)
        }
        
        composable(Screen.MindMap.route) {
            MindMapScreen(navController)
        }
        
        composable(Screen.Flashcards.route) {
            FlashcardsScreen(navController)
        }
        
        // composable(Screen.SyllabusTracker.route) {
        //     SyllabusTrackerScreen(navController)
        // }
    }
}