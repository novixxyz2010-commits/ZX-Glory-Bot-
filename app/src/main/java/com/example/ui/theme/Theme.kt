package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ZXGloryColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = TerminalBlack,
    primaryContainer = NeonCyanSurface,
    onPrimaryContainer = NeonCyan,
    secondary = EmeraldOnline,
    onSecondary = TerminalBlack,
    secondaryContainer = EmeraldSurface,
    onSecondaryContainer = EmeraldOnline,
    tertiary = CyberYellow,
    onTertiary = TerminalBlack,
    tertiaryContainer = CyberYellowSurface,
    onTertiaryContainer = CyberYellow,
    background = TerminalBlack,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = TerminalVoid,
    surfaceContainerLow = TerminalBlack,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceElevated,
    surfaceContainerHighest = NavySurfaceHighlight,
    outline = NavyBorder,
    outlineVariant = NavyBorderBright,
    error = CrimsonError,
    onError = TerminalBlack,
    errorContainer = CrimsonSurface,
    onErrorContainer = CrimsonError
)

private val TerminalShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun ZXGloryTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZXGloryColorScheme,
        typography = Typography,
        shapes = TerminalShapes,
        content = content
    )
}
