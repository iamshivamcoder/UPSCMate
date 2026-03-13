package com.example.upscmate.ui.screens.profile

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.MainActivity
import com.example.upscmate.ui.viewmodel.profile.AnalyticsViewModel
import com.example.upscmate.ui.viewmodel.profile.AnalyticsUiState
import com.example.upscmate.ui.viewmodel.profile.TimePeriod
import com.example.upscmate.ui.viewmodel.profile.ExtendedStudyStats
import com.example.upscmate.ui.viewmodel.profile.SubjectProgress
import com.example.upscmate.ui.viewmodel.profile.StudyGoal
import com.example.upscmate.ui.viewmodel.profile.StudyMethodStats
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AnalyticsScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // Mock navigation controller
    private lateinit var navController: TestNavHostController
    
    // Mock view model
    private lateinit var mockViewModel: AnalyticsViewModel

    @Before
    fun setUp() {
        hiltRule.inject()
        
        // Set up the navController
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
        }
        
        // Initialize mock view model
        mockViewModel = Mockito.mock(AnalyticsViewModel::class.java)
        
        // Configure mock behavior
        Mockito.`when`(mockViewModel.uiState).thenReturn(MutableStateFlow(AnalyticsUiState.Success))
        Mockito.`when`(mockViewModel.selectedTimePeriod).thenReturn(MutableStateFlow(TimePeriod.WEEK))
        Mockito.`when`(mockViewModel.studyTimeStats).thenReturn(MutableStateFlow(
            ExtendedStudyStats(
                totalSessions = 14,
                totalFocusTime = (23.5f * 60 * 60).toInt(),
                averageSessionDuration = 100 * 60,
                mostProductiveTimeOfDay = "Morning",
                totalDaysStudied = 6,
                streakDays = 5,
                averageSessionsPerDay = 2.0f,
                dailyStats = mapOf(
                    "M" to 3.5f,
                    "T" to 2.5f,
                    "W" to 4.0f,
                    "T" to 1.5f,
                    "F" to 3.0f,
                    "S" to 5.0f,
                    "S" to 4.0f
                ),
                growthPercentage = 10
            )
        ))
        Mockito.`when`(mockViewModel.subjectProgress).thenReturn(MutableStateFlow(
            listOf(
                SubjectProgress("History", 0.8f),
                SubjectProgress("Geography", 0.6f),
                SubjectProgress("Economy", 0.4f),
                SubjectProgress("Polity", 0.7f)
            )
        ))
        Mockito.`when`(mockViewModel.studyGoals).thenReturn(MutableStateFlow(
            listOf(
                StudyGoal("Study 30 hours this week", 0.6f),
                StudyGoal("Complete Indian Polity by Friday", 0.8f),
                StudyGoal("Revise Modern History today", 0.3f)
            )
        ))
        Mockito.`when`(mockViewModel.studyMethodStats).thenReturn(MutableStateFlow(
            StudyMethodStats(
                activeRecallPerformance = "80% correct in last practice",
                spacedRepetitionStatus = "5 topics revised, 3 pending",
                flashcardCompletion = "20 cards completed today"
            )
        ))
        Mockito.`when`(mockViewModel.getSyllabusCoverage()).thenReturn("Prelims: 42%, Mains: 30%, Optional: 20%")
        Mockito.`when`(mockViewModel.getStrongestAndWeakestSubjects()).thenReturn(Pair("History", "Economy"))
    }

    @Test
    fun testLoadingState() {
        // Configure view model for loading state
        Mockito.`when`(mockViewModel.uiState).thenReturn(MutableStateFlow(AnalyticsUiState.Loading))
        
        composeTestRule.setContent {
            AnalyticsScreen(
                navController = navController,
                viewModel = mockViewModel
            )
        }

        // Verify loading indicator is shown
        composeTestRule.onNodeWithText("Loading your analytics data...").assertExists()
    }

    @Test
    fun testSuccessState() {
        // Configure view model for success state
        Mockito.`when`(mockViewModel.uiState).thenReturn(MutableStateFlow(AnalyticsUiState.Success))
        
        composeTestRule.setContent {
            AnalyticsScreen(
                navController = navController,
                viewModel = mockViewModel
            )
        }

        // Verify key components are shown
        composeTestRule.onNodeWithText("Quick Stats").assertExists()
        composeTestRule.onNodeWithText("Study Time Trend").assertExists()
        composeTestRule.onNodeWithText("Topic Completion").assertExists()
        composeTestRule.onNodeWithText("Study Goals").assertExists()
        composeTestRule.onNodeWithText("Study Methods Performance").assertExists()
        composeTestRule.onNodeWithText("Recommendations").assertExists()
        
        // Verify some specific data points
        composeTestRule.onNodeWithText("Syllabus Coverage").assertExists()
        composeTestRule.onNodeWithText("Prelims: 42%, Mains: 30%, Optional: 20%").assertExists()
        composeTestRule.onNodeWithText("Study 30 hours this week").assertExists()
        composeTestRule.onNodeWithText("80% correct in last practice").assertExists()
    }

    @Test
    fun testErrorState() {
        val errorMessage = "Failed to load analytics data"
        // Configure view model for error state
        Mockito.`when`(mockViewModel.uiState).thenReturn(MutableStateFlow(AnalyticsUiState.Error(errorMessage)))
        
        composeTestRule.setContent {
            AnalyticsScreen(
                navController = navController,
                viewModel = mockViewModel
            )
        }

        // Verify error message is shown
        composeTestRule.onNodeWithText(errorMessage).assertExists()
        composeTestRule.onNodeWithText("Retry").assertExists()
    }
}