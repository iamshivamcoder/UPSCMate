package com.example.upscmate.ui.screens.syllabus

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.cards.ThemedCard
import com.example.upscmate.ui.components.syllabus.ProgressCard
import com.example.upscmate.ui.components.syllabus.ActionItem
import com.example.upscmate.ui.components.syllabus.ProgressBar
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(navController: NavController) {
    var isPreliminaryExpanded by remember { mutableStateOf(false) }
    var isMainsExpanded by remember { mutableStateOf(false) }
    var isOptionalExpanded by remember { mutableStateOf(false) }

    // Progress tracking states (replace with actual progress from ViewModel later)
    val prelimsProgress = remember { mutableStateOf(0.45f) }
    val mainsProgress = remember { mutableStateOf(0.30f) }
    val optionalProgress = remember { mutableStateOf(0.25f) }
    
    // Remove unused variable
    // val overallProgress = (prelimsProgress.value + mainsProgress.value + optionalProgress.value) / 3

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
            // Overall Progress Section
            item {
                OverallProgressCard(
                    prelimsProgress = prelimsProgress.value,
                    mainsProgress = mainsProgress.value,
                    optionalProgress = optionalProgress.value
                )
            }

            // Progress Breakdown Section
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { navController.navigate("syllabus_progress") },
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Progress Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        ProgressBreakdownItem(
                            label = "Prelims",
                            progress = prelimsProgress.value,
                            color = ThemeConfig.AppColors.study
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        ProgressBreakdownItem(
                            label = "Mains",
                            progress = mainsProgress.value,
                            color = ThemeConfig.AppColors.practice
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        ProgressBreakdownItem(
                            label = "Optional",
                            progress = optionalProgress.value,
                            color = ThemeConfig.AppColors.focus
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View Details",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.study
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "View Details",
                                tint = ThemeConfig.AppColors.study,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Preliminary Section
            item {
                CollapsibleSection(
                    title = "Preliminary Examination",
                    icon = Icons.Default.School,
                    color = ThemeConfig.AppColors.study,
                    isExpanded = isPreliminaryExpanded,
                    onToggle = { isPreliminaryExpanded = !isPreliminaryExpanded },
                    progress = prelimsProgress.value
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Screen.preliminarySubjects.forEach { subject ->
                            ProgressCard(
                                title = subject.title,
                                progress = prelimsProgress.value,
                                color = ThemeConfig.AppColors.study,
                                onClick = { 
                                    // Navigate to the subject detail screen instead
                                    navController.navigate("subject_detail/1?name=${subject.title}")
                                }
                            )
                        }
                    }
                }
            }

            // Mains Section
            item {
                CollapsibleSection(
                    title = "Mains Examination",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    color = ThemeConfig.AppColors.practice,
                    isExpanded = isMainsExpanded,
                    onToggle = { isMainsExpanded = !isMainsExpanded },
                    progress = mainsProgress.value
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Screen.mainsPapers.forEach { paper ->
                            ProgressCard(
                                title = paper.title,
                                progress = mainsProgress.value,
                                color = ThemeConfig.AppColors.practice,
                                onClick = { navController.navigate(paper.route) }
                            )
                        }
                    }
                }
            }

            // Optional Section
            item {
                CollapsibleSection(
                    title = "Optional Papers",
                    icon = Icons.Default.AutoStories,
                    color = ThemeConfig.AppColors.focus,
                    isExpanded = isOptionalExpanded,
                    onToggle = { isOptionalExpanded = !isOptionalExpanded },
                    progress = optionalProgress.value
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Screen.optionalPapers.forEach { paper ->
                            ProgressCard(
                                title = paper.title,
                                progress = optionalProgress.value,
                                color = ThemeConfig.AppColors.focus,
                                onClick = { navController.navigate(paper.route) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OverallProgressCard(
    prelimsProgress: Float,
    mainsProgress: Float,
    optionalProgress: Float,
    modifier: Modifier = Modifier
) {
    val overallProgress = (prelimsProgress + mainsProgress + optionalProgress) / 3

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Overall Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.study
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { overallProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = ThemeConfig.AppColors.study,
                    trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                    strokeWidth = 8.dp
                )
                Text(
                    text = "${(overallProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.study
                )
            }
        }
    }
}

@Composable
fun ProgressBreakdownCard(
    prelimsProgress: Float,
    mainsProgress: Float,
    optionalProgress: Float,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Progress Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ProgressBreakdownItem(
                label = "Prelims",
                progress = prelimsProgress,
                color = ThemeConfig.AppColors.study
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ProgressBreakdownItem(
                label = "Mains",
                progress = mainsProgress,
                color = ThemeConfig.AppColors.practice
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ProgressBreakdownItem(
                label = "Optional",
                progress = optionalProgress,
                color = ThemeConfig.AppColors.focus
            )
        }
    }
}

@Composable
fun ProgressBreakdownItem(
    label: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = color
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun CollapsibleSection(
    title: String,
    icon: ImageVector,
    color: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    progress: Float? = null,
    content: @Composable () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Section header with toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Section icon
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                
                // Title and progress bar column
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = color
                    )
                    if (progress != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = color,
                            trackColor = color.copy(alpha = 0.1f)
                        )
                    }
                }
                
                // Expand/collapse arrow
                val rotationState by animateFloatAsState(
                    targetValue = if (isExpanded) 180f else 0f,
                    label = "Arrow Rotation"
                )
                
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = color,
                    modifier = Modifier.rotate(rotationState)
                )
            }
            
            // Divider when expanded
            if (isExpanded) {
                HorizontalDivider(
                    color = color.copy(alpha = 0.1f),
                    thickness = 1.dp
                )
            }
            
            // Expandable content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    content()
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

@Composable
private fun SubjectCard(
    title: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.UI.cardBackground,
            contentColor = color
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = color
            )
            
            Text(
                text = "Click to view details",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.UI.textSecondary
            )
        }
    }
}