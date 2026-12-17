package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LembahAgungColorScheme = darkColorScheme(
    primary = SovereignGold,
    onPrimary = DeepForestBg,
    primaryContainer = SovereignGoldSoft,
    onPrimaryContainer = SovereignGold,
    secondary = MeadowEmerald,
    onSecondary = DeepForestBg,
    secondaryContainer = MeadowEmeraldSoft,
    onSecondaryContainer = MeadowEmerald,
    tertiary = LakeTurquoise,
    onTertiary = DeepForestBg,
    background = DeepForestBg,
    onBackground = ParchmentText,
    surface = ForestPanelSurface,
    onSurface = ParchmentText,
    surfaceVariant = ForestCardSurface,
    onSurfaceVariant = MutedSageText,
    outline = ForestBorder,
    error = CrimsonAlert,
    onError = ParchmentText
)

@Composable
fun LembahAgungTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LembahAgungColorScheme,
        typography = Typography,
        content = content
    )
}
