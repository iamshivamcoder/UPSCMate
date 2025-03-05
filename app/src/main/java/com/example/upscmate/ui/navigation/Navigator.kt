package com.example.upscmate.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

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

class Navigator {
    private val navigationCommands = Channel<NavigationCommand>()
    val commands = navigationCommands.receiveAsFlow()

    suspend fun navigateTo(
        route: String,
        builder: NavOptionsBuilder.() -> Unit = {},
        popUpToRoute: String? = null,
        inclusive: Boolean = false,
        singleTop: Boolean = true
    ) {
        navigationCommands.send(
            NavigationCommand.NavigateTo(
                route = route,
                popUpTo = popUpToRoute,
                inclusive = inclusive,
                singleTop = singleTop,
                builder = builder
            )
        )
    }

    suspend fun navigateBack() {
        navigationCommands.send(NavigationCommand.NavigateBack)
    }

    suspend fun navigateUp(route: String? = null) {
        navigationCommands.send(NavigationCommand.NavigateUp(route))
    }

    suspend fun navigateToRoot() {
        navigationCommands.send(
            NavigationCommand.NavigateTo(
                route = Screen.Study.route,
                popUpTo = Screen.Study.route,
                inclusive = true,
                singleTop = true
            )
        )
    }
    
    suspend fun clearBackStackAndNavigateTo(route: String) {
        navigationCommands.send(
            NavigationCommand.NavigateTo(
                route = route,
                popUpTo = Screen.Study.route,
                inclusive = true,
                singleTop = true
            )
        )
    }
}

object NavigationProvider {
    private var navController: NavController? = null
    private var currentRoute: String? = null

    fun getNavController(): NavController? = navController

    fun setNavController(controller: NavController) {
        navController = controller
    }

    fun getCurrentRoute(): String? = currentRoute

    fun setCurrentRoute(route: String) {
        currentRoute = route
    }

    fun canNavigateBack(): Boolean {
        return navController?.previousBackStackEntry != null
    }

    fun clearNavController() {
        navController = null
        currentRoute = null
    }
}