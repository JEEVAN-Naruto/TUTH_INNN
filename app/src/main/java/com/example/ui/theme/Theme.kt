package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TruthInColorScheme = lightColorScheme(
    primary = BrandLime,
    onPrimary = Obsidian,
    primaryContainer = SageFraming,
    onPrimaryContainer = Obsidian,
    secondary = Obsidian,
    onSecondary = PureWhite,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = PureWhite,
    tertiary = WarmAmber,
    onTertiary = Obsidian,
    error = CoralRed,
    onError = PureWhite,
    background = SageCanvas,
    onBackground = Obsidian,
    surface = PureWhite,
    onSurface = Obsidian,
    surfaceVariant = SageFraming,
    onSurfaceVariant = MutedCharcoal,
    outline = SubtleDivider
)

private val TruthInShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TruthInTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TruthInColorScheme,
        typography = TruthInTypography,
        shapes = TruthInShapes,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) = TruthInTheme(content = content)
