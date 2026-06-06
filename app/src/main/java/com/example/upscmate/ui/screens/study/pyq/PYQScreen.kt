package com.example.upscmate.ui.screens.study.pyq

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Score
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

data class PrelimsPaper(
    val year: Int,
    val totalQuestions: Int,
    val categories: List<SubjectCategory>,
    val difficultyLevel: String,
    val averageScore: Float
)

data class SubjectCategory(
    val name: String,
    val questionCount: Int,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PYQScreen(
    navController: NavController
) {
    val papers = remember {
        listOf(
            PrelimsPaper(
                year = 2023,
                totalQuestions = 100,
                categories = listOf(
                    SubjectCategory("History", 15, ThemeConfig.AppColors.history),
                    SubjectCategory("Geography", 15, ThemeConfig.AppColors.geography),
                    SubjectCategory("Polity", 15, ThemeConfig.AppColors.polity),
                    SubjectCategory("Economy", 15, ThemeConfig.AppColors.economy),
                    SubjectCategory("Science", 15, ThemeConfig.AppColors.science),
                    SubjectCategory("Environment", 15, ThemeConfig.AppColors.environment),
                    SubjectCategory("Current Affairs", 10, ThemeConfig.AppColors.current_affairs)
                ),
                difficultyLevel = "High",
                averageScore = 85.5f
            ),
            PrelimsPaper(
                year = 2022,
                totalQuestions = 100,
                categories = listOf(
                    SubjectCategory("History", 18, ThemeConfig.AppColors.history),
                    SubjectCategory("Geography", 12, ThemeConfig.AppColors.geography),
                    SubjectCategory("Polity", 15, ThemeConfig.AppColors.polity),
                    SubjectCategory("Economy", 20, ThemeConfig.AppColors.economy),
                    SubjectCategory("Science", 12, ThemeConfig.AppColors.science),
                    SubjectCategory("Environment", 13, ThemeConfig.AppColors.environment),
                    SubjectCategory("Current Affairs", 10, ThemeConfig.AppColors.current_affairs)
                ),
                difficultyLevel = "Medium",
                averageScore = 92.0f
            ),
            PrelimsPaper(
                year = 2021,
                totalQuestions = 100,
                categories = listOf(
                    SubjectCategory("History", 20, ThemeConfig.AppColors.history),
                    SubjectCategory("Geography", 15, ThemeConfig.AppColors.geography),
                    SubjectCategory("Polity", 12, ThemeConfig.AppColors.polity),
                    SubjectCategory("Economy", 18, ThemeConfig.AppColors.economy),
                    SubjectCategory("Science", 15, ThemeConfig.AppColors.science),
                    SubjectCategory("Environment", 12, ThemeConfig.AppColors.environment),
                    SubjectCategory("Current Affairs", 8, ThemeConfig.AppColors.current_affairs)
                ),
                difficultyLevel = "Medium-High",
                averageScore = 88.5f
            ),
            PrelimsPaper(
                year = 2020,
                totalQuestions = 100,
                categories = listOf(
                    SubjectCategory("History", 16, ThemeConfig.AppColors.history),
                    SubjectCategory("Geography", 14, ThemeConfig.AppColors.geography),
                    SubjectCategory("Polity", 18, ThemeConfig.AppColors.polity),
                    SubjectCategory("Economy", 16, ThemeConfig.AppColors.economy),
                    SubjectCategory("Science", 14, ThemeConfig.AppColors.science),
                    SubjectCategory("Environment", 14, ThemeConfig.AppColors.environment),
                    SubjectCategory("Current Affairs", 8, ThemeConfig.AppColors.current_affairs)
                ),
                difficultyLevel = "High",
                averageScore = 82.0f
            ),
            PrelimsPaper(
                year = 2019,
                totalQuestions = 100,
                categories = listOf(
                    SubjectCategory("History", 15, ThemeConfig.AppColors.history),
                    SubjectCategory("Geography", 15, ThemeConfig.AppColors.geography),
                    SubjectCategory("Polity", 15, ThemeConfig.AppColors.polity),
                    SubjectCategory("Economy", 15, ThemeConfig.AppColors.economy),
                    SubjectCategory("Science", 15, ThemeConfig.AppColors.science),
                    SubjectCategory("Environment", 15, ThemeConfig.AppColors.environment),
                    SubjectCategory("Current Affairs", 10, ThemeConfig.AppColors.current_affairs)
                ),
                difficultyLevel = "Medium",
                averageScore = 90.0f
            )
        )
    }

    var selectedYear by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Previous Year Papers",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OverallStatsCard(papers)
            }

            // PERFORMANCE: Provide a stable unique key to LazyColumn items
            // This prevents unnecessary re-renders of unmodified YearCards when selectedYear changes
            items(
                items = papers,
                key = { it.year }
            ) { paper ->
                YearCard(
                    paper = paper,
                    isExpanded = selectedYear == paper.year,
                    onClick = {
                        selectedYear = if (selectedYear == paper.year) null else paper.year
                    }
                )
            }
        }
    }
}

@Composable
fun OverallStatsCard(papers: List<PrelimsPaper>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Overall Analysis",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = ThemeConfig.AppColors.focus
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    icon = Icons.Default.Assessment,
                    value = papers.size.toString(),
                    label = "Years",
                    color = ThemeConfig.AppColors.focus
                )
                StatItem(
                    icon = Icons.Default.QuestionAnswer,
                    value = papers.first().totalQuestions.toString(),
                    label = "Questions/Paper",
                    color = ThemeConfig.AppColors.important
                )
                StatItem(
                    icon = Icons.Default.Score,
                    value = "%.1f".format(papers.map { it.averageScore }.average()),
                    label = "Avg Score",
                    color = ThemeConfig.AppColors.success
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearCard(
    paper: PrelimsPaper,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UPSC CSE ${paper.year}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Show less" else "Show more"
                )
            }

            // Basic info always visible
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DifficultyChip(paper.difficultyLevel)
                Text(
                    text = "Avg Score: ${paper.averageScore}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ThemeConfig.AppColors.getTextColor(false)
                )
            }

            // Expandable content
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Subject distribution
                    Text(
                        text = "Subject Distribution",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    paper.categories.forEach { category ->
                        SubjectProgressBar(
                            subject = category.name,
                            questionCount = category.questionCount,
                            totalQuestions = paper.totalQuestions,
                            color = category.color
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { /* TODO: Implement view questions */ },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemeConfig.AppColors.focus
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("View Questions")
                        }
                        
                        OutlinedButton(
                            onClick = { /* TODO: Implement download */ },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = ThemeConfig.AppColors.focus
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Download PDF")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DifficultyChip(difficulty: String) {
    val (backgroundColor, textColor) = when (difficulty) {
        "High" -> ThemeConfig.AppColors.important.copy(alpha = 0.1f) to ThemeConfig.AppColors.important
        "Medium-High" -> ThemeConfig.AppColors.warning.copy(alpha = 0.1f) to ThemeConfig.AppColors.warning
        else -> ThemeConfig.AppColors.success.copy(alpha = 0.1f) to ThemeConfig.AppColors.success
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = difficulty,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium
            ),
            color = textColor
        )
    }
}

@Composable
fun StatItem(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = color.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun SubjectProgressBar(
    subject: String,
    questionCount: Int,
    totalQuestions: Int,
    color: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.getTextColor(false)
            )
            Text(
                text = "$questionCount Questions",
                style = MaterialTheme.typography.bodyMedium,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { questionCount.toFloat() / totalQuestions },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}