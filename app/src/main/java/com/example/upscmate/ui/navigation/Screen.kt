package com.example.upscmate.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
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
    
    object StudyTimer : Screen(
        route = "study_timer",
        title = "Study Timer",
        icon = Icons.Default.Timer
    )
    
    object StudyPlanner : Screen(
        route = "study_planner",
        title = "Study Planner",
        icon = Icons.Default.CalendarMonth
    )
    
    object RevisionTracker : Screen(
        route = "revision_tracker",
        title = "Revision Tracker",
        icon = Icons.Default.Repeat
    )
    
    // Practice Features
    object Quiz : Screen(
        route = "quiz",
        title = "Quiz",
        icon = Icons.Default.QuestionAnswer
    )
    
    object SpacedRepetition : Screen(
        route = "spaced_repetition",
        title = "Spaced Repetition",
        icon = Icons.Default.Schedule
    )
    
    object DailyChallenge : Screen(
        route = "daily_challenge",
        title = "Daily Challenge",
        icon = Icons.Default.Star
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
    ) {
        fun createRoute(difficulty: String) = "$route/$difficulty"
    }
    
    object PerformanceReview : Screen(
        route = "performance_review",
        title = "Performance Review",
        icon = Icons.Default.Assessment
    )
    
    // Profile Features
    object EditProfile : Screen(
        route = "edit_profile",
        title = "Edit Profile",
        icon = Icons.Default.Edit
    )
    
    object Notifications : Screen(
        route = "notifications",
        title = "Notifications",
        icon = Icons.Default.Notifications
    )
    
    object Privacy : Screen(
        route = "privacy",
        title = "Privacy",
        icon = Icons.Default.Security
    )
    
    object About : Screen(
        route = "about",
        title = "About",
        icon = Icons.Default.Info
    )
    
    // Learning Tools
    object Summarizer : Screen(
        route = "summarizer",
        title = "Summarizer",
        icon = Icons.Default.Summarize
    )
    
    object BlurtMethod : Screen(
        route = "blurt_method",
        title = "Blurt Method",
        icon = Icons.Default.Create
    )
    
    object Feynman : Screen(
        route = "feynman",
        title = "Feynman Technique",
        icon = Icons.Default.Psychology
    )
    
    object ResourceBank : Screen(
        route = "resource_bank",
        title = "Resource Bank",
        icon = Icons.Default.LibraryBooks
    )
    
    // Trackers
    object Tracker : Screen(
        route = "tracker",
        title = "Progress Tracker",
        icon = Icons.Default.Timeline
    )
    
    object SyllabusTracker : Screen(
        route = "syllabus_tracker",
        title = "Syllabus Tracker",
        icon = Icons.AutoMirrored.Filled.List
    )

    companion object {
        val bottomNavItems = listOf(
            Study,
            Practice,
            Syllabus,
            Profile
        )
    }
}