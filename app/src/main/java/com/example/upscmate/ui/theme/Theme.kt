package com.example.upscmate.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

enum class ThemeType {
    LIGHT, DARK, SYSTEM
}

object ThemeConfig {
    // Modern Color Palette - Light & Vibrant
    private val modern_indigo = Color(0xFF3F51B5)      // More vivid primary
    private val modern_coral = Color(0xFFFF5252)       // Brighter energy/alerts
    private val modern_mint = Color(0xFF4CAF50)        // Clearer success color
    private val modern_lavender = Color(0xFF7C4DFF)    // More visible purple
    private val modern_sky = Color(0xFF03A9F4)         // Brighter blue
    private val modern_sunshine = Color(0xFFFFB300)    // More visible warning
    private val modern_rose = Color(0xFFE91E63)        // Clearer accent
    private val modern_aqua = Color(0xFF00BCD4)        // Brighter cyan
    private val modern_forest = Color(0xFF388E3C)      // More visible green
    private val modern_berry = Color(0xFF9C27B0)       // Brighter purple
    
    // Deep & Muted Palette - For Contrast
    private val deep_navy = Color(0xFF1A237E)         // Darker focus
    private val deep_plum = Color(0xFF6A1B9A)         // Darker purple
    private val deep_forest = Color(0xFF1B5E20)       // Darker green
    private val deep_ocean = Color(0xFF0277BD)        // Darker blue
    private val deep_wine = Color(0xFFC62828)         // Darker red
    
    // Neutral & Accent Colors - Better Contrast
    private val neutral_slate = Color(0xFF37474F)      // Text & icons
    private val neutral_cloud = Color(0xFFF5F5F5)      // Light background
    private val neutral_smoke = Color(0xFFECEFF1)      // Light elements
    private val neutral_charcoal = Color(0xFF263238)   // Dark elements
    private val neutral_mist = Color(0xFFCFD8DC)       // Borders

    // Light Theme Colors - Better Contrast
    private val md_theme_light_primary = modern_indigo
    private val md_theme_light_onPrimary = Color.White
    private val md_theme_light_primaryContainer = Color(0xFFE8EAF6)
    private val md_theme_light_onPrimaryContainer = deep_navy
    private val md_theme_light_secondary = modern_lavender
    private val md_theme_light_onSecondary = Color.White
    private val md_theme_light_secondaryContainer = Color(0xFFEDE7F6)
    private val md_theme_light_onSecondaryContainer = deep_plum
    private val md_theme_light_tertiary = modern_coral
    private val md_theme_light_onTertiary = Color.White
    private val md_theme_light_tertiaryContainer = Color(0xFFFFEBEE)
    private val md_theme_light_onTertiaryContainer = deep_wine
    private val md_theme_light_error = modern_coral
    private val md_theme_light_onError = Color.White
    private val md_theme_light_errorContainer = Color(0xFFFFEBEE)
    private val md_theme_light_onErrorContainer = deep_wine
    private val md_theme_light_background = neutral_cloud
    private val md_theme_light_onBackground = neutral_charcoal
    private val md_theme_light_surface = Color.White
    private val md_theme_light_onSurface = neutral_charcoal

    // Dark Theme Colors - Better Contrast
    private val md_theme_dark_primary = modern_indigo.copy(alpha = 0.9f)
    private val md_theme_dark_onPrimary = Color.White
    private val md_theme_dark_primaryContainer = deep_navy
    private val md_theme_dark_onPrimaryContainer = Color(0xFFE8EAF6)
    private val md_theme_dark_secondary = modern_lavender.copy(alpha = 0.9f)
    private val md_theme_dark_onSecondary = Color.White
    private val md_theme_dark_secondaryContainer = deep_plum
    private val md_theme_dark_onSecondaryContainer = Color(0xFFEDE7F6)
    private val md_theme_dark_tertiary = modern_coral.copy(alpha = 0.9f)
    private val md_theme_dark_onTertiary = Color.White
    private val md_theme_dark_tertiaryContainer = deep_wine
    private val md_theme_dark_onTertiaryContainer = Color(0xFFFFEBEE)
    private val md_theme_dark_error = modern_coral.copy(alpha = 0.9f)
    private val md_theme_dark_onError = Color.White
    private val md_theme_dark_errorContainer = deep_wine
    private val md_theme_dark_onErrorContainer = Color(0xFFFFEBEE)
    private val md_theme_dark_background = neutral_charcoal
    private val md_theme_dark_onBackground = neutral_cloud
    private val md_theme_dark_surface = neutral_slate
    private val md_theme_dark_onSurface = neutral_cloud

    // App Colors for different sections and states
    object AppColors {
        // Main psychological colors - More Visible
        val focus = modern_indigo      // Deep focus states
        val success = modern_mint      // Clear completion/achievement
        val energy = modern_coral      // Bright active states
        val calm = modern_sky          // Clear relaxed states
        val creativity = modern_lavender // Bright creative tasks
        
        // Section-specific colors - Better Contrast
        val study = modern_indigo      // Primary study color
        val practice = modern_lavender  // Clear practice color
        val revision = modern_mint      // Visible revision color
        val planning = modern_sky       // Clear planning color
        val analysis = modern_berry     // Bright analytics
        
        // Emotional & State colors - Enhanced Visibility
        val important = modern_coral    // Clear critical items
        val warning = modern_sunshine   // Bright warnings
        val special = modern_rose       // Clear special features
        val premium = modern_berry      // Bright premium
        val highlight = modern_aqua     // Clear highlights
        
        // Task Type colors - Better Distinction
        val reading = modern_sky       // Clear reading
        val writing = modern_lavender  // Distinct writing
        val memory = modern_mint       // Clear memory
        val problemSolving = modern_indigo // Clear problem-solving
        val research = modern_berry    // Distinct research
        
        // Progress & Achievement colors - Clear Hierarchy
        val beginner = modern_mint     // Clear beginner
        val intermediate = modern_sky   // Distinct intermediate
        val advanced = modern_indigo    // Clear advanced
        val expert = modern_berry      // Distinct expert
        val master = modern_lavender   // Clear master
        
        // Functional colors - Better Visibility
        val active = modern_coral      // Clear active state
        val inactive = neutral_slate.copy(alpha = 0.6f) // More visible inactive
        val disabled = neutral_slate.copy(alpha = 0.4f) // More visible disabled
        val border = neutral_mist      // Clear borders
        val overlay = neutral_slate.copy(alpha = 0.6f) // More visible overlay
        
        // Surface colors based on elevation - Better Depth
        fun getSurfaceColor(elevation: Int): Color {
            return when (elevation) {
                0 -> if (isDarkMode) md_theme_dark_surface else md_theme_light_surface
                1 -> if (isDarkMode) neutral_slate.copy(alpha = 0.9f) else neutral_cloud 
                2 -> if (isDarkMode) neutral_charcoal else neutral_smoke 
                else -> if (isDarkMode) neutral_charcoal.copy(alpha = 0.9f) else neutral_mist
            }
        }
    }

    var currentTheme by mutableStateOf(ThemeType.SYSTEM)
    var isEyeComfortMode by mutableStateOf(false)
    var isDarkMode by mutableStateOf(false)
        internal set

    fun toggleTheme() {
        currentTheme = when (currentTheme) {
            ThemeType.LIGHT -> ThemeType.DARK
            ThemeType.DARK -> ThemeType.SYSTEM
            ThemeType.SYSTEM -> ThemeType.LIGHT
        }
    }
    
    private val LightColorScheme = lightColorScheme(
        primary = md_theme_light_primary,
        onPrimary = md_theme_light_onPrimary,
        primaryContainer = md_theme_light_primaryContainer,
        onPrimaryContainer = md_theme_light_onPrimaryContainer,
        secondary = md_theme_light_secondary,
        onSecondary = md_theme_light_onSecondary,
        secondaryContainer = md_theme_light_secondaryContainer,
        onSecondaryContainer = md_theme_light_onSecondaryContainer,
        tertiary = md_theme_light_tertiary,
        onTertiary = md_theme_light_onTertiary,
        tertiaryContainer = md_theme_light_tertiaryContainer,
        onTertiaryContainer = md_theme_light_onTertiaryContainer,
        error = md_theme_light_error,
        onError = md_theme_light_onError,
        errorContainer = md_theme_light_errorContainer,
        onErrorContainer = md_theme_light_onErrorContainer,
        background = md_theme_light_background,
        onBackground = md_theme_light_onBackground,
        surface = md_theme_light_surface,
        onSurface = md_theme_light_onSurface
    )

    private val DarkColorScheme = darkColorScheme(
        primary = md_theme_dark_primary,
        onPrimary = md_theme_dark_onPrimary,
        primaryContainer = md_theme_dark_primaryContainer,
        onPrimaryContainer = md_theme_dark_onPrimaryContainer,
        secondary = md_theme_dark_secondary,
        onSecondary = md_theme_dark_onSecondary,
        secondaryContainer = md_theme_dark_secondaryContainer,
        onSecondaryContainer = md_theme_dark_onSecondaryContainer,
        tertiary = md_theme_dark_tertiary,
        onTertiary = md_theme_dark_onTertiary,
        tertiaryContainer = md_theme_dark_tertiaryContainer,
        onTertiaryContainer = md_theme_dark_onTertiaryContainer,
        error = md_theme_dark_error,
        onError = md_theme_dark_onError,
        errorContainer = md_theme_dark_errorContainer,
        onErrorContainer = md_theme_dark_onErrorContainer,
        background = md_theme_dark_background,
        onBackground = md_theme_dark_onBackground,
        surface = md_theme_dark_surface,
        onSurface = md_theme_dark_onSurface
    )

    val AppTypography = Typography(
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp
        )
    )

    @Composable
    fun getColorScheme(): androidx.compose.material3.ColorScheme {
        val darkTheme = when (currentTheme) {
            ThemeType.DARK -> true
            ThemeType.LIGHT -> false
            ThemeType.SYSTEM -> isSystemInDarkTheme()
        }
        isDarkMode = darkTheme

        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context)
                else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }
    }
}

@Composable
fun UPSCMateTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = ThemeConfig.getColorScheme()
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !ThemeConfig.isDarkMode
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ThemeConfig.AppTypography,
        content = content
    )
}
