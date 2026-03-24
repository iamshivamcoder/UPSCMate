package com.example.upscmate.ui.screens.practice.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.cards.ThemedCard
import com.example.upscmate.ui.theme.ThemeConfig
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengeScreen(navController: NavController) {
    val today = remember { Calendar.getInstance() }
    val formatter = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }
    var hasAttemptedToday by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Daily Challenge",
                        color = ThemeConfig.AppColors.practice,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.practice
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Date Card
            ThemedCard(
                color = ThemeConfig.AppColors.practice.copy(alpha = 0.1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Today's Challenge",
                            style = MaterialTheme.typography.titleMedium,
                            color = ThemeConfig.AppColors.practice
                        )
                        Text(
                            text = formatter.format(today.time),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.practice.copy(alpha = 0.7f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = ThemeConfig.AppColors.practice,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Challenge Details
            ThemedCard(
                color = ThemeConfig.AppColors.practice.copy(alpha = 0.1f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChallengeDetailItem(
                        icon = Icons.Default.Quiz,
                        title = "Questions",
                        value = "10 Questions"
                    )
                    ChallengeDetailItem(
                        icon = Icons.Default.Timer,
                        title = "Time Limit",
                        value = "15 Minutes"
                    )
                    ChallengeDetailItem(
                        icon = Icons.Default.Star,
                        title = "Points",
                        value = "100 Points"
                    )
                }
            }

            // Streak Information
            ThemedCard(
                color = ThemeConfig.AppColors.memory.copy(alpha = 0.1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Current Streak",
                            style = MaterialTheme.typography.titleMedium,
                            color = ThemeConfig.AppColors.memory
                        )
                        Text(
                            text = "5 Days",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ThemeConfig.AppColors.memory
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = null,
                        tint = ThemeConfig.AppColors.memory,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { /* Start challenge */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!hasAttemptedToday) 
                        ThemeConfig.AppColors.practice 
                    else 
                        MaterialTheme.colorScheme.surfaceVariant
                ),
                enabled = !hasAttemptedToday
            ) {
                Text(
                    if (!hasAttemptedToday) 
                        "Start Today's Challenge" 
                    else 
                        "Challenge Completed"
                )
            }
        }
    }
}

@Composable
private fun ChallengeDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ThemeConfig.AppColors.practice,
            modifier = Modifier.size(24.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.practice
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = ThemeConfig.AppColors.practice
            )
        }
    }
}