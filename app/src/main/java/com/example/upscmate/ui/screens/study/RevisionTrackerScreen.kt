package com.example.upscmate.navigation

import ResourceBankScreen
import com.example.upscmate.ui.screens.study.TrackerScreen
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import com.example.upscmate.ui.screens.study.TrackerScreen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.study.MainStudyScreen
import com.example.upscmate.ui.screens.study.PYQScreen

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {

    object Study : Screen(
        route = "study",
        title = "Study",
        icon = Icons.Default.Book
    )
    
    object Practice : Screen(
        route = "practice",
        title = "Practice",
        icon = Icons.Default.Edit
    )
    
    object ResourceBank : Screen(
        route = "resource_bank",
        title = "Resource Bank",
        icon = Icons.Default.BookmarkBorder
    )
    
    object PreviousYearPapers : Screen(
        route = "previous_year_papers",
        title = "Previous Papers",
        icon = Icons.Default.Description
    )
    
    object Tracker : Screen(
        route = "tracker",
        title = "Tracker",
        icon = Icons.Default.Timeline
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionTrackerScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Revision Tracker") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Text("Revision Tracker Content")
        }
    }
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Study.route
    ) {
        
        composable(route = Screen.Study.route) {
            MainStudyScreen(navController)
        }
        
        composable(route = Screen.Practice.route) {
            PracticeScreen(navController)
        }
        
        composable(route = Screen.ResourceBank.route) {
            ResourceBankScreen(navController)
        }
        
        composable(route = Screen.PreviousYearPapers.route) {
            PYQScreen(navController)
        }
        
        composable(route = Screen.Tracker.route) {
            TrackerScreen(navController)
        }
    }
}