package com.example.upscmate.ui.screens.study.flashcards

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.container.SystemBarScrimContainer
import com.example.upscmate.ui.components.study.flashcards.BadgeAwardDialog
import com.example.upscmate.ui.components.study.flashcards.CreateCardDialog
import com.example.upscmate.ui.components.study.flashcards.CreateDeckDialog
import com.example.upscmate.ui.components.study.flashcards.DeckSelectionScreen
import com.example.upscmate.ui.components.study.flashcards.FlashCardReviewScreen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.FlashCardViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    navController: NavController,
    viewModel: FlashCardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val state = uiState.state
    val decks = uiState.decks
    val creationState = uiState.creationState
    val newBadges = uiState.newBadges
    val navigateToLeaderboard = uiState.navigateToLeaderboard
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(navigateToLeaderboard) {
        if (navigateToLeaderboard) {
            navController.navigate("flashcards/leaderboard")
            viewModel.setNavigateToLeaderboard(false)
        }
    }

    SystemBarScrimContainer {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = state.currentDeck?.name ?: "Flashcards",
                            color = ThemeConfig.AppColors.study
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (state.currentDeck == null) navController.navigateUp()
                                else viewModel.exitDeck()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ThemeConfig.AppColors.study
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { navController.navigate("flashcards/leaderboard") }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Leaderboard",
                                tint = ThemeConfig.AppColors.study
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = ThemeConfig.AppColors.study
                    )
                )
            },
            floatingActionButton = {
                if (state.currentDeck == null) {
                    Column(horizontalAlignment = Alignment.End) {
                        // Add the AI button first
                        SmallFloatingActionButton(
                            onClick = { navController.navigate("flashcards/ai-generator") },
                            containerColor = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = "AI Generator",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Standard create deck button
                        FloatingActionButton(
                            onClick = viewModel::showDeckCreationDialog,
                            containerColor = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Create Deck",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                } else if (state.currentCard == null) {
                    Column(horizontalAlignment = Alignment.End) {
                        // Add the AI button first
                        SmallFloatingActionButton(
                            onClick = { navController.navigate("flashcards/ai-generator?deckId=${state.currentDeck?.id ?: 0}") },
                            containerColor = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = "AI Generator",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Standard add button
                        FloatingActionButton(
                            onClick = { viewModel.showCardCreationDialog() },
                            containerColor = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add Card",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (state.currentDeck == null) {
                    DeckSelectionScreen(
                        decks = decks,
                        onDeckSelected = viewModel::selectDeck
                    )
                } else {
                    FlashCardReviewScreen(
                        state = state,
                        viewModel = viewModel,
                        onFlipCard = viewModel::flipCard,
                        onMarkDifficulty = viewModel::markCardDifficulty,
                        onResetDeck = viewModel::resetDeck
                    )
                }

                // Dialogs
                if (creationState.isCreatingDeck) {
                    CreateDeckDialog(
                        creationState = creationState,
                        onDismiss = viewModel::hideDeckCreationDialog,
                        onTitleChange = viewModel::updateTempDeckName,
                        onSubjectChange = viewModel::updateTempDeckSubject,
                        onTopicChange = viewModel::updateTempDeckTopic,
                        onConfirm = viewModel::createNewDeck
                    )
                }

                if (creationState.isAddingCard) {
                    CreateCardDialog(
                        creationState = creationState,
                        onDismiss = viewModel::hideCardCreationDialog,
                        onFrontChange = viewModel::updateTempCardFront,
                        onBackChange = viewModel::updateTempCardBack,
                        onHintChange = viewModel::updateTempCardHint,
                        onToggleHint = viewModel::toggleHintEnabled,
                        onConfirm = { state.currentDeck?.let { viewModel.addCardToDeck(it) } }
                    )
                }

                if (newBadges.isNotEmpty()) {
                    BadgeAwardDialog(
                        badges = newBadges,
                        onDismiss = { viewModel.markAllBadgesAsViewed() }
                    )
                }
            }
        }
    }
}