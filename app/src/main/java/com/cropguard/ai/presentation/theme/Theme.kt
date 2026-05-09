package com.cropguard.ai.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val DarkColorScheme = darkColorScheme(
    primary = CropGuardPalette.Dark.Primary,
    secondary = CropGuardPalette.Dark.PrimaryLight,
    tertiary = CropGuardPalette.Dark.Healthy,
    background = CropGuardPalette.Dark.Background,
    surface = CropGuardPalette.Dark.Surface,
    onPrimary = CropGuardPalette.Dark.OnPrimary,
    onBackground = CropGuardPalette.Dark.OnBackground,
    onSurface = CropGuardPalette.Dark.OnSurface,
    error = CropGuardPalette.Dark.Error
)

private val LightColorScheme = lightColorScheme(
    primary = CropGuardPalette.Light.Primary,
    secondary = CropGuardPalette.Light.PrimaryLight,
    tertiary = CropGuardPalette.Light.Healthy,
    background = CropGuardPalette.Light.Background,
    surface = CropGuardPalette.Light.Surface,
    onPrimary = CropGuardPalette.Light.OnPrimary,
    onBackground = CropGuardPalette.Light.OnBackground,
    onSurface = CropGuardPalette.Light.OnSurface,
    error = CropGuardPalette.Light.Error
)

@Composable
fun CropGuardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val cropGuardColors = if (darkTheme) CropGuardPalette.Dark else CropGuardPalette.Light
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = cropGuardColors.PrimaryDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalCropGuardColors provides cropGuardColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CropGuardTypography,
            shapes = CropGuardShapes,
            content = content
        )
    }
}

/**
 * Convenience accessor for CropGuardColors that adapts to the current theme.
 * Allows existing code using `CropGuardColors.PropertyName` to work without changes.
 */
val CropGuardColors: CropGuardColors
    @Composable
    @ReadOnlyComposable
    get() = LocalCropGuardColors.current
