package com.example.upscmate.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Study : Screen(
        route = "study",
        title = "Study",
        icon = Icons.Default.School
    )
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
    
    object Practice : Screen(
        route = "practice",
        title = "Practice",
        icon = Icons.Default.Edit
    )
    
    object Quiz : Screen(
        route = "quiz",
        title = "Quiz",
        icon = Icons.Default.QuestionAnswer
    )
    
    object Profile : Screen(
        route = "profile",
        title = "Profile",
        icon = Icons.Default.Person
    )
    
    object EditProfile : Screen(
        route = "edit_profile",
        title = "Edit Profile",
        icon = Icons.Default.Edit
    )
    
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
            Profile
        )
    }
}