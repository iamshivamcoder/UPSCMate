package com.example.upscmate.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    // Main Navigation
    object Study : Screen(
        route = "study",
        title = "Study",
        icon = Icons.Default.School
    )
    
    object Practice : Screen(
        route = "practice",
        title = "Practice",
        icon = Icons.Default.Edit
    )
    
    object Syllabus : Screen(
        route = "syllabus",
        title = "Syllabus",
        icon = Icons.AutoMirrored.Filled.MenuBook
    )
    
    object Profile : Screen(
        route = "profile",
        title = "Profile",
        icon = Icons.Default.Person
    )
    
    // Study Features
    object Notes : Screen(
        route = "notes",
        title = "Notes",
        icon = Icons.Default.Book
    )

    object StudyTimer : Screen(
        route = "study_timer",
        title = "Study Timer",
        icon = Icons.Default.Timer
    )

    object StudyPlanner : Screen(
        route = "study_planner",
        title = "Study Planner",
        icon = Icons.Default.Schedule
    )
    
    object ActiveRecall : Screen(
        route = "active_recall",
        title = "Active Recall",
        icon = Icons.Default.Refresh
    )
    
    object PYQ : Screen(
        route = "pyq",
        title = "Previous Year Papers",
        icon = Icons.Default.Assessment
    )
    
    object MindMap : Screen(
        route = "mind_map",
        title = "Mind Map",
        icon = Icons.Default.AccountTree
    )
    
    object Flashcards : Screen(
        route = "flashcards",
        title = "Flashcards",
        icon = Icons.Default.Style
    )
    
    // Practice Features
    object DailyChallenge : Screen(
        route = "daily_challenge",
        title = "Daily Challenge",
        icon = Icons.Default.EmojiEvents
    )

    object CustomPractice : Screen(
        route = "custom_practice",
        title = "Custom Practice",
        icon = Icons.Default.Create
    )

    object MockTest : Screen(
        route = "mock_test",
        title = "Mock Test",
        icon = Icons.Default.Assignment
    )

    object PerformanceReview : Screen(
        route = "performance_review",
        title = "Performance Review",
        icon = Icons.Default.Analytics
    )
    
    object Quiz : Screen(
        route = "quiz",
        title = "Quiz",
        icon = Icons.Default.Quiz
    )
    
    object SpacedRepetition : Screen(
        route = "spaced_repetition",
        title = "Spaced Repetition",
        icon = Icons.Default.Timer
    )
    
    object Summarizer : Screen(
        route = "summarizer",
        title = "AI Summarizer",
        icon = Icons.Default.Summarize
    )

    object ResourceBank : Screen(
        route = "resource_bank",
        title = "Resource Bank",
        icon = Icons.Default.BookmarkBorder
    )

    object RevisionTracker : Screen(
        route = "revision_tracker",
        title = "Revision Tracker",
        icon = Icons.Default.Timeline
    )
    
    object EditProfile : Screen(
        route = "edit_profile",
        title = "Edit Profile",
        icon = Icons.Default.Edit
    )

    object Analytics : Screen(
        route = "analytics",
        title = "Performance Analytics",
        icon = Icons.Default.Analytics
    )

    object Notifications : Screen(
        route = "notifications",
        title = "Notifications",
        icon = Icons.Default.NotificationsActive
    )

    object Privacy : Screen(
        route = "privacy",
        title = "Privacy & Security",
        icon = Icons.Default.Security
    )

    object About : Screen(
        route = "about",
        title = "About",
        icon = Icons.Default.Info
    )

    object Stats : Screen(
        route = "stats",
        title = "Statistics",
        icon = Icons.Default.Analytics
    )

    object SyllabusTracker : Screen(
        route = "syllabus_tracker",
        title = "Syllabus Tracker",
        icon = Icons.Default.Timeline
    )

    // Syllabus Screens
    object Preliminary : Screen(
        route = "syllabus/preliminary",
        title = "Preliminary",
        icon = Icons.Default.Book
    )

    object Mains : Screen(
        route = "syllabus/mains",
        title = "Mains",
        icon = Icons.Default.Assignment
    )

    object Optional : Screen(
        route = "syllabus/optional",
        title = "Optional",
        icon = Icons.AutoMirrored.Filled.MenuBook
    )

    object MainsGSI : Screen(
        route = "syllabus/mains/gs1",
        title = "General Studies I",
        icon = Icons.Default.Book
    )

    object MainsGSII : Screen(
        route = "syllabus/mains/gs2",
        title = "General Studies II",
        icon = Icons.Default.Book
    )

    object MainsGSIII : Screen(
        route = "syllabus/mains/gs3",
        title = "General Studies III",
        icon = Icons.Default.Book
    )

    object MainsGSIV : Screen(
        route = "syllabus/mains/gs4",
        title = "General Studies IV",
        icon = Icons.Default.Book
    )

    object MainsEssay : Screen(
        route = "syllabus/mains/essay",
        title = "Essay",
        icon = Icons.Default.Create
    )

    object OptionalPaperI : Screen(
        route = "syllabus/optional/paper1",
        title = "Optional Paper I",
        icon = Icons.Default.Book
    )

    object OptionalPaperII : Screen(
        route = "syllabus/optional/paper2",
        title = "Optional Paper II",
        icon = Icons.Default.Book
    )

    // Profile Features
    object MyPreferences : Screen(
        route = "my_preferences",
        title = "My Preferences",
        icon = Icons.Default.Settings
    )

    // Profile Info Screens
    object AppVersion : Screen(
        route = "app_version",
        title = "App Version",
        icon = Icons.Default.Info
    )

    object AboutDeveloper : Screen(
        route = "about_developer",
        title = "About Developer",
        icon = Icons.Default.Person
    )

    object Contact : Screen(
        route = "contact",
        title = "Contact",
        icon = Icons.Default.Email
    )

    companion object {
        val bottomNavItems = listOf(Study, Practice, Syllabus, Profile)
        
        // Grouping syllabus screens
        val syllabusScreens = listOf(Preliminary, Mains, Optional)
        val mainsScreens = listOf(MainsGSI, MainsGSII, MainsGSIII, MainsGSIV, MainsEssay)
        val optionalScreens = listOf(OptionalPaperI, OptionalPaperII)
    }
}