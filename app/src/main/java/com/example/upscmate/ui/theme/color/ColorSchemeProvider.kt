package com.example.upscmate.ui.theme.color

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import com.example.upscmate.ui.theme.config.ThemeMode

/**
 * Provides color schemes for the application based on current theme configuration
 */
object ColorSchemeProvider {

    private val LightColorScheme = lightColorScheme(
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

    private val DarkColorScheme = darkColorScheme(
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

    private val OLEDColorScheme = darkColorScheme(
        primary = ColorPalette.PrimaryLight,
        onPrimary = ColorPalette.Black,
        primaryContainer = ColorPalette.PrimaryDark,
        onPrimaryContainer = ColorPalette.PrimaryLight,
        
        secondary = ColorPalette.SecondaryLight,
        onSecondary = ColorPalette.Black,
        secondaryContainer = ColorPalette.SecondaryDark,
        onSecondaryContainer = ColorPalette.SecondaryLight,
        
        background = ColorPalette.OLEDBlack,
        onBackground = ColorPalette.White,
        surface = ColorPalette.OLEDGray,
        onSurface = ColorPalette.White,
        surfaceVariant = ColorPalette.OLEDSurface,
        onSurfaceVariant = ColorPalette.Gray300,
        
        outline = ColorPalette.Gray700
    )

    @Composable
    fun getColorScheme(
        isDark: Boolean,
        themeMode: ThemeMode,
        eyeComfortEnabled: Boolean = false
    ): ColorScheme {
        val context = LocalContext.current
        val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        val scheme = when {
            supportsDynamic -> {
                if (isDark) dynamicDarkColorScheme(context)
                else dynamicLightColorScheme(context)
            }
            isDark -> when (themeMode) {
                ThemeMode.AMOLED_OPTIMIZED -> OLEDColorScheme
                else -> DarkColorScheme
            }
            else -> LightColorScheme
        }

        return if (eyeComfortEnabled) {
            scheme.copy(
                background = applyWarmFilter(scheme.background),
                surface = applyWarmFilter(scheme.surface),
                surfaceVariant = applyWarmFilter(scheme.surfaceVariant)
            )
        } else {
            scheme
        }
    }

    private fun applyWarmFilter(color: Color): Color {
        val warmFilter = ColorPalette.WarmFilter
        return warmFilter.copy(alpha = 0.15f).compositeOver(color)
    }
}