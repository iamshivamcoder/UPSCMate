package com.example.upscmate.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.upscmate.ui.navigation.AppNavigation
import com.example.upscmate.ui.navigation.NavigationProvider
import com.example.upscmate.ui.navigation.Screen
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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ThemeConfig.AppColors.getSurfaceColor(0),
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1),
            tonalElevation = 0.dp
        ) {
            Screen.bottomNavItems.forEach { screen ->
                val isSelected = currentDestination?.hierarchy?.any { 
                    it.route?.startsWith(screen.route) == true
                } == true
                
                val itemColor = when (screen) {
                    Screen.Study -> ThemeConfig.AppColors.Sections.study
                    Screen.Practice -> ThemeConfig.AppColors.Sections.practice
                    Screen.Syllabus -> ThemeConfig.AppColors.Sections.revision
                    Screen.Profile -> ThemeConfig.AppColors.UI.active
                    else -> ThemeConfig.AppColors.Sections.study
                }
                
                NavigationBarItem(
                    icon = { 
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 40.dp else 24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) itemColor.copy(alpha = 0.1f) else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = null,
                                tint = if (isSelected) itemColor else ThemeConfig.AppColors.UI.inactive,
                                modifier = Modifier.size(if (isSelected) 24.dp else 20.dp)
                            )
                        }
                    },
                    label = { 
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Text(
                                text = screen.title,
                                color = if (isSelected) itemColor else ThemeConfig.AppColors.UI.inactive,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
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
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = itemColor,
                        unselectedIconColor = ThemeConfig.AppColors.UI.inactive,
                        selectedTextColor = itemColor,
                        unselectedTextColor = ThemeConfig.AppColors.UI.inactive,
                        indicatorColor = ThemeConfig.AppColors.getSurfaceColor(1)
                    )
                )
            }
        }
    }
}