package com.Navbuso2.Guzsol.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VegasColorScheme = darkColorScheme(
    primary = NeonMagenta,
    onPrimary = TextPrimary,
    primaryContainer = MagentaDeep,
    onPrimaryContainer = TextPrimary,
    secondary = NeonCyan,
    onSecondary = BgDeep,
    secondaryContainer = PanelStage,
    onSecondaryContainer = TextPrimary,
    tertiary = NeonGold,
    onTertiary = BgDeep,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = SurfaceNight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    error = NeonRed,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VegasColorScheme,
        typography = AppTypography,
        content = content
    )
}
