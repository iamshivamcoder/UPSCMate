package com.example.upscmate.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.QuestionMark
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

    object AddQuestion : Screen(
        route = "add_question",
        title = "Add Question",
        icon = Icons.Default.Create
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

    object History : Screen(
        route = "syllabus/preliminary/history",
        title = "History",
        icon = Icons.Default.Book
    )

    object Geography : Screen(
        route = "syllabus/preliminary/geography",
        title = "Geography",
        icon = Icons.Default.Book
    )

    object Economy : Screen(
        route = "syllabus/preliminary/economy",
        title = "Economy",
        icon = Icons.Default.Book
    )

    object Polity : Screen(
        route = "syllabus/preliminary/polity",
        title = "Polity",
        icon = Icons.Default.Book
    )

    object ScienceTech : Screen(
        route = "syllabus/preliminary/science_tech",
        title = "Science & Tech",
        icon = Icons.Default.Book
    )

    object Environment : Screen(
        route = "syllabus/preliminary/environment",
        title = "Environment",
        icon = Icons.Default.Book
    )

    object CurrentAffairs : Screen(
        route = "syllabus/preliminary/current_affairs",
        title = "Current Affairs",
        icon = Icons.Default.Book
    )

    object CSAT : Screen(
        route = "syllabus/preliminary/csat",
        title = "CSAT",
        icon = Icons.Default.Book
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

    // New Detail Screens
    object ResourceDetail : Screen(
        route = "resource_detail/{resourceId}",
        title = "Resource Details",
        icon = Icons.Outlined.AutoStories
    ) {
        fun createRoute(resourceId: String) = "resource_detail/$resourceId"
    }

    object PracticeQuestionDetail : Screen(
        route = "question_detail/{questionId}",
        title = "Question Analysis",
        icon = Icons.Outlined.QuestionMark
    ) {
        fun createRoute(questionId: String) = "question_detail/$questionId"
    }

    object StudyProgressDashboard : Screen(
        route = "study_progress_dashboard",
        title = "Study Progress",
        icon = Icons.Default.Assessment
    )

    object NoteEditor : Screen(
        route = "note_editor/{noteId}",
        title = "Edit Note",
        icon = Icons.Default.Edit
    ) {
        fun createRoute(noteId: String = "new") = "note_editor/$noteId"
    }

    object CurrentAffairsDaily : Screen(
        route = "current_affairs_daily",
        title = "Today's Current Affairs",
        icon = Icons.Outlined.Newspaper
    )

    companion object {
        val bottomNavItems = listOf(Study, Practice, Syllabus, Profile)
        
        val preliminarySubjects = listOf(
            History, Geography, Economy, Polity, 
            ScienceTech, Environment, CurrentAffairs, CSAT
        )
        
        val mainsPapers = listOf(
            MainsGSI, MainsGSII, MainsGSIII, MainsGSIV, MainsEssay
        )
        
        val optionalPapers = listOf(
            OptionalPaperI, OptionalPaperII
        )

        val practiceFeatures = listOf(
            DailyChallenge, CustomPractice, MockTest,
            Quiz, SpacedRepetition, AddQuestion
        )

        // Add new route parameters
        const val RESOURCE_ID_KEY = "resourceId"
        const val QUESTION_ID_KEY = "questionId"
        const val NOTE_ID_KEY = "noteId"
    }
}