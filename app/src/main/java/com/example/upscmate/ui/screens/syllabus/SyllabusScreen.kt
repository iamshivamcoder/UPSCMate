package com.example.upscmate.ui.screens.syllabus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.*
import com.example.upscmate.ui.theme.ThemeConfig

data class CourseInfo(val title: String, val progress: Float)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(navController: NavController) {
    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)

    Scaffold(
        topBar = {
            ThemedTopBar(
                title = "UPSC Syllabus",
                themeColor = ThemeConfig.AppColors.study,
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Back",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preliminary
            item {
                SectionTitle(
                    title = "Preliminary Examination",
                    color = ThemeConfig.AppColors.study
                )
            }

            item {
                ProgressCard(
                    title = "CSAT Paper I",
                    subtitle = "General Studies",
                    progress = 0.75f,
                    color = ThemeConfig.AppColors.study,
                    onClick = { navController.navigate("syllabus/preliminary") }
                )
            }

            item {
                ProgressCard(
                    title = "CSAT Paper II",
                    subtitle = "Aptitude Test",
                    progress = 0.60f,
                    color = ThemeConfig.AppColors.study,
                    onClick = { navController.navigate("syllabus/preliminary_csat") }
                )
            }

            // Mains
            item {
                SectionTitle(
                    title = "Mains Examination",
                    color = ThemeConfig.AppColors.practice
                )
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(4) { index ->
                        ProgressCard(
                            title = "General Studies ${index + 1}",
                            subtitle = getGSDescription(index),
                            progress = getGSProgress(index),
                            color = ThemeConfig.AppColors.practice,
                            onClick = { navController.navigate("syllabus/mains/gs${index + 1}") }
                        )
                    }
                }
            }

            item {
                ProgressCard(
                    title = "Essay Paper",
                    subtitle = "Essay Writing Skills",
                    progress = 0.45f,
                    color = ThemeConfig.AppColors.writing,
                    onClick = { navController.navigate("syllabus/mains/essay") }
                )
            }

            // Optional
            item {
                SectionTitle(
                    title = "Optional Subject",
                    color = ThemeConfig.AppColors.focus
                )
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(2) { index ->
                        ProgressCard(
                            title = "Optional Paper ${index + 1}",
                            subtitle = "Subject: Public Administration",
                            progress = 0.30f,
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate("syllabus/optional/paper${index + 1}") }
                        )
                    }
                }
            }

            // Study Resources
            item {
                SectionTitle(
                    title = "Study Resources",
                    color = ThemeConfig.AppColors.reading
                )
            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionItem(
                        title = "Previous Year Papers",
                        subtitle = "Practice with past exam questions",
                        icon = Icons.Default.History,
                        onClick = { /* TODO */ },
                        color = ThemeConfig.AppColors.memory
                    )
                    
                    ActionItem(
                        title = "Reference Materials",
                        subtitle = "Recommended books and study materials",
                        icon = Icons.Default.MenuBook,
                        onClick = { /* TODO */ },
                        color = ThemeConfig.AppColors.reading
                    )
                    
                    ActionItem(
                        title = "Important Topics",
                        subtitle = "Focus on high-priority subjects",
                        icon = Icons.Default.Star,
                        onClick = { /* TODO */ },
                        color = ThemeConfig.AppColors.important
                    )
                }
            }
        }
    }
}

private fun getGSDescription(index: Int): String {
    return when (index) {
        0 -> "History, Geography, Society"
        1 -> "Governance, Constitution, Social Justice"
        2 -> "Economy, Science & Tech, Environment"
        3 -> "Ethics, Integrity, Aptitude"
        else -> ""
    }
}

private fun getGSProgress(index: Int): Float {
    return when (index) {
        0 -> 0.65f
        1 -> 0.55f
        2 -> 0.45f
        3 -> 0.35f
        else -> 0f
    }
}

@Composable
private fun CourseCard(
    title: String,
    progress: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ThemedCard(
        modifier = modifier.fillMaxWidth(),
        color = ThemeConfig.AppColors.getSurfaceColor(1)
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = ThemeConfig.AppColors.study
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ThemeConfig.AppColors.study
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            ProgressBar(
                progress = progress,
                color = ThemeConfig.AppColors.study,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}