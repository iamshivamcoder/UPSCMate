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
import com.example.upscmate.ui.theme.ThemeConfig

data class SyllabusSection(
    val title: String,
    val color: Color,
    val items: List<SyllabusItem>
)

data class SyllabusItem(
    val title: String,
    val subtitle: String,
    val progress: Float,
    val route: String
)

data class ResourceItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(navController: NavController) {
    val sections = remember { getSyllabusSections() }
    val resources = remember { getStudyResources() }
    
    Scaffold(
        topBar = {
            SyllabusTopBar(
                onNavigateUp = { navController.navigateUp() }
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
            sections.forEach { section ->
                syllabusSection(section, navController)
            }
            
            studyResourcesSection(resources)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SyllabusTopBar(onNavigateUp: () -> Unit) {
    TopAppBar(
        title = { Text("UPSC Syllabus") },
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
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

private fun LazyListScope.syllabusSection(section: SyllabusSection, navController: NavController) {
    item {
        SectionTitle(
            title = section.title,
            color = section.color
        )
    }
    
    item {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            section.items.forEach { item ->
                ProgressCard(
                    title = item.title,
                    subtitle = item.subtitle,
                    progress = item.progress,
                    color = section.color,
                    onClick = { navController.navigate(item.route) }
                )
            }
        }
    }
}

private fun LazyListScope.studyResourcesSection(resources: List<ResourceItem>) {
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
            resources.forEach { resource ->
                ActionItem(
                    title = resource.title,
                    subtitle = resource.subtitle,
                    icon = resource.icon,
                    onClick = resource.onClick,
                    color = resource.color
                )
            }
        }
    }
}

private fun getSyllabusSections() = listOf(
    SyllabusSection(
        title = "Preliminary Examination",
        color = ThemeConfig.AppColors.study,
        items = listOf(
            SyllabusItem(
                title = "CSAT Paper I",
                subtitle = "General Studies",
                progress = 0.75f,
                route = "syllabus/preliminary"
            ),
            SyllabusItem(
                title = "CSAT Paper II",
                subtitle = "Aptitude Test",
                progress = 0.60f,
                route = "syllabus/preliminary_csat"
            )
        )
    ),
    SyllabusSection(
        title = "Mains Examination",
        color = ThemeConfig.AppColors.practice,
        items = buildList {
            addAll((1..4).map { index ->
                SyllabusItem(
                    title = "General Studies $index",
                    subtitle = getGSDescription(index - 1),
                    progress = calculateGSProgress(index - 1),
                    route = "syllabus/mains/gs$index"
                )
            })
            add(SyllabusItem(
                title = "Essay Paper",
                subtitle = "Essay Writing Skills",
                progress = 0.45f,
                route = "syllabus/mains/essay"
            ))
        }
    ),
    SyllabusSection(
        title = "Optional Subject",
        color = ThemeConfig.AppColors.focus,
        items = (1..2).map { index ->
            SyllabusItem(
                title = "Optional Paper $index",
                subtitle = "Subject: Public Administration",
                progress = 0.30f,
                route = "syllabus/optional/paper$index"
            )
        }
    )
)

private fun getStudyResources() = listOf(
    ResourceItem(
        title = "Previous Year Papers",
        subtitle = "Practice with past exam questions",
        icon = Icons.Default.History,
        color = ThemeConfig.AppColors.memory,
        onClick = { /* TODO */ }
    ),
    ResourceItem(
        title = "Reference Materials",
        subtitle = "Recommended books and study materials",
        icon = Icons.Default.MenuBook,
        color = ThemeConfig.AppColors.reading,
        onClick = { /* TODO */ }
    ),
    ResourceItem(
        title = "Important Topics",
        subtitle = "Focus on high-priority subjects",
        icon = Icons.Default.Star,
        color = ThemeConfig.AppColors.important,
        onClick = { /* TODO */ }
    )
)

private fun getGSDescription(index: Int): String = when (index) {
    0 -> "History, Geography, Society"
    1 -> "Governance, Constitution, Social Justice"
    2 -> "Economy, Science & Tech, Environment"
    3 -> "Ethics, Integrity, Aptitude"
    else -> ""
}

private fun calculateGSProgress(index: Int): Float = when (index) {
    0 -> 0.65f
    1 -> 0.55f
    2 -> 0.45f
    3 -> 0.35f
    else -> 0f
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