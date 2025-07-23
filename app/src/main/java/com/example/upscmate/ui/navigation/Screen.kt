package com.example.upscmate.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.ui.graphics.vector.ImageVector

// Keep the original Screen object as the source of truth
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    // Main Navigation
    object Study : Screen("study", "Study", Icons.Default.School)
    object Practice : Screen("practice", "Practice", Icons.Default.Edit)
    object Syllabus : Screen("syllabus", "Syllabus", Icons.AutoMirrored.Filled.MenuBook)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    
    // Study Features
    object Notes : Screen("notes", "Notes", Icons.Default.Book)
    object StudyTimer : Screen("study_timer", "Study Timer", Icons.Default.Timer)
    object StudyPlanner : Screen("study_planner", "Study Planner", Icons.Default.Schedule)
    object ActiveRecall : Screen("active_recall", "Active Recall", Icons.Default.Refresh)
    object PYQ : Screen("pyq", "Previous Year Papers", Icons.Default.Assessment)
    object MindMap : Screen("mind_map", "Mind Map", Icons.Default.AccountTree)
    object Flashcards : Screen("flashcards", "Flashcards", Icons.Default.Style)
    object AISearch : Screen("ai_search", "AI Search Assistant", Icons.Default.Search)
    object FocusTimer : Screen("focus_timer", "Focus Timer", Icons.Default.FormatListNumbered)

    object DailyChallenge : Screen("daily_challenge", "Daily Challenge", Icons.Default.EmojiEvents)
    object CustomPractice : Screen("custom_practice", "Custom Practice", Icons.Default.Create)
    object MockTest : Screen("mock_test", "Mock Test", Icons.AutoMirrored.Filled.Assignment)
    object AddQuestion : Screen("add_question", "Add Question", Icons.Default.Create)
    object PerformanceReview : Screen("performance_review", "Performance Review", Icons.Default.Analytics)
    object Quiz : Screen("quiz", "Quiz", Icons.Default.Quiz)
    object SpacedRepetition : Screen("spaced_repetition", "Spaced Repetition", Icons.Default.Timer)
    object Summarizer : Screen("summarizer", "AI Summarizer", Icons.Default.Summarize)
    
    // Study Tools
    object ResourceBank : Screen("resource_bank", "Resource Bank", Icons.Default.BookmarkBorder)
    object RevisionTracker : Screen("revision_tracker", "Revision Tracker", Icons.Default.Timeline)
    
    // Resource Detail
    object ResourceDetail : Screen("resource_detail", "Resource Detail", Icons.Default.Book) {
        fun createRoute(resourceId: String): String {
            return "resource_detail/$resourceId"
        }
    }
    
    // Syllabus Screens
    object Preliminary : Screen("syllabus/preliminary", "Preliminary", Icons.Default.Book)
    object Mains : Screen("syllabus/mains", "Mains", Icons.AutoMirrored.Filled.Assignment)
    object Optional : Screen("syllabus/optional", "Optional", Icons.AutoMirrored.Filled.MenuBook)
    
    // Preliminary Subjects
    object History : Screen("syllabus/preliminary/history", "History", Icons.Default.Book)
    object Geography : Screen("syllabus/preliminary/geography", "Geography", Icons.Default.Book)
    object Economy : Screen("syllabus/preliminary/economy", "Economy", Icons.Default.Book)
    object Polity : Screen("syllabus/preliminary/polity", "Polity", Icons.Default.Book)
    object ScienceTech : Screen("syllabus/preliminary/science_tech", "Science & Tech", Icons.Default.Book)
    object Environment : Screen("syllabus/preliminary/environment", "Environment", Icons.Default.Book)
    object CurrentAffairs : Screen("syllabus/preliminary/current_affairs", "Current Affairs", Icons.Default.Book)
    object CSAT : Screen("syllabus/preliminary/csat", "CSAT", Icons.Default.Book)
    
    // Mains Papers
    object MainsGSI : Screen("syllabus/mains/gs1", "General Studies I", Icons.Default.Book)
    object MainsGSII : Screen("syllabus/mains/gs2", "General Studies II", Icons.Default.Book)
    object MainsGSIII : Screen("syllabus/mains/gs3", "General Studies III", Icons.Default.Book)
    object MainsGSIV : Screen("syllabus/mains/gs4", "General Studies IV", Icons.Default.Book)
    object MainsEssay : Screen("syllabus/mains/essay", "Essay", Icons.Default.Create)
    
    // Optional Papers
    object OptionalPaperI : Screen("syllabus/optional/paper1", "Optional Paper I", Icons.Default.Book)
    object OptionalPaperII : Screen("syllabus/optional/paper2", "Optional Paper II", Icons.Default.Book)
    
    // Profile Features
    object EditProfile : Screen("edit_profile", "Edit Profile", Icons.Default.Edit)
    object Analytics : Screen("analytics", "Performance Analytics", Icons.Default.Analytics)
    object Notifications : Screen("notifications", "Notifications", Icons.Default.NotificationsActive)
    object Privacy : Screen("privacy", "Privacy & Security", Icons.Default.Security)
    object About : Screen("about", "About", Icons.Default.Info)
    object Stats : Screen("stats", "Statistics", Icons.Default.Analytics)
    object SyllabusTracker : Screen("syllabus_tracker", "Syllabus Tracker", Icons.Default.Timeline)
    object MyPreferences : Screen("my_preferences", "My Preferences", Icons.Default.Settings)
    object AppVersion : Screen("app_version", "App Version", Icons.Default.Info)
    object AboutDeveloper : Screen("about_developer", "About Developer", Icons.Default.Person)
    object Contact : Screen("contact", "Contact", Icons.Default.Email)
    object AdminTools : Screen("admin_tools", "Admin Tools", Icons.Default.Settings)

    // Privacy & Security sub-screens
    object ChangePassword : Screen("privacy/change_password", "Change Password", Icons.Default.Lock)
    object TwoFactorAuth : Screen("privacy/two_factor_auth", "Two-Factor Authentication", Icons.Default.Verified)
    object LoginHistory : Screen("privacy/login_history", "Login History", Icons.Default.History)
    object DataCollection : Screen("privacy/data_collection", "Data Collection Settings", Icons.Default.Settings)
    object DeleteAccount : Screen("privacy/delete_account", "Delete Account Data", Icons.Default.Delete)
    object ExportData : Screen("privacy/export_data", "Export Your Data", Icons.Default.Download)
    object ProfilePrivacy : Screen("privacy/profile_privacy", "Profile Privacy", Icons.Default.Person)
    object StudyPrivacy : Screen("privacy/study_privacy", "Study Progress Visibility", Icons.Default.Visibility)
    object ActivityStatus : Screen("privacy/activity_status", "Activity Status", Icons.Default.Schedule)

    // Authentication
    object Login : Screen("login", "Login", Icons.Default.Person)
    object Register : Screen("register", "Register", Icons.Default.Person)
    object ForgotPassword : Screen("forgot_password", "Forgot Password", Icons.Default.Email)

    companion object {
        val bottomNavItems = listOf(Study, Practice, Syllabus, Profile).filterNotNull()

        val preliminarySubjects = listOf(
            History, Geography, Economy, Polity,
            ScienceTech, Environment, CurrentAffairs, CSAT
        ).filterNotNull()

        val mainsPapers = listOf(
            MainsGSI, MainsGSII, MainsGSIII, MainsGSIV, MainsEssay
        ).filterNotNull()

        val optionalPapers = listOf(
            OptionalPaperI, OptionalPaperII
        ).filterNotNull()

        val studyFeatures = listOf(
            Notes, StudyTimer, StudyPlanner, ActiveRecall,
            PYQ, MindMap, Flashcards, AISearch,
            FocusTimer
        ).filterNotNull()

        val practiceFeatures = listOf(
            DailyChallenge, CustomPractice, MockTest,
            Quiz, SpacedRepetition, AddQuestion
        ).filterNotNull()

        val profileFeatures = listOf(
            EditProfile, Analytics, Notifications,
            Privacy, About, MyPreferences
        ).filterNotNull()
    }
}