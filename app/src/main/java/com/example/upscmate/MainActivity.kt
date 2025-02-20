package com.example.upscmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.upscmate.screens.EditProfileScreen
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.profile.AboutScreen
import com.example.upscmate.ui.screens.profile.AnalyticsScreen
import com.example.upscmate.ui.screens.profile.NotificationsScreen
import com.example.upscmate.ui.screens.profile.PrivacyScreen
import com.example.upscmate.ui.screens.profile.ProfileScreen
import com.example.upscmate.ui.screens.study.StudyScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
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
                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    val bottomNavItems = listOf(
                        Screen.Study,
                        Screen.Practice,
                        Screen.Syllabus,
                        Screen.Profile
                    )

                    Scaffold(
                        bottomBar = {
                            NavigationBar {
                                bottomNavItems.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = null) },
                                        label = { Text(screen.title) },
                                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Study.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            // Main Sections
                            composable(Screen.Study.route) { StudyScreen(navController) }
                            composable(Screen.Practice.route) { PracticeScreen(navController) }
                            composable(Screen.Syllabus.route) { SyllabusScreen(navController) }
                            composable(Screen.Profile.route) { ProfileScreen(navController) }

                            // Profile Section
                            composable(Screen.Analytics.route) { AnalyticsScreen(navController) }
                            composable(Screen.EditProfile.route) { EditProfileScreen(navController) }
                            composable(Screen.Notifications.route) { NotificationsScreen(navController) }
                            composable(Screen.Privacy.route) { PrivacyScreen(navController) }
                            composable(Screen.About.route) { AboutScreen(navController) }
                        }
                    }
                }
            }
        }
    }
}