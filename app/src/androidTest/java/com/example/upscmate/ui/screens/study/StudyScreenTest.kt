package com.example.upscmate.ui.screens.study

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.MainActivity
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.ui.screens.study.models.StudyUiState
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class StudyScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun testLoadingState() {
        composeTestRule.setContent {
            StudyScreen(
                uiState = StudyUiState.Loading,
                studyStats = Result.Loading,
                recentSessions = Result.Loading,
                onStartSession = { _, _ -> },
                onEndSession = { }
            )
        }

        // Verify loading indicators are shown
        composeTestRule.onAllNodesWithTag("LoadingIndicator").assertCountEquals(3)
    }

    @Test
    fun testIdleState() {
        val testStats = StudyPatternStats(
            totalSessions = 10,
            totalFocusTime = 3600000, // 1 hour
            averageSessionDuration = 360000, // 6 minutes
            mostProductiveTimeOfDay = "Morning",
            totalDaysStudied = 5,
            streakDays = 3,
            averageSessionsPerDay = 2f
        )

        composeTestRule.setContent {
            StudyScreen(
                uiState = StudyUiState.Idle,
                studyStats = Result.Success(testStats),
                recentSessions = Result.Success(emptyList()),
                onStartSession = { _, _ -> },
                onEndSession = { }
            )
        }

        // Verify stats are displayed
        composeTestRule.onNodeWithText("Total Sessions: 10").assertExists()
        composeTestRule.onNodeWithText("Current Streak: 3 days").assertExists()
        
        // Verify session controls are shown
        composeTestRule.onNodeWithText("Start New Session").assertExists()
        composeTestRule.onNodeWithText("Start Session").assertExists().assertIsEnabled()
    }

    @Test
    fun testActiveSessionState() {
        val testStats = StudyPatternStats(
            totalSessions = 10,
            totalFocusTime = 3600000,
            averageSessionDuration = 360000,
            mostProductiveTimeOfDay = "Morning",
            totalDaysStudied = 5,
            streakDays = 3,
            averageSessionsPerDay = 2f
        )

        composeTestRule.setContent {
            StudyScreen(
                uiState = StudyUiState.ActiveSession(
                    sessionId = 1L,
                    startTime = System.currentTimeMillis(),
                    duration = 1500000, // 25 minutes
                    topicIds = listOf(1L)
                ),
                studyStats = Result.Success(testStats),
                recentSessions = Result.Success(emptyList()),
                onStartSession = { _, _ -> },
                onEndSession = { }
            )
        }

        // Verify active session UI is shown
        composeTestRule.onNodeWithText("Session in Progress").assertExists()
        composeTestRule.onNodeWithText("End Session").assertExists().assertIsEnabled()
    }

    @Test
    fun testErrorState() {
        val errorMessage = "Failed to load sessions"
        composeTestRule.setContent {
            StudyScreen(
                uiState = StudyUiState.Error(errorMessage),
                studyStats = Result.Error(Exception(errorMessage)),
                recentSessions = Result.Error(Exception(errorMessage)),
                onStartSession = { _, _ -> },
                onEndSession = { }
            )
        }

        // Verify error messages are shown
        composeTestRule.onAllNodesWithText(errorMessage).assertCountEquals(3)
    }
}