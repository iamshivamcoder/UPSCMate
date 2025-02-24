package com.example.upscmate.ui.screens.syllabus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.*
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UPSC Syllabus") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.study,
                    navigationIconContentColor = ThemeConfig.AppColors.study
                )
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
            // Preliminary Section
            item { 
                SectionTitle(
                    title = "Preliminary Examination",
                    color = ThemeConfig.AppColors.study
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Screen.preliminarySubjects.forEach { subject ->
                        ProgressCard(
                            title = subject.title,
                            subtitle = "Click to view syllabus",
                            progress = 0f, // You can add actual progress tracking later
                            color = ThemeConfig.AppColors.study,
                            onClick = { navController.navigate(subject.route) }
                        )
                    }
                }
            }

            // Mains Section
            item {
                SectionTitle(
                    title = "Mains Examination",
                    color = ThemeConfig.AppColors.practice
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Screen.mainsPapers.forEach { paper ->
                        ProgressCard(
                            title = paper.title,
                            subtitle = "Click to view syllabus",
                            progress = 0f, // You can add actual progress tracking later
                            color = ThemeConfig.AppColors.practice,
                            onClick = { navController.navigate(paper.route) }
                        )
                    }
                }
            }

            // Optional Section
            item {
                SectionTitle(
                    title = "Optional Papers",
                    color = ThemeConfig.AppColors.focus
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Screen.optionalPapers.forEach { paper ->
                        ProgressCard(
                            title = paper.title,
                            subtitle = "Click to view syllabus",
                            progress = 0f, // You can add actual progress tracking later
                            color = ThemeConfig.AppColors.focus,
                            onClick = { navController.navigate(paper.route) }
                        )
                    }
                }
            }

            // Additional Resources
            item {
                SectionTitle(
                    title = "Study Resources",
                    color = ThemeConfig.AppColors.reading
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionItem(
                        title = "Previous Year Papers",
                        subtitle = "Practice with past exam questions",
                        icon = Icons.Default.History,
                        onClick = { navController.navigate(Screen.PYQ.route) },
                        color = ThemeConfig.AppColors.memory
                    )
                    ActionItem(
                        title = "Study Materials",
                        subtitle = "Recommended books and notes",
                        icon = Icons.Default.MenuBook,
                        onClick = { navController.navigate(Screen.ResourceBank.route) },
                        color = ThemeConfig.AppColors.reading
                    )
                    ActionItem(
                        title = "Progress Tracker",
                        subtitle = "Track your syllabus completion",
                        icon = Icons.Default.Timeline,
                        onClick = { navController.navigate(Screen.SyllabusTracker.route) },
                        color = ThemeConfig.AppColors.important
                    )
                }
            }
        }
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