package com.example.upscmate.ui.screens.study.resources

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Note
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
import com.example.upscmate.ui.components.appbar.AppTopBar
import com.example.upscmate.ui.components.common.ErrorMessage
import com.example.upscmate.ui.components.common.IconContainer
import com.example.upscmate.ui.components.common.LoadingSpinner
import com.example.upscmate.ui.components.feedback.EmptyStateMessage
import com.example.upscmate.ui.components.feedback.ErrorMessageCard
import com.example.upscmate.ui.components.feedback.LoadingSpinner as FeedbackLoadingSpinner
import com.example.upscmate.ui.model.ResourceType
import com.example.upscmate.ui.model.UiResource
import com.example.upscmate.ui.theme.AppAlpha
import com.example.upscmate.ui.theme.AppShape
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.BackwardCompatColors
import com.example.upscmate.ui.theme.ThemeConfig
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

@Composable
fun ResourceBankScreen(
    navController: NavController,
    viewModel: ResourceBankViewModel = viewModel(),
    modifier: Modifier = Modifier,
    category: String? = null,
    subject: String? = null,
    type: String? = null
) {
    // Set the NavController for navigation
    LaunchedEffect(navController) {
        viewModel.setNavController(navController)
    }
    
    // Handle filter parameters if provided
    LaunchedEffect(category, subject, type) {
        if (category != null || subject != null || type != null) {
            viewModel.applyFilters(category, subject, type)
        }
    }
    
    val state by viewModel.state.collectAsState()
    
    Column(modifier = modifier.fillMaxSize()) {
        // Top App Bar
        AppTopBar(
            title = "Resource Bank",
            onBackClick = { navController.navigateUp() },
            actions = {
                IconButton(onClick = { viewModel.onSearchClicked() }) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search Resources",
                        tint = ThemeConfig.AppColors.research
                    )
                }
                
                IconButton(onClick = { viewModel.onFilterClicked() }) {
                    Icon(
                        Icons.Default.FilterList,
                        contentDescription = "Filter Resources",
                        tint = ThemeConfig.AppColors.research
                    )
                }
            }
        )
        
        // Main content with SwipeRefresh
        SwipeRefresh(
            state = rememberSwipeRefreshState(state.isLoading),
            onRefresh = { viewModel.loadResources() },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> {
                        FeedbackLoadingSpinner(
                            message = "Loading resources to help you prepare for the exam...",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    state.error != null -> {
                        ErrorMessageCard(
                            errorMessage = state.error ?: "Unknown error occurred",
                            onDismiss = { viewModel.loadResources() }
                        )
                        
                        // Add retry button at bottom
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorMessage(
                                message = "Couldn't load resources. Please try again.",
                                onRetry = { viewModel.loadResources() }
                            )
                        }
                    }
                    state.resources.isEmpty() -> {
                        EmptyResourcesMessage()
                    }
                    else -> {
                        ResourceListView(
                            resources = state.resources,
                            onResourceClick = { viewModel.onResourceClicked(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyResourcesMessage() {
    EmptyStateMessage(
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = ThemeConfig.AppColors.research,
                modifier = Modifier.size(AppSpacing.xxLarge * 2)
            )
        },
        title = "No Resources Available",
        message = "Start adding resources to build your collection for effective exam preparation"
    )
}

@Composable
fun ResourceListView(
    resources: List<UiResource>,
    onResourceClick: (UiResource) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(AppSpacing.contentPadding),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemSpacing)
    ) {
        items(
            items = resources,
            key = { it.id }
        ) { resource ->
            ResourceItemCard(
                resource = resource,
                onItemClick = { onResourceClick(resource) }
            )
        }
    }
}

@Composable
fun ResourceItemCard(
    resource: UiResource,
    onItemClick: () -> Unit
) {
    val typeInfo = getResourceTypeInfo(resource.type)
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() },
        shape = RoundedCornerShape(AppShape.largeCornerRadius),
        shadowElevation = AppSpacing.cardElevation
    ) {
        Column(modifier = Modifier.padding(AppSpacing.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconContainer(
                    icon = typeInfo.icon,
                    backgroundColor = typeInfo.color,
                    contentDescription = "Resource Type: ${resource.type.name}"
                )
                
                Spacer(modifier = Modifier.width(AppSpacing.medium))
                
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
                
                if (resource.isFavorite) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorite Resource",
                        tint = ThemeConfig.AppColors.special
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(AppSpacing.small))
            
            Text(
                text = resource.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = typeInfo.color.copy(alpha = AppAlpha.cardOverlayAlpha),
                    shape = RoundedCornerShape(AppShape.extraLargeCornerRadius)
                ) {
                    Text(
                        text = resource.type.name.replace("_", " ")
                            .lowercase()
                            .replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = typeInfo.color,
                        modifier = Modifier.padding(horizontal = AppSpacing.medium, vertical = AppSpacing.xSmall)
                    )
                }
                
                if (resource.isDownloaded) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Downloaded",
                            modifier = Modifier.size(AppSpacing.medium),
                            tint = ThemeConfig.AppColors.research
                        )
                        
                        Spacer(modifier = Modifier.width(AppSpacing.xSmall))
                        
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

data class ResourceTypeInfo(
    val icon: ImageVector,
    val color: Color
)

// Cache resource type info to avoid recalculations
private val resourceTypeInfoCache = mutableMapOf<ResourceType, ResourceTypeInfo>()

fun getResourceTypeInfo(type: ResourceType): ResourceTypeInfo {
    return resourceTypeInfoCache.getOrPut(type) {
        when (type) {
            ResourceType.BOOK -> ResourceTypeInfo(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                color = BackwardCompatColors.reading
            )
            ResourceType.PDF -> ResourceTypeInfo(
                icon = Icons.Default.PictureAsPdf,
                color = BackwardCompatColors.special
            )
            ResourceType.VIDEO -> ResourceTypeInfo(
                icon = Icons.Default.VideoFile,
                color = BackwardCompatColors.video_learning
            )
            ResourceType.WEBSITE -> ResourceTypeInfo(
                icon = Icons.Default.Language,
                color = BackwardCompatColors.research
            )
            ResourceType.NOTES -> ResourceTypeInfo(
                icon = Icons.AutoMirrored.Filled.Note,
                color = BackwardCompatColors.notes
            )
            ResourceType.PRACTICE_SET -> ResourceTypeInfo(
                icon = Icons.Default.Assignment,
                color = BackwardCompatColors.quiz
            )
            ResourceType.ARTICLE -> ResourceTypeInfo(
                icon = Icons.AutoMirrored.Filled.Article,
                color = BackwardCompatColors.writing
            )
        }
    }
}