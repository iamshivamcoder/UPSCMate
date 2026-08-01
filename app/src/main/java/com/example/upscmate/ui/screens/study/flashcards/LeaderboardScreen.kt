package com.example.upscmate.ui.screens.study.flashcards

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.container.SystemBarScrimContainer
import com.example.upscmate.ui.components.study.flashcards.FlashcardLeaderboard
import com.example.upscmate.ui.components.study.flashcards.LeaderboardEntry
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.FlashCardViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    navController: NavController,
    viewModel: FlashCardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val streak = uiState.studyStreak

    // Sample leaderboard entries - in a real app, this would come from a repository
    val leaderboardEntries = getSampleLeaderboardEntries()

    SystemBarScrimContainer {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Flashcard Leaderboard",
                            color = ThemeConfig.AppColors.study
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { navController.navigateUp() }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ThemeConfig.AppColors.study
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = ThemeConfig.AppColors.study
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Study Streaks & Achievements",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ThemeConfig.AppColors.study
                    )
                    
                    Text(
                        text = "Compare your progress with other learners",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    FlashcardLeaderboard(
                        entries = leaderboardEntries,
                        currentUserStreak = streak
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Additional stats could be added here
                    Text(
                        text = "Your Statistics",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.study
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Maintain your streak by studying at least one flashcard daily!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

// Sample data function - in a real app, this would be replaced with actual user data
private fun getSampleLeaderboardEntries(): List<LeaderboardEntry> {
    return listOf(
        LeaderboardEntry(
            rank = 1,
            username = "StudyMaster",
            streakDays = 30,
            totalCards = 520,
            isCurrentUser = false
        ),
        LeaderboardEntry(
            rank = 2,
            username = "UPSCChampion",
            streakDays = 28,
            totalCards = 480,
            isCurrentUser = true
        ),
        LeaderboardEntry(
            rank = 3,
            username = "IASAspirant",
            streakDays = 21,
            totalCards = 390,
            isCurrentUser = false
        ),
        LeaderboardEntry(
            rank = 4,
            username = "QuizWhiz",
            streakDays = 18,
            totalCards = 350,
            isCurrentUser = false
        ),
        LeaderboardEntry(
            rank = 5,
            username = "Learner123",
            streakDays = 14,
            totalCards = 290,
            isCurrentUser = false
        )
    )
}