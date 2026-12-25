package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DreamVaultDarkColorScheme = darkColorScheme(
    primary = MetallicGold,
    onPrimary = ObsidianBlack,
    primaryContainer = MetallicGoldContainer,
    onPrimaryContainer = MetallicGold,
    secondary = EmeraldVault,
    onSecondary = ObsidianBlack,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldVault,
    tertiary = CoralMissed,
    onTertiary = TextPrimary,
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = CoralMissed,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = ObsidianElevated,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianElevated,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardAlt,
    outline = HairlineBorder,
    outlineVariant = SlateDim,
    error = CoralMissed,
    onError = TextPrimary,
    errorContainer = CoralContainer,
    onErrorContainer = CoralMissed
)

val DreamVaultShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DreamVaultTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DreamVaultDarkColorScheme,
        typography = DreamVaultTypography,
        shapes = DreamVaultShapes,
        content = content
    )
}
