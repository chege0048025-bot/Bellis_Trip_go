package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BellisDarkColorScheme = darkColorScheme(
    primary = BellisGold,
    onPrimary = BellisPureBlack,
    primaryContainer = ColorTokens.GoldContainer,
    onPrimaryContainer = BellisGold,
    secondary = BellisLime,
    onSecondary = BellisPureBlack,
    secondaryContainer = ColorTokens.LimeContainer,
    onSecondaryContainer = BellisLime,
    tertiary = BellisAmberDeep,
    onTertiary = BellisPureBlack,
    background = BellisBlack,
    onBackground = BellisTextPrimary,
    surface = BellisCard,
    onSurface = BellisTextPrimary,
    surfaceVariant = BellisCardElevated,
    onSurfaceVariant = BellisTextSecondary,
    outline = BellisGlassBorder,
    error = BellisError,
    onError = BellisPureBlack
)

private object ColorTokens {
    val GoldContainer = androidx.compose.ui.graphics.Color(0xFF2B2305)
    val LimeContainer = androidx.compose.ui.graphics.Color(0xFF1A240E)
}

val BellisShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BellisTripsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BellisDarkColorScheme,
        typography = BellisTypography,
        shapes = BellisShapes,
        content = content
    )
}
