package com.example.upscmate.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemedTopBar(
    title: String,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
    ),
    themeColor: Color = ThemeConfig.AppColors.study
) {
    TopAppBar(
        title = { 
            Text(
                text = title,
                color = themeColor,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        },
        navigationIcon = navigationIcon ?: {},
        actions = actions ?: {},
        colors = colors
    )
}

@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.getSurfaceColor(1),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.let { 
            if (onClick != null) it.clickable(onClick = onClick) else it 
        },
        shape = RoundedCornerShape(ThemeConfig.Dimensions.cornerRadiusLarge),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        content()
    }
}

@Composable
fun ActionItem(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier
) {
    ThemedCard(
        modifier = modifier.fillMaxWidth(),
        color = color.copy(alpha = ThemeConfig.Alpha.hover),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(ThemeConfig.Dimensions.paddingMedium)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .size(ThemeConfig.Dimensions.iconSizeLarge)
                    .background(color.copy(alpha = ThemeConfig.Alpha.hover), CircleShape)
                    .padding(ThemeConfig.Dimensions.paddingSmall)
            )
            Spacer(modifier = Modifier.width(ThemeConfig.Dimensions.paddingMedium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = color.copy(alpha = ThemeConfig.Alpha.medium)
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = color.copy(alpha = ThemeConfig.Alpha.medium)
            )
        }
    }
}

@Composable
fun ProgressCard(
    title: String,
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.success,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null
) {
    ThemedCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(ThemeConfig.Dimensions.paddingMedium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = ThemeConfig.Alpha.medium)
                )
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = color.copy(alpha = ThemeConfig.Alpha.light),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(ThemeConfig.Dimensions.paddingSmall))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(ThemeConfig.Dimensions.cornerRadiusSmall)),
                color = color,
                trackColor = color.copy(alpha = ThemeConfig.Alpha.hover)
            )
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold
        ),
        color = color,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun ThemedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation()
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        elevation = elevation
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = text)
        }
    }
}

@Composable
fun ThemedOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    border: BorderStroke = ButtonDefaults.outlinedButtonBorder
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        border = border
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = text)
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    content: String,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.study,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    ThemedCard(
        modifier = modifier.fillMaxWidth(),
        color = color.copy(alpha = ThemeConfig.Alpha.hover),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(ThemeConfig.Dimensions.paddingMedium)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier
                        .size(ThemeConfig.Dimensions.iconSizeLarge)
                        .padding(ThemeConfig.Dimensions.paddingSmall)
                )
                Spacer(modifier = Modifier.width(ThemeConfig.Dimensions.paddingMedium))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = ThemeConfig.Alpha.medium)
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.study
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = color,
        modifier = modifier.padding(16.dp)
    )
}

@Composable
fun ActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    color: Color = ThemeConfig.AppColors.focus
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = text)
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    color: Color = ThemeConfig.AppColors.analysis,
    modifier: Modifier = Modifier
) {
    ThemedCard(
        modifier = modifier,
        color = color.copy(alpha = ThemeConfig.Alpha.hover)
    ) {
        Column(
            modifier = Modifier.padding(ThemeConfig.Dimensions.paddingMedium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = color.copy(alpha = ThemeConfig.Alpha.medium),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.success
) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = modifier
            .height(8.dp)
            .clip(RoundedCornerShape(ThemeConfig.Dimensions.cornerRadiusSmall)),
        color = color,
        trackColor = color.copy(alpha = ThemeConfig.Alpha.hover)
    )
}

@Composable
fun SectionCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier
) {
    ThemedCard(
        modifier = modifier.clickable { onClick() },
        color = color.copy(alpha = ThemeConfig.Alpha.hover)
    ) {
        Row(
            modifier = Modifier
                .padding(ThemeConfig.Dimensions.paddingMedium)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(ThemeConfig.Dimensions.paddingMedium))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = ThemeConfig.Alpha.medium)
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color = ThemeConfig.AppColors.success,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(ThemeConfig.Dimensions.cornerRadiusSmall),
        color = color.copy(alpha = ThemeConfig.Alpha.hover)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.focus
) {
    CircularProgressIndicator(
        modifier = modifier,
        color = color
    )
}

@Composable
fun ErrorMessage(
    message: String,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.important,
    onRetry: () -> Unit
) {
    Row(
        modifier = modifier
            .background(
                color = color.copy(alpha = ThemeConfig.Alpha.hover),
                shape = RoundedCornerShape(ThemeConfig.Dimensions.cornerRadiusSmall)
            )
            .padding(ThemeConfig.Dimensions.paddingMedium),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Error,
            contentDescription = null,
            tint = color
        )
        Spacer(modifier = Modifier.width(ThemeConfig.Dimensions.paddingSmall))
        Text(
            text = message,
            color = color,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}