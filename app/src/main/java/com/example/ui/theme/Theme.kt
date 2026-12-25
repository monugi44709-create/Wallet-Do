package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

@Immutable
data class CreatorExtendedColors(
    val isDark: Boolean,
    val positive: Color,
    val positiveContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val accentBlue: Color,
    val accentBlueContainer: Color,
    val accentViolet: Color,
    val accentVioletContainer: Color,
    val accentCyan: Color,
    val accentAmber: Color,
    val accentAmberContainer: Color,
    val accentCoral: Color,
    val cardBorder: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val textMuted: Color,
    val chartGrid: Color,
    val histogramBar: Color
)

private val DarkExtendedColors = CreatorExtendedColors(
    isDark = true,
    positive = EmeraldBright,
    positiveContainer = EmeraldContainerDark,
    negative = DangerRed,
    negativeContainer = DangerContainerDark,
    accentBlue = CreatorBlueBright,
    accentBlueContainer = CreatorBlueContainerDark,
    accentViolet = ChartVioletSoft,
    accentVioletContainer = ChartVioletContainerDark,
    accentCyan = ChartCyan,
    accentAmber = ChartAmber,
    accentAmberContainer = ChartAmberContainerDark,
    accentCoral = ChartCoral,
    cardBorder = ObsidianBorder,
    glowPrimary = Color(0xFF0E3A4D),
    glowSecondary = Color(0xFF0B2E24),
    textMuted = DarkTextMuted,
    chartGrid = Color(0xFF1E2636),
    histogramBar = Color(0xFF283247)
)

private val LightExtendedColors = CreatorExtendedColors(
    isDark = false,
    positive = EmeraldDark,
    positiveContainer = EmeraldContainerLight,
    negative = DangerRed,
    negativeContainer = DangerContainerLight,
    accentBlue = CreatorBlue,
    accentBlueContainer = CreatorBlueContainerLight,
    accentViolet = ChartViolet,
    accentVioletContainer = ChartVioletContainerLight,
    accentCyan = Color(0xFF0891B2),
    accentAmber = Color(0xFFD97706),
    accentAmberContainer = ChartAmberContainerLight,
    accentCoral = Color(0xFFE11D48),
    cardBorder = LightBorder,
    glowPrimary = Color(0xFFC7E2FE),
    glowSecondary = Color(0xFFC9F3E4),
    textMuted = LightTextMuted,
    chartGrid = Color(0xFFE2E8F0),
    histogramBar = Color(0xFFCBD5E1)
)

val LocalCreatorColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF042419),
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldBright,
    secondary = CreatorBlueBright,
    onSecondary = Color(0xFF071B36),
    secondaryContainer = CreatorBlueContainerDark,
    onSecondaryContainer = CreatorBlueBright,
    tertiary = ChartVioletSoft,
    onTertiary = Color(0xFF1F1240),
    tertiaryContainer = ChartVioletContainerDark,
    onTertiaryContainer = ChartVioletSoft,
    background = ObsidianBg,
    onBackground = DarkTextPrimary,
    surface = ObsidianSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1C2230),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerContainerDark,
    onErrorContainer = Color(0xFFFCA5A5)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDark,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = Color(0xFF065F46),
    secondary = CreatorBlue,
    onSecondary = Color.White,
    secondaryContainer = CreatorBlueContainerLight,
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = ChartViolet,
    onTertiary = Color.White,
    tertiaryContainer = ChartVioletContainerLight,
    onTertiaryContainer = Color(0xFF4C1D95),
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceHigh,
    surfaceContainerHigh = LightSurfaceHighest,
    outline = LightBorder,
    outlineVariant = Color(0xFFE5ECF4),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerContainerLight,
    onErrorContainer = Color(0xFF991B1B)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object CreatorTheme {
    val colors: CreatorExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCreatorColors.current
}

@Composable
fun FBCreatorTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalCreatorColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
