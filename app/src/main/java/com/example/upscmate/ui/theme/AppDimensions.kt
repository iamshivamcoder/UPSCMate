package com.example.upscmate.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Standardized spacing values to be used throughout the app
 * for consistent padding, margins, and spacing.
 */
object AppSpacing {
    val xxSmall = 2.dp
    val xSmall = 4.dp
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
    val xLarge = 32.dp
    val xxLarge = 48.dp
    
    // Screen-specific margins
    val screenHorizontalPadding = medium
    val screenVerticalPadding = medium
    val contentPadding = medium
    val itemSpacing = small
    val sectionSpacing = large
    
    // List/Grid spacing
    val listItemSpacing = small
    val gridItemSpacing = medium
    
    // Component-specific spacing
    val cardPadding = medium
    val cardElevation = 2.dp
    val iconPadding = small
    val buttonSpacing = small
}

/**
 * Standardized radius values for rounded corners
 */
object AppShape {
    val smallCornerRadius = 4.dp
    val mediumCornerRadius = 8.dp
    val largeCornerRadius = 12.dp
    val extraLargeCornerRadius = 16.dp
    val circularRadius = 50.dp
}

/**
 * Standardized alpha values for overlays, backgrounds, etc.
 */
object AppAlpha {
    const val disabled = 0.38f
    const val medium = 0.6f
    const val high = 0.87f
    const val full = 1.0f
    
    // Specific use cases
    const val cardOverlayAlpha = 0.05f
    const val iconAlpha = 0.85f
}