package com.example.upscmate.navigation

import androidx.navigation.NavController

interface Navigator {
    fun navigate(route: String)
    fun navigateBack()
    fun navigateToRoot()
}

class AppNavigator(
    private val navController: NavController
) : Navigator {
    override fun navigate(route: String) {
        navController.navigate(route)
    }

    override fun navigateBack() {
        navController.navigateUp()
    }

    override fun navigateToRoot() {
        navController.popBackStack()
    }
}