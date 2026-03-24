package com.example.upscmate.ui.components.study.flashcards

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.upscmate.domain.model.study.StudyStreak
import com.example.upscmate.ui.theme.ThemeConfig
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Data class representing a user's position on the leaderboard
 */
data class LeaderboardEntry(
    val rank: Int,
    val username: String,
    val streakDays: Int,
    val totalCards: Int,
    val isCurrentUser: Boolean = false
)

/**
 * A component that displays a leaderboard of study streaks
 */
@Composable
fun FlashcardLeaderboard(
    entries: List<LeaderboardEntry>,
    currentUserStreak: StudyStreak,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = ThemeConfig.AppColors.study,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Study Streak Leaderboard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ThemeConfig.AppColors.study
                    )
                }
                
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Show less" else "Show more",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            
            // Current user's streak summary
            CurrentUserStreak(streak = currentUserStreak)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Show leaderboard if expanded
            if (expanded && entries.isNotEmpty()) {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                
                // Top 3 podium
                val topThree = entries.take(3)
                if (topThree.isNotEmpty()) {
                    TopThreePodium(entries = topThree)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Rest of the leaderboard
                if (entries.size > 3) {
                    Text(
                        text = "Full Leaderboard",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LazyColumn(
                        modifier = Modifier.height(
                            (entries.size.coerceAtMost(7) * 48).dp
                        )
                    ) {
                        itemsIndexed(entries) { index, entry ->
                            LeaderboardEntryRow(
                                entry = entry,
                                showDivider = index < entries.size - 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentUserStreak(
    streak: StudyStreak,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Streak icon
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ThemeConfig.AppColors.memory.copy(alpha = 0.8f),
                            ThemeConfig.AppColors.memory.copy(alpha = 0.2f)
                        )
                    )
                )
        ) {
            Icon(
                imageVector = Icons.Default.Whatshot,
                contentDescription = "Streak",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // Streak details
        Column {
            Text(
                text = "${streak.currentStreak} day${if (streak.currentStreak != 1) "s" else ""} streak",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "Best: ${streak.longestStreak} days | Total: ${streak.studyDates.size} days",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun TopThreePodium(
    entries: List<LeaderboardEntry>,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
        modifier = modifier.fillMaxWidth()
    ) {
        // 2nd place
        if (entries.size > 1) {
            PodiumColumn(
                rank = 2,
                username = entries[1].username,
                streakDays = entries[1].streakDays,
                height = 0.8f,
                isCurrentUser = entries[1].isCurrentUser,
                modifier = Modifier.weight(1f)
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }
        
        // 1st place
        if (entries.isNotEmpty()) {
            PodiumColumn(
                rank = 1,
                username = entries[0].username,
                streakDays = entries[0].streakDays,
                height = 1f,
                isCurrentUser = entries[0].isCurrentUser,
                modifier = Modifier.weight(1f)
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }
        
        // 3rd place
        if (entries.size > 2) {
            PodiumColumn(
                rank = 3,
                username = entries[2].username,
                streakDays = entries[2].streakDays,
                height = 0.6f,
                isCurrentUser = entries[2].isCurrentUser,
                modifier = Modifier.weight(1f)
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun PodiumColumn(
    rank: Int,
    username: String,
    streakDays: Int,
    height: Float,
    isCurrentUser: Boolean,
    modifier: Modifier = Modifier
) {
    val podiumColors = when (rank) {
        1 -> Color(0xFFFFD700) to Color(0xFFFFF4D1) // Gold
        2 -> Color(0xFFC0C0C0) to Color(0xFFEFEFEF) // Silver
        3 -> Color(0xFFCD7F32) to Color(0xFFFFECCF) // Bronze
        else -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // User avatar/icon
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (isCurrentUser)
                        ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
        ) {
            RankIcon(rank = rank)
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Username
        Text(
            text = username,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Streak count
        Text(
            text = "$streakDays days",
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Podium column
        Box(
            modifier = Modifier
                .height((height * 80).dp)
                .width(60.dp)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            podiumColors.first,
                            podiumColors.second
                        )
                    )
                )
        ) {
            Text(
                text = "$rank",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun RankIcon(rank: Int) {
    val (icon, tint) = when (rank) {
        1 -> Icons.Default.EmojiEvents to Color(0xFFFFD700) // Gold
        2 -> Icons.Default.EmojiEvents to Color(0xFFC0C0C0) // Silver 
        3 -> Icons.Default.EmojiEvents to Color(0xFFCD7F32) // Bronze
        else -> Icons.Default.Person to MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Icon(
        imageVector = icon,
        contentDescription = "Rank $rank",
        tint = tint,
        modifier = Modifier.size(24.dp)
    )
}

@Composable
private fun LeaderboardEntryRow(
    entry: LeaderboardEntry,
    showDivider: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .background(
                    if (entry.isCurrentUser)
                        ThemeConfig.AppColors.study.copy(alpha = 0.05f)
                    else
                        Color.Transparent,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(8.dp)
        ) {
            // Rank number
            Text(
                text = "${entry.rank}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Username
            Text(
                text = entry.username,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            
            // Streak count
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Whatshot,
                    contentDescription = null,
                    tint = if (entry.streakDays > 7)
                        ThemeConfig.AppColors.important
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${entry.streakDays}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Cards reviewed
            Text(
                text = "${entry.totalCards} cards",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        
        if (showDivider) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}