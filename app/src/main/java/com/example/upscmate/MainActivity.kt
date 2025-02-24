package com.example.upscmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.upscmate.ui.MainScreen
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.practice.custom.CustomPracticeScreen
import com.example.upscmate.ui.screens.practice.daily.DailyChallengeScreen
import com.example.upscmate.ui.screens.practice.mock.MockTestScreen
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
import com.example.upscmate.ui.screens.profile.SettingsScreen
import com.example.upscmate.ui.screens.profile.StatsScreen
import com.example.upscmate.ui.screens.study.StudyScreen
import com.example.upscmate.ui.screens.study.SummarizerScreen
import com.example.upscmate.ui.screens.study.resources.ResourceBankScreen
import com.example.upscmate.ui.screens.study.revision.RevisionTrackerScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.CurrentAffairsScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.EconomyScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.EnvironmentScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.GeographyScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.HistoryScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.PolityScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.PreliminaryScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.ScienceTechScreen
import com.example.upscmate.ui.theme.UPSCMateTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UPSCMateTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun AppNavigation(navController: NavHostController, onNavigateUp: () -> Unit) {
    NavHost(
        navController = navController,
        startDestination = Screen.Study.route,
        modifier = Modifier.fillMaxSize()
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
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }

        // Practice section screens
        composable("daily_challenge") {
            DailyChallengeScreen(navController = navController)
        }
        composable("custom_practice") {
            CustomPracticeScreen(navController = navController)
        }
        composable("mock_test/{difficulty}") {
            MockTestScreen(
                navController = navController,
                difficulty = it.arguments?.getString("difficulty") ?: "medium"
            )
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

        // Syllabus section screens
        composable("syllabus/preliminary") {
            PreliminaryScreen(navController = navController)
        }
        
        // Preliminary subject screens
        composable("syllabus/preliminary/history") {
            HistoryScreen(navController = navController)
        }
        composable("syllabus/preliminary/geography") {
            GeographyScreen(navController = navController)
        }
        composable("syllabus/preliminary/economy") {
            EconomyScreen(navController = navController)
        }
        composable("syllabus/preliminary/polity") {
            PolityScreen(navController = navController)
        }
        composable("syllabus/preliminary/science_tech") {
            ScienceTechScreen(navController = navController)
        }
        composable("syllabus/preliminary/environment") {
            EnvironmentScreen(navController = navController)
        }
        composable("syllabus/preliminary/current_affairs") {
            CurrentAffairsScreen(navController = navController)
        }

        composable("syllabus/mains") {
            MainsScreen(navController = navController)
        }
        composable("syllabus/optional") {
            OptionalScreen(navController = navController)
        }

        // Profile section screens
        composable(Screen.MyPreferences.route) {
            MyPreferencesScreen(navController = navController)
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
    }

}