package com.example.upscmate.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import com.example.upscmate.ui.screens.study.revision.RevisionTrackerScreen
import com.example.upscmate.ui.screens.study.notes.NotesScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.type
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.practice.custom.CustomPracticeScreen
import com.example.upscmate.ui.screens.practice.daily.DailyChallengeScreen
import com.example.upscmate.ui.screens.practice.mock.MockTestScreen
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

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Study.route,
        modifier = modifier.fillMaxSize()
    ) {
        mainScreens(navController)
        practiceScreens(navController)
        studyScreens(navController)
        profileScreens(navController)
        syllabusScreens(navController)
    }
}

private fun NavGraphBuilder.mainScreens(navController: NavHostController) {
    composable(Screen.Study.route) {
        StudyScreen(navController = navController)
    }
    composable(Screen.Practice.route) {
        PracticeScreen(navController = navController)
    }
    composable(Screen.Syllabus.route) {
        SyllabusScreen(navController = navController)
    }
    composable(Screen.Preliminary.route) {
        PreliminaryScreen(navController = navController)
    }
    composable(Screen.Mains.route) {
        MainsScreen(navController = navController)
    }
    composable(Screen.Optional.route) {
        OptionalScreen(navController = navController)
    }
    composable(Screen.MainsGSI.route) { 
        MainsGSIScreen(navController = navController)
    }
    composable(Screen.MainsGSII.route) { 
        MainsGSIIScreen(navController = navController)
    }
    composable(Screen.MainsGSIII.route) { 
        MainsGSIIIScreen(navController = navController)
    }
    composable(Screen.MainsGSIV.route) { 
        MainsGSIVScreen(navController = navController)
    }
    composable(Screen.MainsEssay.route) { 
        MainsEssayScreen(navController = navController)
    }
    composable(Screen.OptionalPaperI.route) { 
        OptionalPaperIScreen(navController = navController)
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

private fun NavGraphBuilder.practiceScreens(navController: NavHostController) {
    composable(Screen.DailyChallenge.route) {
        DailyChallengeScreen(navController = navController)
    }
    composable(Screen.CustomPractice.route) {
        CustomPracticeScreen(navController = navController)
    }
    composable("${Screen.MockTest.route}/{difficulty}") {
        MockTestScreen(
            navController = navController,
            difficulty = it.arguments?.getString("difficulty") ?: "medium"
        )
    }
}

private fun NavGraphBuilder.studyScreens(navController: NavHostController) {
    composable(Screen.Notes.route) {
        NotesScreen(navController = navController)
    }
    composable(Screen.ActiveRecall.route) {
        ActiveRecallScreen(navController = navController)
    }
    composable(Screen.SpacedRepetition.route) {
        SpacedRepetitionScreen(navController = navController)
    }
    composable(Screen.MindMap.route) {
        MindMapScreen(navController = navController)
    }
    composable(Screen.Flashcards.route) {
        FlashcardsScreen(navController = navController)
    }
    composable(Screen.ResourceBank.route) {
        ResourceBankScreen(navController = navController)
    }
    composable(Screen.RevisionTracker.route) {
        RevisionTrackerScreen(navController = navController)
    }
    composable(Screen.Summarizer.route) {
        SummarizerScreen(navController = navController)
    }
    composable(Screen.PYQ.route) {
        PYQScreen(navController = navController)
    }
}

private fun NavGraphBuilder.profileScreens(navController: NavHostController) {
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

private fun NavGraphBuilder.syllabusScreens(navController: NavHostController) {
    // Preliminary routes
    composable("syllabus/preliminary") {
        PreliminaryScreen(navController = navController)
    }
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
    composable("syllabus/preliminary/csat") {
        CSATScreen(navController = navController)
    }

    // Mains routes
    composable("syllabus/mains/gs1") {
        MainsGSIScreen(navController = navController)
    }
    composable("syllabus/mains/gs2") {
        MainsGSIIScreen(navController = navController)
    }
    composable("syllabus/mains/gs3") {
        MainsGSIIIScreen(navController = navController)
    }
    composable("syllabus/mains/gs4") {
        MainsGSIVScreen(navController = navController)
    }
    composable("syllabus/mains/essay") {
        MainsEssayScreen(navController = navController)
    }
    
    // Optional routes
    composable("syllabus/optional/paper1") {
        OptionalPaperIScreen(navController = navController)
    }
    composable("syllabus/optional/paper2") {
        OptionalPaperIIScreen(navController = navController)
    }
}