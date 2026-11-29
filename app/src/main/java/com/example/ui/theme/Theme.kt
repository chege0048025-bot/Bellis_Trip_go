package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BellisDarkColorScheme = darkColorScheme(
    primary = BellisGold,
    onPrimary = BellisDarkText,
    primaryContainer = ColorTokens.GoldContainer,
    onPrimaryContainer = BellisGold,
    secondary = BellisAmberSoft,
    onSecondary = BellisDarkText,
    secondaryContainer = ColorTokens.GoldMutedContainer,
    onSecondaryContainer = BellisAmberSoft,
    tertiary = BellisAmberDeep,
    onTertiary = BellisDarkText,
    background = BellisBlack,
    onBackground = BellisTextPrimary,
    surface = BellisCard,
    onSurface = BellisTextPrimary,
    surfaceVariant = BellisCardElevated,
    onSurfaceVariant = BellisTextSecondary,
    outline = BellisGlassBorder,
    outlineVariant = BellisGlassBorder,
    error = BellisError,
    onError = BellisDarkText
)

private object ColorTokens {
    val GoldContainer = Color(0xFF2A2106)
    val GoldMutedContainer = Color(0xFF1F232D)
}

val BellisShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
