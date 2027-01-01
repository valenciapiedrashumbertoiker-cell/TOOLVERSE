package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ToolverseExtras(
    val isDark: Boolean,
    val bgSecondary: Color,
    val card: Color,
    val cardElevated: Color,
    val border: Color,
    val borderStrong: Color,
    val mintSoft: Color,
    val warning: Color,
    val warningBg: Color,
    val info: Color,
    val infoBg: Color,
    val danger: Color,
    val dangerBg: Color,
    val violet: Color,
    val violetBg: Color,
)

private val DarkExtras = ToolverseExtras(
    isDark = true,
    bgSecondary = TvBgSecondary,
    card = TvCard,
    cardElevated = TvCardElevated,
    border = TvBorder,
    borderStrong = TvBorderStrong,
    mintSoft = TvMintSoft,
    warning = TvAmber,
    warningBg = TvAmberBg,
    info = TvCyan,
    infoBg = TvCyanBg,
    danger = TvCoral,
    dangerBg = TvCoralBg,
    violet = TvViolet,
    violetBg = TvVioletBg,
)

private val LightExtras = ToolverseExtras(
    isDark = false,
    bgSecondary = TvLightBgSecondary,
    card = TvLightCard,
    cardElevated = TvLightCardElevated,
    border = TvLightBorder,
    borderStrong = Color(0xFFB7C7BE),
    mintSoft = Color(0xFFDCF2E7),
    warning = Color(0xFF9A6700),
    warningBg = Color(0xFFFFF4D6),
    info = Color(0xFF0A6E82),
    infoBg = Color(0xFFE0F4F8),
    danger = Color(0xFFB42318),
    dangerBg = Color(0xFFFDECEB),
    violet = Color(0xFF5A3DB8),
    violetBg = Color(0xFFEEE9FC),
)

val LocalToolverseExtras = staticCompositionLocalOf { DarkExtras }

private val DarkColorScheme = darkColorScheme(
    primary = TvMint,
    onPrimary = Color(0xFF072115),
    primaryContainer = TvMintSoft,
    onPrimaryContainer = TvMint,
    secondary = TvGreenSecondary,
    onSecondary = Color(0xFF062013),
    secondaryContainer = Color(0xFF153124),
    onSecondaryContainer = TvMint,
    tertiary = TvCyan,
    onTertiary = Color(0xFF072128),
    background = TvBgPrimary,
    onBackground = TvTextPrimary,
    surface = TvBgPrimary,
    onSurface = TvTextPrimary,
    surfaceVariant = TvCard,
    onSurfaceVariant = TvTextSecondary,
    surfaceContainerLowest = TvBgPrimary,
    surfaceContainerLow = TvBgSecondary,
    surfaceContainer = TvCard,
    surfaceContainerHigh = TvCardElevated,
    surfaceContainerHighest = Color(0xFF23322B),
    outline = TvBorderStrong,
    outlineVariant = TvBorder,
    error = TvCoral,
    onError = Color(0xFF2B0B09),
    errorContainer = TvCoralBg,
    onErrorContainer = TvCoral,
)

private val LightColorScheme = lightColorScheme(
    primary = TvLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F3E5),
    onPrimaryContainer = Color(0xFF0B3D27),
    secondary = TvLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE1F5EB),
    onSecondaryContainer = Color(0xFF10492E),
    tertiary = Color(0xFF0A6E82),
    onTertiary = Color.White,
    background = TvLightBgPrimary,
    onBackground = TvLightTextPrimary,
    surface = TvLightBgPrimary,
    onSurface = TvLightTextPrimary,
    surfaceVariant = TvLightCardElevated,
    onSurfaceVariant = TvLightTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = TvLightBgSecondary,
    surfaceContainer = TvLightCard,
    surfaceContainerHigh = TvLightCardElevated,
    surfaceContainerHighest = Color(0xFFE2EBE5),
    outline = Color(0xFF8EA197),
    outlineVariant = TvLightBorder,
    error = Color(0xFFB42318),
    onError = Color.White,
    errorContainer = Color(0xFFFDECEB),
    onErrorContainer = Color(0xFF6B140E),
)

val ToolverseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ToolverseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) DarkExtras else LightExtras

    CompositionLocalProvider(LocalToolverseExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ToolverseTypography,
            shapes = ToolverseShapes,
            content = content,
        )
    }
}

object ToolverseThemeExtras {
    val colors: ToolverseExtras
        @Composable get() = LocalToolverseExtras.current
}
