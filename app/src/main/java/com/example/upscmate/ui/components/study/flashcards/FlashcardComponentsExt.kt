package com.example.upscmate.ui.components.study.flashcards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.flashcard.DeckCreationState
import com.example.upscmate.data.model.study.flashcard.Difficulty
import com.example.upscmate.data.model.study.flashcard.FlashCardDeck
import com.example.upscmate.data.model.study.flashcard.FlashCardState
import com.example.upscmate.domain.model.study.Badge
import com.example.upscmate.domain.model.study.BadgeType
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.FlashCardViewModel
import com.example.upscmate.util.toTitleCase

/**
 * Dialog for creating new flashcard decks
 */
@Composable
fun CreateDeckDialog(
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

/**
 * Dialog for creating new flashcards
 */
@Composable
fun CreateCardDialog(
    creationState: DeckCreationState,
    onDismiss: () -> Unit,
    onFrontChange: (String) -> Unit,
    onBackChange: (String) -> Unit,
    onHintChange: (String) -> Unit,
    onToggleHint: (Boolean) -> Unit,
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
                AnimatedCardPreview(
                    front = creationState.tempCardFront,
                    back = creationState.tempCardBack,
                    hint = if (creationState.enableHint) creationState.tempCardHint else "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )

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
                
                // Add AI suggestions based on the front text
                AIFlashcardSuggestions(
                    topic = creationState.tempCardFront,
                    onSuggestionAccepted = { suggestion ->
                        // When a suggestion is accepted, update the front and back text
                        onFrontChange(suggestion.front)
                        onBackChange(suggestion.back)
                        // If the suggestion has a hint, enable and set it
                        if (suggestion.hint?.isNotBlank() == true) {
                            onToggleHint(true)
                            onHintChange(suggestion.hint)
                        }
                    },
                    isVisible = creationState.tempCardFront.length > 3,
                    modifier = Modifier.fillMaxWidth()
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

                // Hint toggle and field
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = creationState.enableHint,
                        onCheckedChange = onToggleHint,
                        colors = CheckboxDefaults.colors(
                            checkedColor = ThemeConfig.AppColors.study
                        )
                    )
                    Text("Enable Hint")
                }

                AnimatedVisibility(visible = creationState.enableHint) {
                    OutlinedTextField(
                        value = creationState.tempCardHint,
                        onValueChange = onHintChange,
                        label = { Text("Hint (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.study,
                            focusedLabelColor = ThemeConfig.AppColors.study,
                            cursorColor = ThemeConfig.AppColors.study
                        )
                    )
                }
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

/**
 * Dialog for displaying achievement badges
 */
@Composable
fun BadgeAwardDialog(
    badges: List<Badge>,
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

/**
 * Display for individual achievement badge
 */
@Composable
fun BadgeItem(badge: Badge) {
    val badgeColor = when (badge.type) {
        BadgeType.BRONZE_STREAK,
        BadgeType.BRONZE_CARDS,
        BadgeType.BRONZE_ACCURACY -> Color(0xFFCD7F32) // Bronze

        BadgeType.SILVER_STREAK,
        BadgeType.SILVER_CARDS,
        BadgeType.SILVER_ACCURACY -> Color(0xFFC0C0C0) // Silver

        BadgeType.GOLD_STREAK,
        BadgeType.GOLD_CARDS,
        BadgeType.GOLD_ACCURACY -> Color(0xFFFFD700) // Gold

        BadgeType.PLATINUM_STREAK -> Color(0xFFE5E4E2) // Platinum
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

/**
 * Screen for selecting a flashcard deck
 */
@Composable
fun DeckSelectionScreen(
    decks: List<FlashCardDeck>,
    onDeckSelected: (FlashCardDeck) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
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

/**
 * Card component for displaying a flashcard deck
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckCard(
    deck: FlashCardDeck,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Card elevation animation
    var isHovered by remember { mutableStateOf(false) }
    val elevationAnimation by animateFloatAsState(
        targetValue = if (isHovered) 8f else 2f,
        animationSpec = tween(100) // Faster animation for better responsiveness
    )
    
    // Format the deck name to Title Case
    val formattedDeckName = remember(deck.name) {
        deck.name.toTitleCase()
    }
    
    Card(
        onClick = {
            // Apply immediate visual feedback and then trigger the onClick action
            isHovered = true
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevationAnimation.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(16.dp), // More rounded corners
        border = BorderStroke(1.dp, ThemeConfig.AppColors.study.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ThemeConfig.AppColors.study.copy(alpha = 0.07f),
                            ThemeConfig.AppColors.study.copy(alpha = 0.17f)
                        ),
                        startY = 0f,
                        endY = 500f
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp) // Increased padding
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp) // Increased spacing
            ) {
                Text(
                    text = formattedDeckName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold // Slightly bolder font
                    ),
                    color = ThemeConfig.AppColors.study,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "${deck.cards.size} cards",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
                )
                
                // Show card completion chart with additional padding
                DeckProgressChart(
                    totalCards = deck.cards.size,
                    easyCounts = deck.cards.count { it.difficulty == Difficulty.EASY },
                    mediumCounts = deck.cards.count { it.difficulty == Difficulty.MEDIUM },
                    hardCounts = deck.cards.count { it.difficulty == Difficulty.HARD },
                    modifier = Modifier
                        .height(40.dp) // Reduced height for better proportions
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp) // Extra padding around the progress bar
                )
            }
        }
    }
}

/**
 * Screen for reviewing flashcards
 */
@Composable
fun FlashCardReviewScreen(
    state: FlashCardState,
    viewModel: FlashCardViewModel,
    onFlipCard: () -> Unit,
    onMarkDifficulty: (Difficulty) -> Unit,
    onResetDeck: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Add filter chips at the top
        DifficultyFilterChips(
            currentFilter = state.filterMode,
            onFilterSelected = viewModel::setFilterMode,
            modifier = Modifier.fillMaxWidth()
        )
        
        // Progress chart
        ReviewProgressChart(
            totalCards = state.currentDeck?.cards?.size ?: 0,
            reviewedCount = state.reviewedCards,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(bottom = 16.dp)
        )

        if (state.currentCard != null) {
            // Key for animation - change when card changes
            val cardKey = state.currentCard.id.toString() + state.reviewedCards
            
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(300)) + 
                        slideInVertically(
                            animationSpec = tween(300), 
                            initialOffsetY = { it / 10 }
                        ),
                exit = fadeOut(animationSpec = tween(300)) + 
                       slideOutVertically(
                           animationSpec = tween(300), 
                           targetOffsetY = { -it / 10 }
                       ),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                SwipeableFlashCard(
                    card = state.currentCard,
                    isFlipped = state.isCardFlipped,
                    onFlip = onFlipCard,
                    onSwipeLeft = {
                        onMarkDifficulty(Difficulty.HARD)
                    },
                    onSwipeRight = {
                        onMarkDifficulty(Difficulty.EASY)
                    },
                    modifier = Modifier.fillMaxSize()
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
                
                // Show a streak summary
                val streak by viewModel.studyStreak.collectAsState()
                
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Your Current Streak",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ThemeConfig.AppColors.study
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = ThemeConfig.AppColors.study,
                                modifier = Modifier.size(28.dp)
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = "${streak.currentStreak} day${if (streak.currentStreak != 1) "s" else ""}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = ThemeConfig.AppColors.study
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Best: ${streak.longestStreak} days",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            
                            Text(
                                text = "Total: ${streak.studyDates.size} days",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onResetDeck,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeConfig.AppColors.study
                        )
                    ) {
                        Text("Review Again")
                    }
                    
                    Button(
                        onClick = {
                            viewModel.setNavigateToLeaderboard(true)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeConfig.AppColors.memory
                        )
                    ) {
                        Text("View Leaderboard")
                    }
                }
            }
        }
    }
}