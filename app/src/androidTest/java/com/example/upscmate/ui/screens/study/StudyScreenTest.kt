package com.example.upscmate.ui.screens.study

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.MainActivity
import com.example.upscmate.ui.screens.study.pomodoro.PomodoroTimerViewModel
import com.example.upscmate.ui.viewmodel.study.StudyViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class StudyScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private lateinit var navController: TestNavHostController
    private lateinit var studyViewModel: StudyViewModel
    private lateinit var pomodoroViewModel: PomodoroTimerViewModel
    
    @Before
    fun setUp() {
        hiltRule.inject()
        
        // Set up mock navigation controller
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
        }
        
        // Set up mock view models
        studyViewModel = Mockito.mock(StudyViewModel::class.java)
        pomodoroViewModel = Mockito.mock(PomodoroTimerViewModel::class.java)
    }

    @Test
    fun testStudyScreenRendersContent() {
        composeTestRule.setContent {
            StudyScreen(
                navController = navController,
                studyViewModel = studyViewModel,
                pomodoroViewModel = pomodoroViewModel
            )
        }

        // Basic assertion that the screen rendered
        composeTestRule.onNodeWithText("Focus Zone").assertExists()
    }
}