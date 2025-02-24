package com.example.upscmate.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.upscmate.ui.navigation.AppNavigation
import com.example.upscmate.ui.navigation.NavigationProvider
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController().also {
        NavigationProvider.setNavController(it)
    }
    
    Scaffold(
        bottomBar = { 
            MainBottomBar(navController = navController)
        }
    ) { padding ->
        AppNavigation(
            navController = navController,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun MainBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        Screen.bottomNavItems.forEach { screen ->
            val isSelected = currentDestination?.hierarchy?.any { 
                it.route?.startsWith(screen.route) == true
            } == true
            
            NavigationBarItem(
                icon = { 
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = null,
                        tint = if (isSelected) 
                            when (screen) {
                                Screen.Study -> ThemeConfig.AppColors.study
                                Screen.Practice -> ThemeConfig.AppColors.practice
                                Screen.Syllabus -> ThemeConfig.AppColors.revision
                                Screen.Profile -> ThemeConfig.AppColors.focus
                                else -> ThemeConfig.AppColors.study
                            }
                        else ThemeConfig.AppColors.inactive
                    )
                },
                label = { 
                    Text(
                        text = screen.title,
                        color = if (isSelected)
                            when (screen) {
                                Screen.Study -> ThemeConfig.AppColors.study
                                Screen.Practice -> ThemeConfig.AppColors.practice
                                Screen.Syllabus -> ThemeConfig.AppColors.revision
                                Screen.Profile -> ThemeConfig.AppColors.focus
                                else -> ThemeConfig.AppColors.study
                            }
                        else ThemeConfig.AppColors.inactive
                    )
                },
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}