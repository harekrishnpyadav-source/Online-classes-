package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = Color.White,
    primaryContainer = RoyalIndigoContainer,
    onPrimaryContainer = OnRoyalIndigoContainer,
    secondary = SaffronAmber,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = ScholarEmerald,
    onTertiary = Color.White,
    tertiaryContainer = ScholarEmeraldContainer,
    onTertiaryContainer = OnScholarEmeraldContainer,
    error = LiveCrimson,
    onError = Color.White,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = OnLiveCrimsonContainer,
    background = WarmIvory,
    onBackground = InkDark,
    surface = SurfaceWhite,
    onSurface = InkDark,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = Color(0xFFF7F6F1),
    surfaceContainer = SurfaceMuted,
    surfaceContainerHigh = Color(0xFFECEAE2),
    surfaceContainerHighest = SurfaceStrong,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFE5E2D9),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = Color(0xFF0B1F44),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = SaffronAmberLight,
    onSecondary = Color(0xFF3E1C00),
    secondaryContainer = Color(0xFF5C2D04),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = ScholarEmeraldLight,
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF115E59),
    onTertiaryContainer = Color(0xFFCCFBF1),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = NightCanvas,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = NightTextMuted,
    surfaceContainerLowest = NightCanvas,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceElevated,
    surfaceContainerHigh = Color(0xFF223354),
    surfaceContainerHighest = Color(0xFF2A3E63),
    outline = NightOutline,
    outlineVariant = Color(0xFF1F2E4A),
)

val IdealPathShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun IdealPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = IdealPathTypography,
        shapes = IdealPathShapes,
        content = content,
    )
}
