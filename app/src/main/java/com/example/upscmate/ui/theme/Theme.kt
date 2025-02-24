package com.example.upscmate.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeType {
    LIGHT, DARK, SYSTEM
}

object ThemeConfig {
    // Modern Color Palette - Light Mode Base Colors
    private val modern_indigo = Color(0xFF3F51B5)
    private val modern_coral = Color(0xFFFF5252)
    private val modern_mint = Color(0xFF4CAF50)
    private val modern_lavender = Color(0xFF7C4DFF)
    private val modern_sky = Color(0xFF03A9F4)
    private val modern_sunshine = Color(0xFFFFB300)
    private val modern_rose = Color(0xFFE91E63)
    private val modern_aqua = Color(0xFF00BCD4)
    private val modern_forest = Color(0xFF388E3C)
    private val modern_berry = Color(0xFF9C27B0)
    
    // Additional Modern Colors
    private val modern_teal = Color(0xFF009688)
    private val modern_amber = Color(0xFFFFA000)
    private val modern_cyan = Color(0xFF00ACC1)
    private val modern_lime = Color(0xFFCDDC39)
    private val modern_orange = Color(0xFFFF9800)
    private val modern_brown = Color(0xFF795548)
    private val modern_blue_grey = Color(0xFF607D8B)
    private val modern_deep_purple = Color(0xFF673AB7)
    private val modern_light_blue = Color(0xFF03A9F4)
    private val modern_light_green = Color(0xFF8BC34A)
    
    // Dark Mode Enhanced Colors - Better Contrast & Visibility
    private val dark_indigo = Color(0xFF7986CB)      // Lighter & more visible
    private val dark_coral = Color(0xFFFF8A80)       // Softer but visible
    private val dark_mint = Color(0xFF81C784)        // Brighter green
    private val dark_lavender = Color(0xFFB39DDB)    // Lighter purple
    private val dark_sky = Color(0xFF4FC3F7)         // Brighter blue
    private val dark_sunshine = Color(0xFFFFD54F)    // Brighter yellow
    private val dark_rose = Color(0xFFF48FB1)        // Lighter pink
    private val dark_aqua = Color(0xFF4DD0E1)        // Brighter cyan
    private val dark_forest = Color(0xFF66BB6A)      // Lighter green
    private val dark_berry = Color(0xFFBA68C8)       // Lighter purple
    
    // Additional Dark Mode Colors
    private val dark_teal = Color(0xFF80CBC4)
    private val dark_amber = Color(0xFFFFD180)
    private val dark_cyan = Color(0xFF84FFFF)
    private val dark_lime = Color(0xFFE6EE9C)
    private val dark_orange = Color(0xFFFFB74D)
    private val dark_brown = Color(0xFFA1887F)
    private val dark_blue_grey = Color(0xFF90A4AE)
    private val dark_deep_purple = Color(0xFF9575CD)
    private val dark_light_blue = Color(0xFF81D4FA)
    private val dark_light_green = Color(0xFFAED581)

    // Deep Colors - For Dark Mode Backgrounds
    private val deep_navy = Color(0xFF1A237E)
    private val deep_plum = Color(0xFF6A1B9A)
    private val deep_forest = Color(0xFF1B5E20)
    private val deep_ocean = Color(0xFF0277BD)
    private val deep_wine = Color(0xFFC62828)
    
    // Neutral Colors with Better Dark Mode Support
    private val neutral_slate = Color(0xFF37474F)
    private val neutral_cloud = Color(0xFFF5F5F5)
    private val neutral_smoke = Color(0xFFECEFF1)
    private val neutral_charcoal = Color(0xFF263238)
    private val neutral_mist = Color(0xFFCFD8DC)
    
    // Dark Mode Surface Colors with Elevation Support
    private val dark_surface_0 = neutral_charcoal
    private val dark_surface_1 = Color(0xFF2F3B42)  // Slightly lighter
    private val dark_surface_2 = Color(0xFF37444B)  // More visible elevation
    private val dark_surface_3 = Color(0xFF3F4D54)  // Highest elevation
    
    object Alpha {
        const val disabled = 0.38f
        const val medium = 0.70f
        const val light = 0.50f
        const val extraLight = 0.20f
        const val hover = 0.10f
    }

    object Dimensions {
        val paddingSmall = 8.dp
        val paddingMedium = 16.dp
        val paddingLarge = 24.dp
        val iconSizeSmall = 18.dp
        val iconSizeMedium = 24.dp
        val iconSizeLarge = 40.dp
        val cornerRadiusSmall = 4.dp
        val cornerRadiusMedium = 8.dp
        val cornerRadiusLarge = 16.dp
    }

    object AppColors {
        // Dynamic colors that adapt to theme
        val focus get() = if (isDarkMode) dark_indigo else modern_indigo
        val success get() = if (isDarkMode) dark_mint else modern_mint
        val energy get() = if (isDarkMode) dark_coral else modern_coral
        val calm get() = if (isDarkMode) dark_sky else modern_sky
        val creativity get() = if (isDarkMode) dark_lavender else modern_lavender
        
        // Section colors with dark mode support
        val study get() = if (isDarkMode) dark_indigo else modern_indigo
        val practice get() = if (isDarkMode) dark_lavender else modern_lavender
        val revision get() = if (isDarkMode) dark_mint else modern_mint
        val planning get() = if (isDarkMode) dark_sky else modern_sky
        val analysis get() = if (isDarkMode) dark_berry else modern_berry
        
        // Status colors adapted for dark mode
        val important get() = if (isDarkMode) dark_coral else modern_coral
        val warning get() = if (isDarkMode) dark_sunshine else modern_sunshine
        val special get() = if (isDarkMode) dark_rose else modern_rose
        val premium get() = if (isDarkMode) dark_berry else modern_berry
        val highlight get() = if (isDarkMode) dark_aqua else modern_aqua
        
        // Task colors with better dark mode visibility
        val reading get() = if (isDarkMode) dark_sky else modern_sky
        val writing get() = if (isDarkMode) dark_lavender else modern_lavender
        val memory get() = if (isDarkMode) dark_mint else modern_mint
        val problemSolving get() = if (isDarkMode) dark_indigo else modern_indigo
        val research get() = if (isDarkMode) dark_berry else modern_berry
        
        // Progress colors adapted for dark mode
        val beginner get() = if (isDarkMode) dark_mint else modern_mint
        val intermediate get() = if (isDarkMode) dark_sky else modern_sky
        val advanced get() = if (isDarkMode) dark_indigo else modern_indigo
        val expert get() = if (isDarkMode) dark_berry else modern_berry
        val master get() = if (isDarkMode) dark_lavender else modern_lavender
        
        // State colors with dark mode consideration
        val active get() = if (isDarkMode) dark_coral else modern_coral
        val inactive get() = if (isDarkMode) Color.White.copy(alpha = 0.4f) else neutral_slate.copy(alpha = 0.6f)
        val disabled get() = if (isDarkMode) Color.White.copy(alpha = 0.2f) else neutral_slate.copy(alpha = 0.4f)
        val border get() = if (isDarkMode) Color.White.copy(alpha = 0.12f) else neutral_mist
        val overlay get() = if (isDarkMode) Color.Black.copy(alpha = 0.5f) else neutral_slate.copy(alpha = 0.4f)
        
        // Surface colors with proper elevation in dark mode
        fun getSurfaceColor(elevation: Int): Color {
            return if (isDarkMode) {
                when (elevation) {
                    0 -> dark_surface_0
                    1 -> dark_surface_1
                    2 -> dark_surface_2
                    else -> dark_surface_3
                }
            } else {
                when (elevation) {
                    0 -> neutral_cloud
                    1 -> neutral_smoke
                    2 -> Color.White
                    else -> neutral_mist
                }
            }
        }

        // Helper function for text contrast
        fun getTextColor(isHighEmphasis: Boolean = true): Color {
            return if (isDarkMode) {
                Color.White.copy(alpha = if (isHighEmphasis) 1f else 0.7f)
            } else {
                neutral_charcoal.copy(alpha = if (isHighEmphasis) 1f else 0.7f)
            }
        }
        
        // Subject Matter Colors
        val history get() = if (isDarkMode) dark_amber else modern_amber
        val geography get() = if (isDarkMode) dark_teal else modern_teal
        val polity get() = if (isDarkMode) dark_deep_purple else modern_deep_purple
        val economy get() = if (isDarkMode) dark_lime else modern_lime
        val science get() = if (isDarkMode) dark_cyan else modern_cyan
        val environment get() = if (isDarkMode) dark_light_green else modern_light_green
        val culture get() = if (isDarkMode) dark_orange else modern_orange
        val current_affairs get() = if (isDarkMode) dark_blue_grey else modern_blue_grey
        
        // Learning Activity Colors
        val flashcards get() = if (isDarkMode) dark_light_blue else modern_light_blue
        val quiz get() = if (isDarkMode) dark_rose else modern_rose
        val notes get() = if (isDarkMode) dark_mint else modern_mint
        val discussion get() = if (isDarkMode) dark_brown else modern_brown
        val video_learning get() = if (isDarkMode) dark_deep_purple else modern_deep_purple
        val mock_test get() = if (isDarkMode) dark_indigo else modern_indigo
        
        // Performance Indicator Colors
        val excellent get() = if (isDarkMode) dark_mint else modern_mint
        val good get() = if (isDarkMode) dark_light_blue else modern_light_blue
        val average get() = if (isDarkMode) dark_amber else modern_amber
        val needs_improvement get() = if (isDarkMode) dark_coral else modern_coral
        val not_started get() = if (isDarkMode) dark_blue_grey else modern_blue_grey

        // New Topic Difficulty Colors
        val easy get() = if (isDarkMode) dark_mint else modern_mint
        val medium get() = if (isDarkMode) dark_amber else modern_amber
        val hard get() = if (isDarkMode) dark_coral else modern_coral
        val expert_level get() = if (isDarkMode) dark_deep_purple else modern_deep_purple

        // Study Session Status Colors
        val completed get() = if (isDarkMode) dark_mint else modern_mint
        val in_progress get() = if (isDarkMode) dark_amber else modern_amber
        val scheduled get() = if (isDarkMode) dark_blue_grey else modern_blue_grey
        val overdue get() = if (isDarkMode) dark_coral else modern_coral
        val cancelled get() = if (isDarkMode) dark_brown else modern_brown

        // Achievement Colors
        val bronze get() = if (isDarkMode) Color(0xFFCD7F32).copy(alpha = 0.9f) else Color(0xFFCD7F32)
        val silver get() = if (isDarkMode) Color(0xFFC0C0C0).copy(alpha = 0.9f) else Color(0xFFC0C0C0)
        val gold get() = if (isDarkMode) Color(0xFFFFD700).copy(alpha = 0.9f) else Color(0xFFFFD700)
        val platinum get() = if (isDarkMode) Color(0xFFE5E4E2).copy(alpha = 0.9f) else Color(0xFFE5E4E2)

        // Enhanced Accessibility Colors
        val textPrimary get() = getTextColor(isHighEmphasis = true)
        val textSecondary get() = getTextColor(isHighEmphasis = false)
        val contentBackground get() = getSurfaceColor(0)
        val cardBackground get() = getSurfaceColor(1)
        val modalBackground get() = getSurfaceColor(2)

        // Eye Comfort Mode Enhancement
        val warmFilter get() = if (isEyeComfortMode) {
            Color(0xFFF7E9D9).copy(alpha = 0.15f)
        } else {
            Color.Transparent
        }

        // Loading State Colors
        val shimmerBase get() = if (isDarkMode) {
            Color.White.copy(alpha = 0.08f)
        } else {
            Color.Black.copy(alpha = 0.05f)
        }
        val shimmerHighlight get() = if (isDarkMode) {
            Color.White.copy(alpha = 0.12f)
        } else {
            Color.Black.copy(alpha = 0.08f)
        }

        // Interactive State Colors
        val ripple get() = if (isDarkMode) {
            Color.White.copy(alpha = 0.10f)
        } else {
            Color.Black.copy(alpha = 0.08f)
        }
    }

    private val LightColors = lightColorScheme(
        primary = modern_indigo,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE8EAF6),
        onPrimaryContainer = deep_navy,
        secondary = modern_lavender,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDE7F6),
        onSecondaryContainer = deep_plum,
        tertiary = modern_coral,
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFEBEE),
        onTertiaryContainer = deep_wine,
        error = modern_coral,
        onError = Color.White,
        errorContainer = Color(0xFFFFEBEE),
        onErrorContainer = deep_wine,
        background = neutral_cloud,
        onBackground = neutral_charcoal,
        surface = Color.White,
        onSurface = neutral_charcoal,
        surfaceVariant = neutral_smoke,
        onSurfaceVariant = neutral_slate,
        outline = neutral_mist
    )

    private val DarkColors = darkColorScheme(
        primary = dark_indigo,
        onPrimary = Color.Black,
        primaryContainer = deep_navy,
        onPrimaryContainer = dark_indigo,
        secondary = dark_lavender,
        onSecondary = Color.Black,
        secondaryContainer = deep_plum,
        onSecondaryContainer = dark_lavender,
        tertiary = dark_coral,
        onTertiary = Color.Black,
        tertiaryContainer = deep_wine,
        onTertiaryContainer = dark_coral,
        error = dark_coral,
        onError = Color.Black,
        errorContainer = deep_wine,
        onErrorContainer = dark_coral,
        background = dark_surface_0,
        onBackground = Color.White,
        surface = dark_surface_1.copy(alpha = 0.95f),  // Slightly more transparent
        onSurface = Color.White,
        surfaceVariant = dark_surface_2.copy(alpha = 0.92f),  // More distinct elevation
        onSurfaceVariant = Color.White.copy(alpha = 0.7f),
        outline = Color.White.copy(alpha = 0.12f)
    )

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
    fun getColorScheme(): ColorScheme {
        val darkTheme = when (currentTheme) {
            ThemeType.DARK -> true
            ThemeType.LIGHT -> false
            ThemeType.SYSTEM -> isSystemInDarkTheme()
        }
        isDarkMode = darkTheme

        // Apply warm filter if eye comfort mode is enabled
        val baseColorScheme = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context)
                else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColors
            else -> LightColors
        }

        return if (isEyeComfortMode) {
            baseColorScheme.copy(
                surface = baseColorScheme.surface.adjustForEyeComfort(),
                background = baseColorScheme.background.adjustForEyeComfort(),
                surfaceVariant = baseColorScheme.surfaceVariant.adjustForEyeComfort()
            )
        } else {
            baseColorScheme
        }
    }

    // Helper function for eye comfort mode color adjustment
    private fun Color.adjustForEyeComfort(): Color {
        val warmFilter = Color(0xFFF7E9D9)
        return compositeOver(warmFilter.copy(alpha = 0.15f))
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
            val insets = WindowCompat.getInsetsController(window, view)
            
            // Set system bars color
            window.statusBarColor = colorScheme.surface.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            
            // Set system bar appearance based on theme
            insets.isAppearanceLightStatusBars = !ThemeConfig.isDarkMode
            insets.isAppearanceLightNavigationBars = !ThemeConfig.isDarkMode
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ThemeConfig.AppTypography,
        content = content
    )
}
