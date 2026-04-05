package com.example.upscmate.ui.screens.study.recall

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Checkbox
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.TimePicker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.base.BaseScreen
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
fun ActiveRecallScreen(navController: NavController) {
    BaseScreen(
        title = "Active Recall",
        navController = navController
    ) { paddingValues ->
        ActiveRecallContent(
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
private fun ActiveRecallContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Welcome Message
        Text(
            text = "Test your understanding",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = ThemeConfig.AppColors.focus
        )
        
        Text(
            text = "Create and practice questions to reinforce your learning",
            style = MaterialTheme.typography.bodyLarge,
            color = ThemeConfig.AppColors.focus.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        // Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QuickActionButton(
                text = "Create Questions",
                icon = Icons.Default.Edit,
                onClick = { /* Feature under development */ },
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                text = "Practice Now",
                icon = Icons.Default.Psychology,
                onClick = { /* Feature under development */ },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recent Questions Section
        Text(
            text = "Sample Questions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ThemeConfig.AppColors.focus,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(getSampleQuestions()) { question ->
                QuestionCard(question)
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.focus.copy(alpha = 0.05f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "✨ Full Active Recall with custom question creation is coming soon!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = ThemeConfig.AppColors.focus.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ThemeConfig.AppColors.focus
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.focus,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionCard(question: RecallQuestion) {
    val subjectColor = when {
        question.topic.contains("Polity") -> ThemeConfig.AppColors.polity
        question.topic.contains("Economy") -> ThemeConfig.AppColors.economy
        question.topic.contains("History") -> ThemeConfig.AppColors.history
        question.topic.contains("Geography") -> ThemeConfig.AppColors.geography
        question.topic.contains("Science") -> ThemeConfig.AppColors.science
        question.topic.contains("Environment") -> ThemeConfig.AppColors.environment
        else -> ThemeConfig.AppColors.focus
    }

    Card(
        onClick = { /* View question details - under development */ },
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = subjectColor.copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = question.question,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = ThemeConfig.AppColors.getTextColor(true)
            )
            
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = subjectColor.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = question.topic,
                        style = MaterialTheme.typography.bodySmall,
                        color = subjectColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                
                if (question.difficulty.isNotEmpty()) {
                    val difficultyColor = when (question.difficulty) {
                        "Easy" -> ThemeConfig.AppColors.easy
                        "Medium" -> ThemeConfig.AppColors.medium
                        "Hard" -> ThemeConfig.AppColors.hard
                        else -> ThemeConfig.AppColors.expert_level
                    }
                    
                    Surface(
                        color = difficultyColor.copy(alpha = 0.1f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = question.difficulty,
                            style = MaterialTheme.typography.bodySmall,
                            color = difficultyColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class RecallQuestion(
    val question: String,
    val topic: String,
    val answer: String = "",
    val difficulty: String = ""  
)

private fun getSampleQuestions() = listOf(
    RecallQuestion(
        "What are the key features of the Indian Constitution?",
        "Indian Polity - Constitutional Framework",
        difficulty = "Medium"
    ),
    RecallQuestion(
        "Explain the difference between Fundamental Rights and Directive Principles.",
        "Indian Polity - Rights and Duties",
        difficulty = "Hard"
    ),
    RecallQuestion(
        "What is the role of the Finance Commission in India?",
        "Indian Economy - Fiscal Policy",
        difficulty = "Medium"
    ),
    RecallQuestion(
        "Discuss the major causes of the First War of Independence 1857.",
        "Modern Indian History",
        difficulty = "Easy"
    )
)