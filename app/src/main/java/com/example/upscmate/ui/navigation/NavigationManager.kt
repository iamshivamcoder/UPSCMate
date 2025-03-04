package com.example.upscmate.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import com.example.upscmate.ui.navigation.Screen

/**
 * Manages navigation actions and state for the app
 */
class NavigationManager(private val navController: NavHostController) {

    fun navigateToResource(resourceId: String) {
        navController.navigate("${Screen.ResourceBank.route}/$resourceId")
    }

    fun navigateToCategory(category: String) {
        navController.navigate("${Screen.ResourceBank.route}/category/$category")
    }

    fun navigateToSearch(query: String? = null) {
        val route = Screen.ResourceBank.route + if (query != null) "?query=$query" else ""
        navController.navigate(route)
    }

    fun navigateUp() {
        navController.navigateUp()
    }

    fun popBackStack() {
        navController.popBackStack()
    }

    fun navigateToResourceList(
        category: String? = null,
        subject: String? = null,
        type: String? = null
    ) {
        val baseRoute = Screen.ResourceBank.route
        val params = mutableListOf<String>()
        
        category?.let { params.add("category=$it") }
        subject?.let { params.add("subject=$it") }
        type?.let { params.add("type=$it") }
        
        val route = if (params.isEmpty()) {
            baseRoute
        } else {
            "$baseRoute?${params.joinToString("&")}"
        }
        
        navController.navigate(route)
    }
}

@Composable
fun rememberNavigationManager(navController: NavHostController): NavigationManager {
    return remember(navController) {
        NavigationManager(navController)
    }
}