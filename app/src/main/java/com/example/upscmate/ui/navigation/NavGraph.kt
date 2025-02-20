package com.example.upscmate.ui.navigation

import ResourceBankScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.upscmate.navigation.RevisionTrackerScreen
import com.example.upscmate.screens.StatsScreen
import com.example.upscmate.screens.study.SummarizerScreen
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.screens.practice.ActiveRecallScreen
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.practice.SpacedRepetitionScreen
import com.example.upscmate.ui.screens.profile.AboutScreen
import com.example.upscmate.ui.screens.profile.AnalyticsScreen
import com.example.upscmate.ui.screens.profile.EditProfileScreen
import com.example.upscmate.ui.screens.profile.NotificationsScreen
import com.example.upscmate.ui.screens.profile.PrivacyScreen
import com.example.upscmate.ui.screens.profile.ProfileScreen
import com.example.upscmate.ui.screens.study.MainStudyScreen
import com.example.upscmate.ui.screens.study.PYQScreen
import com.example.upscmate.ui.screens.study.QuizScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen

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
        composable(route = Screen.Study.route) {
            MainStudyScreen(navController)
        }

        
        composable(Screen.ActiveRecall.route) {
            ActiveRecallScreen(navController)
        }
        
        composable(Screen.PYQ.route) {
            PYQScreen(navController)
        }
        
        composable(Screen.Quiz.route) {
            QuizScreen(navController)
        }
        
        composable(Screen.Summarizer.route) {
            SummarizerScreen(navController)
        }

        composable(Screen.ResourceBank.route) {
            ResourceBankScreen(navController)
        }

        composable(Screen.RevisionTracker.route) {
            RevisionTrackerScreen(navController)
        }
        
        // Practice Section
        composable(Screen.Practice.route) {
            PracticeScreen(navController)
        }

        composable(Screen.ActiveRecall.route) {
            ActiveRecallScreen(navController)
        }

        composable(Screen.SpacedRepetition.route) {
            SpacedRepetitionScreen(navController)
        }
        
        // Profile Section
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
        
        composable(Screen.Analytics.route) {
            AnalyticsScreen(navController)
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(navController)
        }
        
        // Practice Section
        composable(Screen.Practice.route) {
            PracticeScreen(navController)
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

        composable(Screen.Stats.route) {
            StatsScreen(navController)
        }

        // Syllabus Section
        composable(Screen.Syllabus.route) {
            SyllabusScreen(navController)
        }
    }
}