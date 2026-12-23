package com.example.upscmate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.color.ColorPalette
import com.example.upscmate.ui.theme.config.ThemeType

data class ThemeState(
    val isDark: Boolean = false,
    val isEyeComfortMode: Boolean = false,
    val themeType: ThemeType = ThemeType.SYSTEM
)

private val LocalThemeState = staticCompositionLocalOf { ThemeState() }

@Composable
fun UPSCMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeType: ThemeType = ThemeType.SYSTEM,
    eyeComfortEnabled: Boolean = false,
    dynamicColorEnabled: Boolean = false,
    amoledOptimized: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val resolvedDark = when (themeType) {
        ThemeType.LIGHT -> false
        ThemeType.DARK -> true
        ThemeType.SYSTEM -> darkTheme
    }

    val themeState = remember(resolvedDark, themeType, eyeComfortEnabled) {
        ThemeState(
            isDark = resolvedDark,
            isEyeComfortMode = eyeComfortEnabled,
            themeType = themeType
        )
    }

    val baseScheme = when {
        dynamicColorEnabled && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S -> {
            if (resolvedDark) androidx.compose.material3.dynamicDarkColorScheme(context)
            else androidx.compose.material3.dynamicLightColorScheme(context)
        }
        resolvedDark -> DarkColors
        else -> LightColors
    }

    val colorScheme = when {
        resolvedDark && amoledOptimized -> baseScheme.copy(
            background = Color.Black,
            surface = Color(0xFF0A0A0A)
        )
        eyeComfortEnabled && !resolvedDark -> baseScheme.copy(
            background = Color(0xFFFCF7EC),
            surface = Color(0xFFFFFBF2)
        )
        else -> baseScheme
    }

    // Update the ThemeConfig static properties outside composition for backward compatibility
    SideEffect {
        if (ThemeConfig.isDarkMode != resolvedDark) {
            ThemeConfig.isDarkMode = resolvedDark
        }
        if (ThemeConfig.currentTheme != themeType) {
            ThemeConfig.currentTheme = themeType
        }
        if (ThemeConfig.isEyeComfortMode != eyeComfortEnabled) {
            ThemeConfig.isEyeComfortMode = eyeComfortEnabled
        }
    }

    CompositionLocalProvider(
        LocalThemeState provides themeState
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UPSCMateTypography,
            content = content
        )
    }
}

private val LightColors = lightColorScheme(
   primary = ColorPalette.Primary,
   onPrimary = ColorPalette.White,
   primaryContainer = ColorPalette.PrimaryLight,
   onPrimaryContainer = ColorPalette.PrimaryDark,
   secondary = ColorPalette.Secondary,
   onSecondary = ColorPalette.White,
   secondaryContainer = ColorPalette.SecondaryLight,
   onSecondaryContainer = ColorPalette.SecondaryDark,
   error = ColorPalette.Error,
   onError = ColorPalette.White,
   errorContainer = ColorPalette.ErrorLight,
   onErrorContainer = ColorPalette.ErrorDark,
   background = ColorPalette.Gray100,
   onBackground = ColorPalette.Gray900,
   surface = ColorPalette.White,
   onSurface = ColorPalette.Gray900,
   surfaceVariant = ColorPalette.Gray300,
   onSurfaceVariant = ColorPalette.Gray700,
   outline = ColorPalette.Gray500
)

private val DarkColors = darkColorScheme(
   primary = ColorPalette.PrimaryLight,
   onPrimary = ColorPalette.Black,
   primaryContainer = ColorPalette.PrimaryDark,
   onPrimaryContainer = ColorPalette.PrimaryLight,
   secondary = ColorPalette.SecondaryLight,
   onSecondary = ColorPalette.Black,
   secondaryContainer = ColorPalette.SecondaryDark,
   onSecondaryContainer = ColorPalette.SecondaryLight,
   error = ColorPalette.ErrorLight,
   onError = ColorPalette.Black,
   errorContainer = ColorPalette.ErrorDark,
   onErrorContainer = ColorPalette.ErrorLight,
   background = ColorPalette.Gray900,
   onBackground = ColorPalette.White,
   surface = ColorPalette.DarkSurface1,
   onSurface = ColorPalette.White,
   surfaceVariant = ColorPalette.DarkSurface2,
   onSurfaceVariant = ColorPalette.Gray300,
   outline = ColorPalette.Gray700
)

// Other classes and functions...

object ThemeConfig {
    // Base Color Palette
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

    // Additional Colors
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

    object StatusColors {
        val success = Color(0xFF4CAF50)
        val error = Color(0xFFF44336)
        val warning = Color(0xFFFF9800)
        val info = Color(0xFF2196F3)
    }

    // Dark Mode Colors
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

    // Additional Dark Colors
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

        fun getTextColor(isHighEmphasis: Boolean = true): Color {
            return if (isDarkMode) {
                Color.White.copy(alpha = if (isHighEmphasis) 1f else 0.7f)
            } else {
                neutral_charcoal.copy(alpha = if (isHighEmphasis) 1f else 0.7f)
            }
        }

        // Base UI Colors
        object UI {
            val active get() = if (isDarkMode) dark_coral else modern_coral
            val inactive get() = if (isDarkMode) Color.White.copy(alpha = 0.4f) else neutral_slate.copy(alpha = 0.6f)
            val disabled get() = if (isDarkMode) Color.White.copy(alpha = 0.2f) else neutral_slate.copy(alpha = 0.4f)
            val border get() = if (isDarkMode) Color.White.copy(alpha = 0.12f) else neutral_mist
            val overlay get() = if (isDarkMode) Color.Black.copy(alpha = 0.5f) else neutral_slate.copy(alpha = 0.4f)

            val textPrimary get() = getTextColor(isHighEmphasis = true)
            val textSecondary get() = getTextColor(isHighEmphasis = false)
            val contentBackground get() = getSurfaceColor(0)
            val cardBackground get() = getSurfaceColor(1)
            val modalBackground get() = getSurfaceColor(2)
        }

        // Section colors (high-level categories)
        object Sections {
            val history get() = if (isDarkMode) dark_amber else modern_amber
            val geography get() = if (isDarkMode) dark_teal else modern_teal
            val polity get() = if (isDarkMode) dark_deep_purple else modern_deep_purple
            val economy get() = if (isDarkMode) dark_lime else modern_lime
            val science get() = if (isDarkMode) dark_cyan else modern_cyan
            val environment get() = if (isDarkMode) dark_light_green else modern_light_green
            val culture get() = if (isDarkMode) dark_orange else modern_orange
            val current_affairs get() = if (isDarkMode) dark_blue_grey else modern_blue_grey

            // Main app sections
            val study get() = if (isDarkMode) dark_indigo else modern_indigo
            val practice get() = if (isDarkMode) dark_lavender else modern_lavender
            val revision get() = if (isDarkMode) dark_mint else modern_mint
            val focus get() = if (isDarkMode) dark_indigo else modern_indigo
            val memory get() = if (isDarkMode) dark_mint else modern_mint
            val reading get() = if (isDarkMode) dark_sky else modern_sky
        }
        val error get() = if (isDarkMode) dark_coral else modern_coral
        val onError get() = if (isDarkMode) Color.Black else Color.White

        // For backward compatibility
        val study get() = Sections.study
        val practice get() = Sections.practice
        val revision get() = Sections.revision
        val focus get() = Sections.focus
        val memory get() = Sections.memory
        val reading get() = Sections.reading
        val writing get() = if (isDarkMode) dark_lavender else modern_lavender
        val problemSolving get() = if (isDarkMode) dark_indigo else modern_indigo
        val research get() = if (isDarkMode) dark_berry else modern_berry
        val analysis get() = if (isDarkMode) dark_berry else modern_berry
        val planning get() = if (isDarkMode) dark_sky else modern_sky
        val creativity get() = if (isDarkMode) dark_lavender else modern_lavender
        val energy get() = if (isDarkMode) dark_coral else modern_coral
        val calm get() = if (isDarkMode) dark_sky else modern_sky

        // Subject Matter Colors (backward compatibility)
        val history get() = Sections.history
        val geography get() = Sections.geography
        val polity get() = Sections.polity
        val economy get() = Sections.economy
        val science get() = Sections.science
        val environment get() = Sections.environment
        val culture get() = Sections.culture
        val current_affairs get() = Sections.current_affairs

        // Status colors (backward compatibility)
        val important get() = if (isDarkMode) dark_coral else modern_coral
        val warning get() = if (isDarkMode) dark_sunshine else modern_sunshine
        val special get() = if (isDarkMode) dark_rose else modern_rose
        val premium get() = if (isDarkMode) dark_berry else modern_berry
        val highlight get() = if (isDarkMode) dark_aqua else modern_aqua
        val success get() = if (isDarkMode) dark_mint else modern_mint

        // UI colors (backward compatibility)
        val active get() = UI.active
        val inactive get() = UI.inactive
        val disabled get() = UI.disabled
        val border get() = UI.border
        val overlay get() = UI.overlay
        val textPrimary get() = UI.textPrimary
        val textSecondary get() = UI.textSecondary
        val contentBackground get() = UI.contentBackground
        val cardBackground get() = UI.cardBackground
        val modalBackground get() = UI.modalBackground

        // Status colors (backward compatibility)
        val completed get() = if (isDarkMode) dark_mint else modern_mint
        val in_progress get() = if (isDarkMode) dark_amber else modern_amber
        val scheduled get() = if (isDarkMode) dark_blue_grey else modern_blue_grey
        val overdue get() = if (isDarkMode) dark_coral else modern_coral
        val cancelled get() = if (isDarkMode) dark_brown else modern_brown
        val excellent get() = if (isDarkMode) dark_mint else modern_mint
        val good get() = if (isDarkMode) dark_light_blue else modern_light_blue
        val average get() = if (isDarkMode) dark_amber else modern_amber
        val needs_improvement get() = if (isDarkMode) dark_coral else modern_coral
        val not_started get() = if (isDarkMode) dark_blue_grey else modern_blue_grey

        // Skill levels (backward compatibility)
        val beginner get() = if (isDarkMode) dark_mint else modern_mint
        val intermediate get() = if (isDarkMode) dark_sky else modern_sky
        val advanced get() = if (isDarkMode) dark_indigo else modern_indigo
        val expert get() = if (isDarkMode) dark_berry else modern_berry
        val master get() = if (isDarkMode) dark_lavender else modern_lavender

        // Difficulty levels (backward compatibility)
        val easy get() = if (isDarkMode) dark_mint else modern_mint
        val medium get() = if (isDarkMode) dark_amber else modern_amber
        val hard get() = if (isDarkMode) dark_coral else modern_coral
        val expert_level get() = if (isDarkMode) dark_deep_purple else modern_deep_purple
    }

    // Subject Matter Colors (Detailed breakdowns)
    object History {
        val ancient get() = if (isDarkMode) Color(0xFF8D6E63).copy(alpha = 0.9f) else Color(0xFF8D6E63)
        val medieval get() = if (isDarkMode) Color(0xFF795548).copy(alpha = 0.9f) else Color(0xFF795548)
        val modern get() = if (isDarkMode) Color(0xFF6D4C41).copy(alpha = 0.9f) else Color(0xFF6D4C41)
        val world get() = if (isDarkMode) Color(0xFF5D4037).copy(alpha = 0.9f) else Color(0xFF5D4037)
    }

    object Culture {
        val heritage get() = if (isDarkMode) Color(0xFFE65100).copy(alpha = 0.9f) else Color(0xFFE65100)
        val art get() = if (isDarkMode) Color(0xFFF57C00).copy(alpha = 0.9f) else Color(0xFFF57C00)
        val architecture get() = if (isDarkMode) Color(0xFFFB8C00).copy(alpha = 0.9f) else Color(0xFFFB8C00)
        val literature get() = if (isDarkMode) Color(0xFFFF9800).copy(alpha = 0.9f) else Color(0xFFFF9800)
    }

    object Geography {
        val physical get() = if (isDarkMode) Color(0xFF2E7D32).copy(alpha = 0.9f) else Color(0xFF2E7D32)
        val indian get() = if (isDarkMode) Color(0xFF388E3C).copy(alpha = 0.9f) else Color(0xFF388E3C)
        val climate get() = if (isDarkMode) Color(0xFF43A047).copy(alpha = 0.9f) else Color(0xFF43A047)
        val ocean get() = if (isDarkMode) Color(0xFF00ACC1).copy(alpha = 0.9f) else Color(0xFF00ACC1)
        val geomorphology get() = if (isDarkMode) Color(0xFF00BCD4).copy(alpha = 0.9f) else Color(0xFF00BCD4)
        val biogeography get() = if (isDarkMode) Color(0xFF26A69A).copy(alpha = 0.9f) else Color(0xFF26A69A)
    }

    object Polity {
        val constitution get() = if (isDarkMode) Color(0xFF303F9F).copy(alpha = 0.9f) else Color(0xFF303F9F)
        val governance get() = if (isDarkMode) Color(0xFF3949AB).copy(alpha = 0.9f) else Color(0xFF3949AB)
        val public_policy get() = if (isDarkMode) Color(0xFF1E88E5).copy(alpha = 0.9f) else Color(0xFF1E88E5)
        val ir get() = if (isDarkMode) Color(0xFF039BE5).copy(alpha = 0.9f) else Color(0xFF039BE5)
        val social_justice get() = if (isDarkMode) Color(0xFF00897B).copy(alpha = 0.9f) else Color(0xFF00897B)
    }

    object Economics {
        val macro get() = if (isDarkMode) Color(0xFFC0CA33).copy(alpha = 0.9f) else Color(0xFFC0CA33)
        val micro get() = if (isDarkMode) Color(0xFFAFB42B).copy(alpha = 0.9f) else Color(0xFFAFB42B)
        val indian get() = if (isDarkMode) Color(0xFF9E9D24).copy(alpha = 0.9f) else Color(0xFF9E9D24)
        val banking get() = if (isDarkMode) Color(0xFFF9A825).copy(alpha = 0.9f) else Color(0xFFF9A825)
        val fiscal get() = if (isDarkMode) Color(0xFFFFB300).copy(alpha = 0.9f) else Color(0xFFFFB300)
    }

    object Environment {
        val biodiversity get() = if (isDarkMode) Color(0xFF558B2F).copy(alpha = 0.9f) else Color(0xFF558B2F)
        val general get() = if (isDarkMode) Color(0xFF33691E).copy(alpha = 0.9f) else Color(0xFF33691E)
        val ecology get() = if (isDarkMode) Color(0xFF1B5E20).copy(alpha = 0.9f) else Color(0xFF1B5E20)
        val climate get() = if (isDarkMode) Color(0xFF004D40).copy(alpha = 0.9f) else Color(0xFF004D40)
        val pollution get() = if (isDarkMode) Color(0xFFC62828).copy(alpha = 0.9f) else Color(0xFFC62828)
    }

    object Science {
        val physics get() = if (isDarkMode) Color(0xFF6200EA).copy(alpha = 0.9f) else Color(0xFF6200EA)
        val chemistry get() = if (isDarkMode) Color(0xFF651FFF).copy(alpha = 0.9f) else Color(0xFF651FFF)
        val biology get() = if (isDarkMode) Color(0xFF7C4DFF).copy(alpha = 0.9f) else Color(0xFF7C4DFF)
        val space get() = if (isDarkMode) Color(0xFF3D5AFE).copy(alpha = 0.9f) else Color(0xFF3D5AFE)
        val technology get() = if (isDarkMode) Color(0xFF304FFE).copy(alpha = 0.9f) else Color(0xFF304FFE)
    }

    object Ethics {
        val theory get() = if (isDarkMode) Color(0xFFAA00FF).copy(alpha = 0.9f) else Color(0xFFAA00FF)
        val thinkers get() = if (isDarkMode) Color(0xFFD500F9).copy(alpha = 0.9f) else Color(0xFFD500F9)
        val governance get() = if (isDarkMode) Color(0xFFE040FB).copy(alpha = 0.9f) else Color(0xFFE040FB)
        val case_studies get() = if (isDarkMode) Color(0xFFEC407A).copy(alpha = 0.9f) else Color(0xFFEC407A)
        val integrity get() = if (isDarkMode) Color(0xFFD81B60).copy(alpha = 0.9f) else Color(0xFFD81B60)
    }

    object Progress {
        val not_started get() = if (isDarkMode) Color(0xFF78909C).copy(alpha = 0.9f) else Color(0xFF78909C)
        val just_started get() = if (isDarkMode) Color(0xFF90A4AE).copy(alpha = 0.9f) else Color(0xFF90A4AE)
        val in_progress get() = if (isDarkMode) Color(0xFF29B6F6).copy(alpha = 0.9f) else Color(0xFF29B6F6)
        val progressing_well get() = if (isDarkMode) Color(0xFF00ACC1).copy(alpha = 0.9f) else Color(0xFF00ACC1)
        val almost_done get() = if (isDarkMode) Color(0xFF26A69A).copy(alpha = 0.9f) else Color(0xFF26A69A)
        val completed get() = if (isDarkMode) Color(0xFF66BB6A).copy(alpha = 0.9f) else Color(0xFF66BB6A)
        val mastered get() = if (isDarkMode) Color(0xFF43A047).copy(alpha = 0.9f) else Color(0xFF43A047)
        val needs_revision get() = if (isDarkMode) Color(0xFFFFB74D).copy(alpha = 0.9f) else Color(0xFFFFB74D)
        val struggling get() = if (isDarkMode) Color(0xFFEF5350).copy(alpha = 0.9f) else Color(0xFFEF5350)
        val priority get() = if (isDarkMode) Color(0xFFF44336).copy(alpha = 0.9f) else Color(0xFFF44336)
    }

    object Charts {
        val primary get() = if (isDarkMode) dark_indigo else modern_indigo
        val secondary get() = if (isDarkMode) dark_mint else modern_mint
        val tertiary get() = if (isDarkMode) dark_coral else modern_coral
        val accent1 get() = if (isDarkMode) dark_amber else modern_amber
        val accent2 get() = if (isDarkMode) dark_lavender else modern_lavender
        val accent3 get() = if (isDarkMode) dark_teal else modern_teal
        val accent4 get() = if (isDarkMode) dark_deep_purple else modern_deep_purple
        val accent5 get() = if (isDarkMode) dark_orange else modern_orange
    }

    object Timeline {
        val past get() = if (isDarkMode) dark_blue_grey else modern_blue_grey
        val current get() = if (isDarkMode) dark_mint else modern_mint
        val future get() = if (isDarkMode) dark_indigo else modern_indigo
        val milestone get() = if (isDarkMode) dark_coral else modern_coral
        val important get() = if (isDarkMode) dark_rose else modern_rose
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

    // Helper function for eye comfort mode color adjustment
    private fun Color.adjustForEyeComfort(): Color {
        val warmFilter = Color(0xFFF7E9D9)
        return compositeOver(warmFilter.copy(alpha = 0.15f))
    }
}