package com.example.upscmate.ui.screens.study.flashcards

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.model.study.flashcard.DeckCreationState
import com.example.upscmate.ui.components.common.SystemBarScrimContainer
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.FlashCardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    navController: NavController,
    viewModel: FlashCardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val decks by viewModel.decks.collectAsState()
    val creationState by viewModel.creationState.collectAsState()
    val newBadges by viewModel.newBadges.collectAsState()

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
                                imageVector = Icons.Filled.ArrowBack,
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
            },
            floatingActionButton = {
                if (state.currentDeck == null) {
                    Column(horizontalAlignment = Alignment.End) {
                        // Add the AI button first
                        SmallFloatingActionButton(
                            onClick = { navController.navigate("flashcards/ai-generator") },
                            containerColor = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = "AI Generator",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        // Standard create deck button
                        FloatingActionButton(
                            onClick = viewModel::showDeckCreationDialog,
                            containerColor = ThemeConfig.AppColors.study
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Create Deck",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                } else if (state.currentCard == null) {
                    Column(horizontalAlignment = Alignment.End) {
                        // Add the AI button first
                        SmallFloatingActionButton(
                            onClick = { navController.navigate("flashcards/ai-generator?deckId=${state.currentDeck?.id ?: 0}") },
                            containerColor = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoFixHigh,
                                contentDescription = "AI Generator",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        // Standard add button
                        FloatingActionButton(
                            onClick = { state.currentDeck?.let { viewModel.showCardCreationDialog(it) } },
                            containerColor = ThemeConfig.AppColors.study
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add Card",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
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

@Composable
private fun CreateDeckDialog(
    creationState: DeckCreationState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onSubjectChange: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = "Create New Deck",
                color = ThemeConfig.AppColors.study
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = creationState.tempDeckName,
                    onValueChange = onTitleChange,
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
                OutlinedTextField(
                    value = creationState.tempDeckSubject,
                    onValueChange = onSubjectChange,
                    label = { Text("Subject") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
                OutlinedTextField(
                    value = creationState.tempDeckTopic,
                    onValueChange = onTopicChange,
                    label = { Text("Topic") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = creationState.tempDeckName.isNotBlank() &&
                        creationState.tempDeckSubject.isNotBlank() &&
                        creationState.tempDeckTopic.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = ThemeConfig.AppColors.study
                )
            }
        }
    )
}

@Composable
private fun CreateCardDialog(
    creationState: DeckCreationState,
    onDismiss: () -> Unit,
    onFrontChange: (String) -> Unit,
    onBackChange: (String) -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = "Add New Card",
                color = ThemeConfig.AppColors.study
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = creationState.tempCardFront,
                    onValueChange = onFrontChange,
                    label = { Text("Front (Question)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
                OutlinedTextField(
                    value = creationState.tempCardBack,
                    onValueChange = onBackChange,
                    label = { Text("Back (Answer)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = creationState.tempCardFront.isNotBlank() &&
                        creationState.tempCardBack.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = ThemeConfig.AppColors.study
                )
            }
        }
    )
}

@Composable
private fun DeckSelectionScreen(
    decks: List<com.example.upscmate.data.model.study.flashcard.FlashCardDeck>,
    onDeckSelected: (com.example.upscmate.data.model.study.flashcard.FlashCardDeck) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Select a Deck",
            style = MaterialTheme.typography.headlineMedium,
            color = ThemeConfig.AppColors.study,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(decks) { deck ->
                DeckCard(
                    deck = deck,
                    onClick = { onDeckSelected(deck) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeckCard(
    deck: com.example.upscmate.data.model.study.flashcard.FlashCardDeck,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, ThemeConfig.AppColors.study.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = deck.name,
                style = MaterialTheme.typography.titleMedium,
                color = ThemeConfig.AppColors.study
            )
            Text(
                text = "${deck.cards.size} cards",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
            )
            
            // Show card completion chart
            DeckProgressChart(
                totalCards = deck.cards.size,
                easyCounts = deck.cards.count { it.difficulty == com.example.upscmate.data.model.study.flashcard.Difficulty.EASY },
                mediumCounts = deck.cards.count { it.difficulty == com.example.upscmate.data.model.study.flashcard.Difficulty.MEDIUM },
                hardCounts = deck.cards.count { it.difficulty == com.example.upscmate.data.model.study.flashcard.Difficulty.HARD },
                modifier = Modifier
                    .height(60.dp)
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun DeckProgressChart(
    totalCards: Int,
    easyCounts: Int,
    mediumCounts: Int,
    hardCounts: Int,
    modifier: Modifier = Modifier
) {
    if (totalCards > 0) {
        Canvas(modifier = modifier) {
            val width = size.width
            val height = size.height
            val barHeight = height * 0.6f
            
            val easyWidth = if (totalCards > 0) (easyCounts.toFloat() / totalCards) * width else 0f
            val mediumWidth = if (totalCards > 0) (mediumCounts.toFloat() / totalCards) * width else 0f
            val hardWidth = if (totalCards > 0) (hardCounts.toFloat() / totalCards) * width else 0f
            
            // Draw easy cards bar (green)
            drawRect(
                color = ThemeConfig.AppColors.easy,
                topLeft = Offset(0f, (height - barHeight) / 2),
                size = Size(easyWidth, barHeight)
            )
            
            // Draw medium cards bar (yellow)
            drawRect(
                color = ThemeConfig.AppColors.medium,
                topLeft = Offset(easyWidth, (height - barHeight) / 2),
                size = Size(mediumWidth, barHeight)
            )
            
            // Draw hard cards bar (red)
            drawRect(
                color = ThemeConfig.AppColors.hard,
                topLeft = Offset(easyWidth + mediumWidth, (height - barHeight) / 2),
                size = Size(hardWidth, barHeight)
            )
        }
    } else {
        // Draw empty progress indicator
        Canvas(modifier = modifier) {
            val width = size.width
            val height = size.height
            val barHeight = height * 0.6f
            
            // Draw outline for empty deck
            drawRect(
                color = ThemeConfig.AppColors.study.copy(alpha = 0.3f),
                topLeft = Offset(0f, (height - barHeight) / 2),
                size = Size(width, barHeight),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun FlashCardReviewScreen(
    state: com.example.upscmate.data.model.study.flashcard.FlashCardState,
    onFlipCard: () -> Unit,
    onMarkDifficulty: (com.example.upscmate.data.model.study.flashcard.Difficulty) -> Unit,
    onResetDeck: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ReviewProgressChart(
            deck = state.currentDeck,
            reviewedCount = state.reviewedCards,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(bottom = 16.dp)
        )

        if (state.currentCard != null) {
            FlashCard(
                card = state.currentCard,
                isFlipped = state.isCardFlipped,
                onFlip = onFlipCard,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DifficultyButton(
                    difficulty = com.example.upscmate.data.model.study.flashcard.Difficulty.HARD,
                    onClick = { onMarkDifficulty(com.example.upscmate.data.model.study.flashcard.Difficulty.HARD) }
                )
                DifficultyButton(
                    difficulty = com.example.upscmate.data.model.study.flashcard.Difficulty.MEDIUM,
                    onClick = { onMarkDifficulty(com.example.upscmate.data.model.study.flashcard.Difficulty.MEDIUM) }
                )
                DifficultyButton(
                    difficulty = com.example.upscmate.data.model.study.flashcard.Difficulty.EASY,
                    onClick = { onMarkDifficulty(com.example.upscmate.data.model.study.flashcard.Difficulty.EASY) }
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.study,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "Deck Completed!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ThemeConfig.AppColors.study,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                Button(
                    onClick = onResetDeck,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Review Again")
                }
            }
        }
    }
}

@Composable
private fun ReviewProgressChart(
    deck: com.example.upscmate.data.model.study.flashcard.FlashCardDeck?,
    reviewedCount: Int,
    modifier: Modifier = Modifier
) {
    val totalCards = deck?.cards?.size ?: 0
    val progress = if (totalCards > 0) reviewedCount.toFloat() / totalCards else 0f
    
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val radius = height / 2
        val progressWidth = width * progress
        
        // Background track
        drawLine(
            color = ThemeConfig.AppColors.study.copy(alpha = 0.2f),
            start = Offset(0f, height / 2),
            end = Offset(width, height / 2),
            strokeWidth = radius * 2,
            cap = StrokeCap.Round
        )
        
        // Progress bar
        if (progressWidth > 0) {
            drawLine(
                color = ThemeConfig.AppColors.study,
                start = Offset(0f, height / 2),
                end = Offset(progressWidth, height / 2),
                strokeWidth = radius * 2,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun FlashCard(
    card: com.example.upscmate.data.model.study.flashcard.FlashCard,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f
    )

    Card(
        onClick = onFlip,
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, ThemeConfig.AppColors.study.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.graphicsLayer {
                    rotationY = if (isFlipped) 180f else 0f
                }
            ) {
                Text(
                    text = if (!isFlipped) card.front else card.back,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = ThemeConfig.AppColors.study
                )

                // Add self-explanation prompt when card is flipped
                if (isFlipped) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Why is this answer correct?",
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        color = ThemeConfig.AppColors.focus,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Text(
                        text = "Explain this to yourself to improve retention",
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = ThemeConfig.AppColors.focus.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp, start = 16.dp, end = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DifficultyButton(
    difficulty: com.example.upscmate.data.model.study.flashcard.Difficulty,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (color, icon, label) = when (difficulty) {
        com.example.upscmate.data.model.study.flashcard.Difficulty.EASY -> Triple(
            ThemeConfig.AppColors.easy,
            Icons.Filled.ThumbUp,
            "Easy"
        )

        com.example.upscmate.data.model.study.flashcard.Difficulty.MEDIUM -> Triple(
            ThemeConfig.AppColors.medium,
            Icons.Filled.ThumbsUpDown,
            "Medium"
        )

        com.example.upscmate.data.model.study.flashcard.Difficulty.HARD -> Triple(
            ThemeConfig.AppColors.hard,
            Icons.Filled.ThumbDown,
            "Hard"
        )
    }

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.2f)
        ),
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = color
        )
    }
}

@Composable
private fun BadgeAwardDialog(
    badges: List<com.example.upscmate.domain.model.study.Badge>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Achievement Unlocked!",
                style = MaterialTheme.typography.headlineSmall,
                color = ThemeConfig.AppColors.study
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                badges.forEach { badge ->
                    BadgeItem(badge)
                }

                Text(
                    text = "Keep up the great work!",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Continue")
            }
        }
    )
}

@Composable
private fun BadgeItem(badge: com.example.upscmate.domain.model.study.Badge) {
    val badgeColor = when (badge.type) {
        com.example.upscmate.domain.model.study.BadgeType.BRONZE_STREAK,
        com.example.upscmate.domain.model.study.BadgeType.BRONZE_CARDS,
        com.example.upscmate.domain.model.study.BadgeType.BRONZE_ACCURACY -> Color(0xFFCD7F32) // Bronze

        com.example.upscmate.domain.model.study.BadgeType.SILVER_STREAK,
        com.example.upscmate.domain.model.study.BadgeType.SILVER_CARDS,
        com.example.upscmate.domain.model.study.BadgeType.SILVER_ACCURACY -> Color(0xFFC0C0C0) // Silver

        com.example.upscmate.domain.model.study.BadgeType.GOLD_STREAK,
        com.example.upscmate.domain.model.study.BadgeType.GOLD_CARDS,
        com.example.upscmate.domain.model.study.BadgeType.GOLD_ACCURACY -> Color(0xFFFFD700) // Gold

        com.example.upscmate.domain.model.study.BadgeType.PLATINUM_STREAK -> Color(0xFFE5E4E2) // Platinum
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = badgeColor.copy(alpha = 0.1f)
        ),
        border = BorderStroke(2.dp, badgeColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Badge icon
            Card(
                shape = CircleShape,
                colors = CardDefaults.cardColors(containerColor = badgeColor),
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    val icon = when {
                        badge.type.name.contains("STREAK") -> Icons.Default.Timer
                        badge.type.name.contains("CARDS") -> Icons.Default.ViewAgenda
                        else -> Icons.Default.Check
                    }

                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Badge details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = badge.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )

                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}