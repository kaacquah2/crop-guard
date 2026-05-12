package com.cropguard.ai.presentation.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Unified color palette for CropGuard AI.
 * Redefined as a data class to support adaptive theme switching via CompositionLocal.
 */
data class CropGuardColors(
    val Primary: Color,
    val PrimaryLight: Color,
    val PrimaryDark: Color,
    val Background: Color,
    val Surface: Color,
    val SurfaceVariant: Color,
    val OnPrimary: Color,
    val OnBackground: Color,
    val OnSurface: Color,
    val OnBackgroundSecondary: Color,
    val Border: Color,
    val Muted: Color,
    val Divider: Color,
    val Error: Color,
    val Success: Color,
    val Warning: Color,
    val Healthy: Color,
    val HealthyBg: Color,
    val DiseaseRed: Color,
    val DiseaseBg: Color,
    val LowConfidence: Color,
    val LowConfidenceBg: Color,
    val Accent: Color,
    val LimeDark: Color,
    val BadgeDiseasedBg: Color,
    val BadgeHealthyBg: Color,
    val BadgeWarningBg: Color,
    val SeverityEarly: Color,
    val SeverityModerate: Color,
    val SeveritySevere: Color,
    val isDark: Boolean
)

object CropGuardPalette {
    // Light Palette - Clean & Fresh
    val Light = CropGuardColors(
        Primary = Color(0xFF2D6A1F),
        PrimaryLight = Color(0xFF4C9A3C),
        PrimaryDark = Color(0xFF1A3D0A),
        Background = Color(0xFFF9FBF8),
        Surface = Color(0xFFFFFFFF),
        SurfaceVariant = Color(0xFFF1F5EF),
        OnPrimary = Color(0xFFFFFFFF),
        OnBackground = Color(0xFF1A1A1A),
        OnSurface = Color(0xFF1A1A1A),
        OnBackgroundSecondary = Color(0xFF666666),
        Border = Color(0xFFE0E6DD),
        Muted = Color(0xFF888888),
        Divider = Color(0xFFEEEEEE),
        Error = Color(0xFFB00020),
        Success = Color(0xFF4CAF50),
        Warning = Color(0xFFFFC107),
        Healthy = Color(0xFF639922),
        HealthyBg = Color(0xFFF0F9EB),
        DiseaseRed = Color(0xFFE24B4A),
        DiseaseBg = Color(0xFFFFF0F0),
        LowConfidence = Color(0xFFEF9F27),
        LowConfidenceBg = Color(0xFFFDF5E4),
        Accent = Color(0xFFD4E157),
        LimeDark = Color(0xFFAFB42B),
        BadgeDiseasedBg = Color(0xFFFFF0F0),
        BadgeHealthyBg = Color(0xFFF0F9EB),
        BadgeWarningBg = Color(0xFFFDF5E4),
        SeverityEarly = Color(0xFFEF9F27),
        SeverityModerate = Color(0xFFE67E22),
        SeveritySevere = Color(0xFFE24B4A),
        isDark = false
    )

    // Dark Palette - Premium Deep Green Forest
    val Dark = CropGuardColors(
        Primary = Color(0xFF4C9A3C),
        PrimaryLight = Color(0xFF76C35F),
        PrimaryDark = Color(0xFF2D6A1F),
        Background = Color(0xFF0C1409),
        Surface = Color(0xFF162012),
        SurfaceVariant = Color(0xFF253320),
        OnPrimary = Color(0xFFFFFFFF),
        OnBackground = Color(0xFFE8F0E5),
        OnSurface = Color(0xFFE8F0E5),
        OnBackgroundSecondary = Color(0xFFA8B5A5),
        Border = Color(0xFF2D3B28),
        Muted = Color(0xFF7A8678),
        Divider = Color(0xFF1F2B1A),
        Error = Color(0xFFCF6679),
        Success = Color(0xFF81C784),
        Warning = Color(0xFFFFD54F),
        Healthy = Color(0xFF9CCC65),
        HealthyBg = Color(0xFF1B2B13),
        DiseaseRed = Color(0xFFEF5350),
        DiseaseBg = Color(0xFF331A1A),
        LowConfidence = Color(0xFFFFB74D),
        LowConfidenceBg = Color(0xFF2E2413),
        Accent = Color(0xFFE6EE9C),
        LimeDark = Color(0xFFC0CA33),
        BadgeDiseasedBg = Color(0xFF331A1A),
        BadgeHealthyBg = Color(0xFF1B2B13),
        BadgeWarningBg = Color(0xFF2E2413),
        SeverityEarly = Color(0xFFFFB74D),
        SeverityModerate = Color(0xFFFB8C00),
        SeveritySevere = Color(0xFFEF5350),
        isDark = true
    )
}

val LocalCropGuardColors = staticCompositionLocalOf { CropGuardPalette.Light }
