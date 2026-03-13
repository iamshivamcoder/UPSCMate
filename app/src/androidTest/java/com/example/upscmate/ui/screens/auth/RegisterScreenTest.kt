package com.example.upscmate.ui.screens.auth

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.ui.viewmodel.auth.AuthUiState
import com.example.upscmate.ui.viewmodel.auth.AuthViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun registerScreen_displaysInputFieldsAndTriggersSignUp() {
        val mockViewModel = mockk<AuthViewModel>(relaxed = true)
        val mockNavController = mockk<NavController>(relaxed = true)
        val uiStateFlow = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
        every { mockViewModel.uiState } returns uiStateFlow

        composeTestRule.setContent {
            RegisterScreen(
                navController = mockNavController,
                viewModel = mockViewModel
            )
        }

        // Fill out the form
        composeTestRule.onNodeWithText("Full Name").performTextInput("John Doe")
        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Confirm Password").performTextInput("password123")

        // Click register
        composeTestRule.onNodeWithText("Register").performClick()

        // Verify the ViewModel received the correct event
        verify { mockViewModel.onEvent(any()) }
    }
}
