package com.example.upscmate.ui.screens.study.resources

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.base.ScreenTopBar
import com.example.upscmate.ui.components.AppChip
import com.example.upscmate.ui.components.common.errors.ErrorMessage
import com.example.upscmate.ui.components.common.layout.FlowRow
import com.example.upscmate.ui.components.common.progress.LoadingSpinner
import com.example.upscmate.ui.model.UiResourceDetail
import com.example.upscmate.ui.theme.AppShape
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.util.core.TimeUtils
import com.example.upscmate.util.io.FileUtils

@Composable
fun ResourceDetailScreen(
    navController: NavController,
    viewModel: ResourceDetailViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    
    Column(modifier = modifier.fillMaxSize()) {
        ScreenTopBar(
            title = state.resource?.title ?: "Resource Details",
            navController = navController,
            actions = {
                if (state.resource != null) {
                    // Favorite action
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            imageVector = if (state.resource?.isFavorite == true) {
                            imageVector = if (requireNotNull(state.resource).isFavorite) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = if (state.resource?.isFavorite == true) {
                            contentDescription = if (requireNotNull(state.resource).isFavorite) {
                                "Remove from Favorites"
                            } else {
                                "Add to Favorites"
                            },
                            tint = if (state.resource?.isFavorite == true) {
                            tint = if (requireNotNull(state.resource).isFavorite) {
                                ThemeConfig.AppColors.special
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    
                    // Share action
                    IconButton(onClick = { /* TODO: Implement sharing */ }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Resource"
                        )
                    }
                }
            }
        )
        
        when {
            state.isLoading -> {
                LoadingSpinner(message = "Loading resource details...")
            }
            state.error != null -> {
                ErrorMessage(
                    message = state.error ?: "Failed to load resource",
                    onRetry = { viewModel.loadResourceDetail() }
                )
            }
            state.resource != null -> {
                ResourceDetailContent(
                    resource = state.resource ?: return,
                    resource = requireNotNull(state.resource),
                    onDownloadClick = { viewModel.toggleDownload() }
                )
            }
        }
    }
}

@Composable
private fun ResourceDetailContent(
    resource: UiResourceDetail,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(AppSpacing.medium)
    ) {
        item {
            ResourceHeaderSection(resource)
            Spacer(modifier = Modifier.height(AppSpacing.medium))
        }
        
        item {
            ResourceMetaSection(resource)
            Spacer(modifier = Modifier.height(AppSpacing.large))
        }
        
        item {
            Text(
                text = "Description",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(AppSpacing.small))
            Text(
                text = resource.description,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(AppSpacing.large))
        }
        
        item {
            if (resource.content.isNotBlank()) {
                Text(
                    text = "Content",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(AppSpacing.small))
                Text(
                    text = resource.content,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(AppSpacing.large))
            }
        }
        
        item {
            DownloadSection(
                resource = resource,
                onDownloadClick = onDownloadClick
            )
        }
        
        if (resource.tags.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(AppSpacing.medium))
                TagsSection(tags = resource.tags)
            }
        }
    }
}

@Composable
private fun ResourceHeaderSection(resource: UiResourceDetail) {
    val typeInfo = getResourceTypeInfo(resource.type)
    
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            com.example.upscmate.ui.components.common.icon.IconContainer(
                icon = typeInfo.icon,
                backgroundColor = typeInfo.color,
                contentDescription = "Resource Type: ${resource.type.name}"
            )
            
            Spacer(modifier = Modifier.width(AppSpacing.medium))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = resource.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = resource.subject,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ResourceMetaSection(resource: UiResourceDetail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppShape.mediumCornerRadius)
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.medium)
        ) {
            MetaRow(
                icon = Icons.Default.CalendarToday,
                label = "Added",
                value = TimeUtils.formatDate(resource.dateAdded)
            )
            
            if (resource.author != null) {
                Spacer(modifier = Modifier.height(AppSpacing.small))
                MetaRow(
                    icon = Icons.Default.Person,
                    label = "Author",
                    value = resource.author
                )
            }
            
            Spacer(modifier = Modifier.height(AppSpacing.small))
            MetaRow(
                icon = Icons.Default.Visibility,
                label = "Views",
                value = "${resource.views}"
            )
            
            if (resource.readTimeMinutes != null) {
                Spacer(modifier = Modifier.height(AppSpacing.small))
                MetaRow(
                    icon = Icons.Default.Timer,
                    label = "Read Time",
                    value = "${resource.readTimeMinutes} min"
                )
            }
            
            Spacer(modifier = Modifier.height(AppSpacing.small))
            MetaRow(
                icon = Icons.Default.StarRate,
                label = "Rating",
                value = buildAnnotatedString {
                    append("${resource.rating}")
                    append(" (${resource.downloads} downloads)")
                }
            )
        }
    }
}

@Composable
private fun MetaRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        
        Spacer(modifier = Modifier.width(AppSpacing.small))
        
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun MetaRow(
    icon: ImageVector,
    label: String,
    value: AnnotatedString
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        
        Spacer(modifier = Modifier.width(AppSpacing.small))
        
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun DownloadSection(
    resource: UiResourceDetail,
    onDownloadClick: () -> Unit
) {
    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = if (resource.isDownloaded) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.primary
        }
    )
    
    Button(
        onClick = onDownloadClick,
        colors = buttonColors,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = if (resource.isDownloaded) {
                Icons.Default.Delete
            } else {
                Icons.Default.Download
            },
            contentDescription = null
        )
        
        Spacer(modifier = Modifier.width(AppSpacing.small))
        
        Text(
            text = if (resource.isDownloaded) {
                "Remove Download"
            } else {
                "Download (${FileUtils.formatFileSize(resource.fileSize)})"
            }
        )
    }
}

@Composable
private fun TagsSection(tags: List<String>) {
    Column {
        Text(
            text = "Tags",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        
        Spacer(modifier = Modifier.height(AppSpacing.small))
        
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalSpacing = AppSpacing.small,
            verticalSpacing = AppSpacing.small
        ) {
            tags.forEach { tag ->
                AppChip(
                    onClick = { /* TODO: Handle tag click */ },
                    label = { Text(tag) }
                )
            }
        }
    }
}

// Removed the formatFileSize method as it is now part of FileUtils