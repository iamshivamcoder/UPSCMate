package com.example.upscmate.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavOptionsBuilder

sealed class NavigationCommand {
    data class NavigateTo(
        val route: String,
        val popUpTo: String? = null,
        val inclusive: Boolean = false,
        val singleTop: Boolean = true,
        val builder: (NavOptionsBuilder.() -> Unit)? = null
    ) : NavigationCommand()
    
    object NavigateBack : NavigationCommand()
    data class NavigateUp(val route: String? = null) : NavigationCommand()
}

sealed class NavigationRoute(
    val route: String,
    val title: String,
    val icon: ImageVector? = null,
    val deepLink: String? = null
) {
    // Main Navigation
    object Root : NavigationRoute("root", "", deepLink = null)
    object Study : NavigationRoute("study", "Study", Icons.Default.School, deepLink = null)
    object Practice : NavigationRoute("practice", "Practice", Icons.Default.Edit, deepLink = null)
    object Syllabus : NavigationRoute("syllabus", "Syllabus", Icons.AutoMirrored.Filled.MenuBook, deepLink = null)
    object Profile : NavigationRoute("profile", "Profile", Icons.Default.Person, deepLink = null)

    // Study Features
    sealed class StudyFeatures(route: String, title: String) : NavigationRoute("study/$route", title, deepLink = null) {
        object Notes : StudyFeatures("notes", "Notes")
        object Timer : StudyFeatures("timer", "Timer")
        object Planner : StudyFeatures("planner", "Planner")
        object ActiveRecall : StudyFeatures("active_recall", "Active Recall")
        object MindMap : StudyFeatures("mind_map", "Mind Map")
        object Flashcards : StudyFeatures("flashcards", "Flashcards")
        object RevisionTracker : StudyFeatures("revision", "Revision Tracker")
        object ResourceBank : StudyFeatures("resources", "Resources")
    }

    // Practice Features
    sealed class PracticeFeatures(route: String, title: String) : NavigationRoute("practice/$route", title, deepLink = null) {
        object DailyChallenge : PracticeFeatures("daily", "Daily Challenge")
        object CustomPractice : PracticeFeatures("custom", "Custom Practice")
        data class MockTest(val difficulty: String) : PracticeFeatures("mock/$difficulty", "Mock Test")
        object Quiz : PracticeFeatures("quiz", "Quiz")
        object SpacedRepetition : PracticeFeatures("spaced", "Spaced Repetition")
    }

    // Syllabus Features
    sealed class SyllabusFeatures(route: String, title: String) : NavigationRoute("syllabus/$route", title, deepLink = null) {
        // Preliminary
        sealed class Preliminary(route: String, title: String) : SyllabusFeatures("preliminary/$route", title) {
            object History : Preliminary("history", "History")
            object Geography : Preliminary("geography", "Geography")
            object Economy : Preliminary("economy", "Economy")
            object Polity : Preliminary("polity", "Polity")
            object ScienceTech : Preliminary("science_tech", "Science & Tech")
            object Environment : Preliminary("environment", "Environment")
            object CurrentAffairs : Preliminary("current_affairs", "Current Affairs")
            object CSAT : Preliminary("csat", "CSAT")
        }

        // Mains
        sealed class Mains(route: String, title: String) : SyllabusFeatures("mains/$route", title) {
            object GS1 : Mains("gs1", "General Studies I")
            object GS2 : Mains("gs2", "General Studies II")
            object GS3 : Mains("gs3", "General Studies III")
            object GS4 : Mains("gs4", "General Studies IV")
            object Essay : Mains("essay", "Essay")
        }

        // Optional
        sealed class Optional(route: String, title: String) : SyllabusFeatures("optional/$route", title) {
            object Paper1 : Optional("paper1", "Paper I")
            object Paper2 : Optional("paper2", "Paper II")
        }
    }

    // Profile Features
    sealed class ProfileFeatures(route: String, title: String) : NavigationRoute("profile/$route", title, deepLink = null) {
        object EditProfile : ProfileFeatures("edit", "Edit Profile")
        object Preferences : ProfileFeatures("preferences", "Preferences")
        object Notifications : ProfileFeatures("notifications", "Notifications")
        object Privacy : ProfileFeatures("privacy", "Privacy")
        object About : ProfileFeatures("about", "About")
        object AppVersion : ProfileFeatures("version", "App Version")
        object AboutDeveloper : ProfileFeatures("developer", "About Developer")
        object Contact : ProfileFeatures("contact", "Contact")
    }

    fun createRoute(vararg args: String): String {
        return buildString {
            append(route)
            args.forEach { arg ->
                append("/$arg")
            }
        }
    }
}