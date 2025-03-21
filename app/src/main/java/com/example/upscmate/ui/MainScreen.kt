package com.example.upscmate.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.upscmate.BuildConfig
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.ui.navigation.AppNavigation
import com.example.upscmate.ui.navigation.NavigationProvider
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.auth.AuthUiState
import com.example.upscmate.ui.viewmodel.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    authRepository: AuthRepository? = null
) {
    val navController = rememberNavController().also {
        NavigationProvider.setNavController(it)
    }
    
    // Collect authentication state
    val authState by authViewModel.uiState.collectAsState()
    val isAuthenticated = authState is AuthUiState.Success
    
    // Check if offline mode is enabled (only in debug builds)
    val isOfflineMode = BuildConfig.DEBUG && authRepository?.isOfflineTestingMode() == true
    
    // Track the current route to determine if we're on the auth screen
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isAuthRoute = currentRoute == "auth_graph"

    // If not authenticated and not already on auth screen, navigate to auth
    LaunchedEffect(isAuthenticated, currentRoute) {
        if (!isAuthenticated && currentRoute != "auth_graph" && currentRoute != null) {
            navController.navigate("auth_graph") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            // Show offline mode indicator if enabled
            if (isOfflineMode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ThemeConfig.AppColors.important.copy(alpha = 0.2f))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OFFLINE TESTING MODE",
                        color = ThemeConfig.AppColors.important,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        bottomBar = {
            // Only show bottom bar if authenticated and not on auth screen
            if (isAuthenticated && !isAuthRoute) {
                MainBottomBar(navController = navController)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize()) {
            AppNavigation(
                navController = navController,
                modifier = Modifier
                    .padding(padding)
                    .weight(1f)
            )
        }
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
                if (screen != null) {
                    val isSelected = currentDestination?.hierarchy?.any {
                        it.route?.startsWith(screen.route) == true
                    } == true

                    val itemColor = when (screen) {
                        is Screen.Study -> ThemeConfig.AppColors.Sections.study
                        is Screen.Practice -> ThemeConfig.AppColors.Sections.practice
                        is Screen.Syllabus -> ThemeConfig.AppColors.Sections.revision
                        is Screen.Profile -> ThemeConfig.AppColors.UI.active
                        else -> ThemeConfig.AppColors.Sections.study
                    }

                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = screen.icon
                                    ?: ImageVector.vectorResource(id = android.R.drawable.ic_menu_mylocation),
                                contentDescription = null,
                                tint = if (isSelected) itemColor else ThemeConfig.AppColors.UI.inactive,
                                modifier = Modifier.size(if (isSelected) 24.dp else 22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                color = if (isSelected) itemColor else ThemeConfig.AppColors.UI.inactive,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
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
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = itemColor,
                            unselectedIconColor = ThemeConfig.AppColors.UI.inactive,
                            selectedTextColor = itemColor,
                            unselectedTextColor = ThemeConfig.AppColors.UI.inactive,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    }
}