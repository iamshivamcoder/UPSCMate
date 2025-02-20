package com.example.upscmate

import ResourceBankScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.upscmate.navigation.RevisionTrackerScreen
import com.example.upscmate.screens.StatsScreen
import com.example.upscmate.screens.SyllabusTrackerScreen
import com.example.upscmate.screens.study.SummarizerScreen
import com.example.upscmate.ui.navigation.TopLevelNavigation
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.profile.AboutScreen
import com.example.upscmate.ui.screens.profile.AnalyticsScreen
import com.example.upscmate.ui.screens.profile.EditProfileScreen
import com.example.upscmate.ui.screens.profile.NotificationsScreen
import com.example.upscmate.ui.screens.profile.PrivacyScreen
import com.example.upscmate.ui.screens.profile.ProfileScreen
import com.example.upscmate.ui.screens.profile.SettingsScreen
import com.example.upscmate.ui.screens.study.BlurtMethodScreen
import com.example.upscmate.ui.screens.study.FeynmanScreen
import com.example.upscmate.ui.screens.study.MainStudyScreen
import com.example.upscmate.ui.screens.study.MindMappingScreen
import com.example.upscmate.ui.screens.study.PYQScreen
import com.example.upscmate.ui.screens.study.QuizScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
import com.example.upscmate.ui.screens.syllabus.TrackerScreen
import com.example.upscmate.ui.theme.UPSCMateTheme
import dagger.hilt.android.AndroidEntryPoint
import com.example.upscmate.ui.screens.practice.ActiveRecallScreen as PracticeActiveRecallScreen
import com.example.upscmate.ui.screens.practice.SpacedRepetitionScreen as PracticeSpacedRepetitionScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UPSCMateTheme {
                val navController = rememberNavController()
                TopLevelNavigation(navController = navController) {
                    AppNavigation(navController = navController)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Study.route,
        modifier = Modifier.fillMaxSize()
    ) {
        // Main navigation screens
        composable(Screen.Study.route) {
            MainStudyScreen(navController = navController)
        }
        composable(Screen.Practice.route) {
            PracticeScreen(navController = navController)
        }
        composable(Screen.Syllabus.route) {
            SyllabusScreen(navController = navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
        
        // Practice section screens
        composable(Screen.ActiveRecall.route) {
            PracticeActiveRecallScreen(navController = navController)
        }
        composable(Screen.SpacedRepetition.route) {
            PracticeSpacedRepetitionScreen(navController = navController)
        }
        
        // Study screens
        composable("blurt_method") {
            BlurtMethodScreen(navController = navController)
        }
        composable("feynman") {
            FeynmanScreen(navController = navController)
        }
        composable("mind_mapping") {
            MindMappingScreen(navController = navController)
        }
        composable(Screen.PYQ.route) {
            PYQScreen(navController = navController)
        }
        composable(Screen.Quiz.route) {
            QuizScreen(navController = navController)
        }
        composable(Screen.Summarizer.route) {
            Text("AI Summarizer Screen Coming Soon")
        }
        
        // Study and tracking screens
        composable(Screen.ResourceBank.route) {
            ResourceBankScreen(navController = navController)
        }
        composable(Screen.RevisionTracker.route) {
            RevisionTrackerScreen(navController = navController)
        }
        composable("study_settings") {
            SettingsScreen(navController = navController)
        }
        composable(Screen.Summarizer.route) {
            SummarizerScreen(navController = navController)
        }
        
        // Profile section screens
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
        
        // Additional syllabus screens
        composable("syllabus_tracker") {
            SyllabusTrackerScreen(navController = navController)
        }
        composable("tracker") {
            TrackerScreen(navController = navController)
        }
    }
}