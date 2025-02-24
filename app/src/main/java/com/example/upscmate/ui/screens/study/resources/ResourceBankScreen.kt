package com.example.upscmate.ui.screens.study.resources

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
fun ResourceBankScreen(
    navController: NavController,
    viewModel: ResourceBankViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    
    Column(modifier = modifier.fillMaxSize()) {
        // Simple Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            IconButton(onClick = { navController.navigateUp() }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ThemeConfig.AppColors.research
                )
            }
            
            // Title
            Text(
                text = "Resource Bank",
                style = MaterialTheme.typography.titleLarge,
                color = ThemeConfig.AppColors.research,
                modifier = Modifier.weight(1f)
            )
            
            // Action icons
            IconButton(onClick = { /* Search function */ }) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search",
                    tint = ThemeConfig.AppColors.research
                )
            }
            
            IconButton(onClick = { /* Filter function */ }) {
                Icon(
                    Icons.Default.FilterList,
                    contentDescription = "Filter",
                    tint = ThemeConfig.AppColors.research
                )
            }
        }
        
        // Main content
        if (state.isLoading) {
            // Loading state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ThemeConfig.AppColors.research)
            }
        } else if (state.resources.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = ThemeConfig.AppColors.research.copy(alpha = 0.5f),
                        modifier = Modifier.size(80.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "No Resources Available",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Start adding resources to build your collection",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Resource list
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.resources) { resource ->
                    ResourceListItem(resource = resource)
                }
            }
        }
    }
}

@Composable
private fun ResourceListItem(resource: Resource) {
    val typeInfo = getResourceTypeInfo(resource.type)
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Handle click */ },
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(typeInfo.color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = typeInfo.icon,
                        contentDescription = null,
                        tint = typeInfo.color,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Title and subject
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = resource.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Text(
                        text = resource.subject,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Favorite icon
                if (resource.isFavorite) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorite",
                        tint = ThemeConfig.AppColors.special
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Description
            Text(
                text = resource.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Resource type
                Surface(
                    color = typeInfo.color.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = resource.type.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = typeInfo.color,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                
                // Download status
                if (resource.isDownloaded) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Downloaded",
                            modifier = Modifier.size(16.dp),
                            tint = ThemeConfig.AppColors.research
                        )
                        
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        Text(
                            text = "Downloaded",
                            style = MaterialTheme.typography.bodySmall,
                            color = ThemeConfig.AppColors.research
                        )
                    }
                }
            }
        }
    }
}

private data class ResourceTypeInfo(
    val icon: ImageVector,
    val color: Color
)

private fun getResourceTypeInfo(type: ResourceType): ResourceTypeInfo {
    return when (type) {
        ResourceType.BOOK -> ResourceTypeInfo(
            icon = Icons.Default.MenuBook,
            color = ThemeConfig.AppColors.reading
        )
        ResourceType.PDF -> ResourceTypeInfo(
            icon = Icons.Default.PictureAsPdf,
            color = ThemeConfig.AppColors.special
        )
        ResourceType.VIDEO -> ResourceTypeInfo(
            icon = Icons.Default.Videocam,
            color = ThemeConfig.AppColors.video_learning
        )
        ResourceType.WEBSITE -> ResourceTypeInfo(
            icon = Icons.Default.Language,
            color = ThemeConfig.AppColors.research
        )
        ResourceType.NOTES -> ResourceTypeInfo(
            icon = Icons.Default.Note,
            color = ThemeConfig.AppColors.notes
        )
        ResourceType.PRACTICE_SET -> ResourceTypeInfo(
            icon = Icons.Default.Quiz,
            color = ThemeConfig.AppColors.quiz
        )
        ResourceType.ARTICLE -> ResourceTypeInfo(
            icon = Icons.Default.Article,
            color = ThemeConfig.AppColors.writing
        )
    }
}