package com.example.upscmate.ui.components.common.icon

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.AppAlpha
import com.example.upscmate.ui.theme.AppShape
import com.example.upscmate.ui.theme.AppSpacing

@Composable
fun SmallIcon(
   icon: ImageVector,
   contentDescription: String?,
   modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
   Icon(
       imageVector = icon,
       contentDescription = contentDescription,
       tint = tint,
        modifier = modifier.size(18.dp)
   )
}

@Composable
fun MediumIcon(
   icon: ImageVector,
   contentDescription: String?,
   modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
   Icon(
       imageVector = icon,
       contentDescription = contentDescription,
       tint = tint,
       modifier = modifier
           .size(24.dp)
           .graphicsLayer {
               alpha = 0.99f // Helps with rendering quality on some devices
           }
   )
}

@Composable
fun LargeIcon(
   icon: ImageVector,
   contentDescription: String?,
   modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
   Icon(
       imageVector = icon,
       contentDescription = contentDescription,
       tint = tint,
        modifier = modifier.size(36.dp).graphicsLayer {
            alpha = 0.99f // Helps with rendering quality on some devices
        }
   )
}

@Composable
fun ExtraLargeIcon(
   icon: ImageVector,
   contentDescription: String?,
   modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
   Icon(
       imageVector = icon,
       contentDescription = contentDescription,
       tint = tint,
        modifier = modifier.size(54.dp).graphicsLayer {
            alpha = 0.99f // Helps with rendering quality on some devices
        }
   )
}

@Composable
fun IconContainer(
   icon: ImageVector,
   backgroundColor: Color,
   contentDescription: String?,
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    iconSize: Dp = AppSpacing.large
) {
    Surface(
       modifier = modifier
           .size(AppSpacing.xLarge + 4.dp)
           .shadow(
               elevation = elevation,
               shape = CircleShape,
               spotColor = backgroundColor
           ),
       shape = CircleShape,
        color = backgroundColor.copy(alpha = AppAlpha.cardOverlayAlpha)
   ) {
       Icon(
           imageVector = icon,
           contentDescription = contentDescription,
           tint = backgroundColor,
           modifier = Modifier
               .padding(AppSpacing.iconPadding)
                .size(iconSize)
       )
   }
}

/**
 * A premium styled icon button with gradient effect and elevation
 */
@Composable
fun PremiumIconButton(
   icon: ImageVector,
   onClick: () -> Unit,
   modifier: Modifier = Modifier,
   contentDescription: String? = null,
   color: Color = MaterialTheme.colorScheme.primary,
   enabled: Boolean = true
) {
   val iconTint = if (enabled) Color.White else Color.White.copy(alpha = 0.6f)
   
   FilledIconButton(
       onClick = onClick,
       modifier = modifier.shadow(4.dp, RoundedCornerShape(percent = 50)),
       enabled = enabled,
       colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = color,
           contentColor = Color.White
       )
   ) {
       Icon(
           imageVector = icon,
           contentDescription = contentDescription,
           tint = iconTint,
           modifier = Modifier
               .padding(AppSpacing.iconPadding)
               .size(AppSpacing.large)
       )
   }
}

/**
 * A subtle icon button with a softer style for secondary actions
 */
@Composable
fun SubtleIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    color: Color = MaterialTheme.colorScheme.secondary,
    enabled: Boolean = true
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier
            .clip(RoundedCornerShape(AppShape.largeCornerRadius)),
        enabled = enabled,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = color.copy(alpha = 0.15f),
            contentColor = color
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription
        )
    }
}