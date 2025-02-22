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
import com.example.upscmate.navigation.RevisionTrackerScreen
import com.example.upscmate.screens.study.SummarizerScreen
import com.example.upscmate.ui.screens.Screen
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
import com.example.upscmate.ui.screens.study.MainStudyScreen
import com.example.upscmate.ui.screens.study.NotesScreen
import com.example.upscmate.ui.screens.study.TrackerScreen
import com.example.upscmate.ui.screens.syllabus.MainsGSScreen
import com.example.upscmate.ui.screens.syllabus.MainsScreen
import com.example.upscmate.ui.screens.syllabus.OptionalScreen
import com.example.upscmate.ui.screens.syllabus.PreliminaryScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsEssayScreen
import com.example.upscmate.ui.screens.syllabus.OptionalPaperScreen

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
        // Study Section
        composable(Screen.Study.route) {
            MainStudyScreen(navController)
        }

        
        composable(Screen.Notes.route) {
            NotesScreen(navController)
        }
        
        composable(Screen.ActiveRecall.route) {
            ActiveRecallScreen(navController)
        }
        
        composable(Screen.RevisionTracker.route) {
            RevisionTrackerScreen(navController)
        }
        
        composable(Screen.Summarizer.route) {
            SummarizerScreen(navController)
        }

        composable(Screen.ResourceBank.route) {
            ResourceBankScreen(navController)
        }


        
        // Practice Section
        composable(Screen.Practice.route) {
            PracticeScreen(navController)
        }

        composable(Screen.SpacedRepetition.route) {
            SpacedRepetitionScreen(navController)
        }
        
        composable(Screen.DailyChallenge.route) {
            DailyChallengeScreen(navController)
        }
        
        composable(Screen.CustomPractice.route) {
            CustomPracticeScreen(navController)
        }
        
        composable(
            route = Screen.MockTest.route + "/{difficulty}",
            arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
        ) { backStackEntry ->
            MockTestScreen(
                navController = navController,
                difficulty = backStackEntry.arguments?.getString("difficulty") ?: "medium"
            )
        }
        
        // Profile Section
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
        
        composable(Screen.MyPreferences.route) {
            MyPreferencesScreen(navController)
        }
        
        composable(Screen.EditProfile.route) {
            EditProfileScreen(navController)
        }
        
        composable(Screen.Notifications.route) {
            NotificationsScreen(navController)
        }

        composable(Screen.Privacy.route) {
            PrivacyScreen(navController)
        }

        composable(Screen.About.route) {
            AboutScreen(navController)
        }

        // Syllabus Section
        composable(Screen.Syllabus.route) {
            SyllabusScreen(
                navController = navController,
                onNavigateToStudy = { nodeId -> 
                    navController.navigate("study/$nodeId")
                }
            )
        }

        composable(Screen.Preliminary.route) {
            PreliminaryScreen(navController)
        }

        composable(Screen.Mains.route) {
            MainsScreen(navController)
        }

        composable(Screen.Optional.route) {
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

        composable("tracker") {
            TrackerScreen(navController)
        }

        // Study tracking route
        composable("study/{nodeId}") { backStackEntry ->
            val nodeId = backStackEntry.arguments?.getString("nodeId")
            // Handle nodeId here
            TrackerScreen(navController)
        }

        // composable(Screen.SyllabusTracker.route) {
        //     SyllabusTrackerScreen(navController)
        // }
    }
}