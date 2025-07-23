package com.example.upscmate.ui.screens.debug

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.example.upscmate.util.FirebaseAppCheckDebugHelper
import com.example.upscmate.util.FirebaseAppCheckManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel for Firebase debug screens
 */
@HiltViewModel
class FirebaseDebugViewModel @Inject constructor(
    val appCheckManager: FirebaseAppCheckManager,
    val appCheckDebugHelper: FirebaseAppCheckDebugHelper
) : ViewModel()

/**
 * Factory function that properly injects dependencies into the FirebaseDebugScreen
 */
@Composable
fun FirebaseDebugScreenFactory() {
    val viewModel: FirebaseDebugViewModel = hiltViewModel()
    FirebaseDebugScreen(
        appCheckManager = viewModel.appCheckManager,
        appCheckDebugHelper = viewModel.appCheckDebugHelper
    )
}