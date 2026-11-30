package com.example.ui.theme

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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BellisThemeMode(val storageValue: String, val label: String) {
    SYSTEM("system", "Auto"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromStorage(raw: String?): BellisThemeMode =
            entries.firstOrNull { it.storageValue.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

@Immutable
data class BellisColors(
    val isDark: Boolean,
    val canvas: Color,
    val headerBg: Color,
    val headerCard: Color,
    val headerBorder: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val navBarBg: Color,
    val navBarBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val gold: Color,
    val goldInk: Color,
    val goldSoft: Color,
    val successInk: Color,
    val errorInk: Color,
    val shimmerColors: List<Color>
)

val LightBellisColors = BellisColors(
    isDark = false,
    canvas = BellisIvory,
    headerBg = BellisHeaderIvory,
    headerCard = BellisProductCard,
    headerBorder = BellisProductBorder,
    surface = BellisProductCard,
    surfaceElevated = BellisCreamSurface,
    surfaceSubtle = BellisCreamSubtle,
    border = BellisProductBorder,
    navBarBg = BellisProductCard,
    navBarBorder = BellisProductBorder,
    textPrimary = BellisInkPrimary,
    textSecondary = BellisInkSecondary,
    textMuted = BellisInkMuted,
    gold = BellisGold,
    goldInk = BellisGoldInk,
    goldSoft = BellisGoldSoft,
    successInk = BellisSuccessInk,
    errorInk = BellisErrorInk,
    shimmerColors = listOf(
        Color(0xFFECE5D5),
        Color(0xFFFAF6EC),
        Color(0xFFF1EADF),
        Color(0xFFECE5D5)
    )
)

val DarkBellisColors = BellisColors(
    isDark = true,
    canvas = BellisObsidian,
    headerBg = BellisBlack,
    headerCard = BellisCard,
    headerBorder = BellisGlassBorder,
    surface = BellisCard,
    surfaceElevated = BellisCardElevated,
    surfaceSubtle = BellisGlassSurface,
    border = BellisGlassBorder,
    navBarBg = BellisBlack,
    navBarBorder = Color(0xFF1F2430),
    textPrimary = BellisTextPrimary,
    textSecondary = BellisTextSecondary,
    textMuted = BellisTextMuted,
    gold = BellisGold,
    goldInk = BellisGold,
    goldSoft = BellisGoldSoftDark,
    successInk = BellisSuccessLight,
    errorInk = BellisErrorLight,
    shimmerColors = listOf(
        Color(0xFF171A21),
        Color(0xFF282E3A),
        Color(0xFF1E222B),
        Color(0xFF171A21)
    )
)

val LocalBellisColors = staticCompositionLocalOf { LightBellisColors }

object BellisTheme {
    val colors: BellisColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBellisColors.current
}

private val BellisLightColorScheme = lightColorScheme(
    primary = BellisGold,
    onPrimary = BellisDarkText,
    primaryContainer = BellisGoldSoft,
    onPrimaryContainer = BellisGoldInk,
    secondary = BellisAmberDeep,
    onSecondary = BellisDarkText,
    secondaryContainer = BellisCreamSurface,
    onSecondaryContainer = BellisInkPrimary,
    tertiary = BellisGoldInk,
    onTertiary = Color.White,
    background = BellisIvory,
    onBackground = BellisInkPrimary,
    surface = BellisProductCard,
    onSurface = BellisInkPrimary,
    surfaceVariant = BellisCreamSurface,
    onSurfaceVariant = BellisInkSecondary,
    outline = BellisProductBorder,
    outlineVariant = BellisProductBorder,
    error = BellisErrorInk,
    onError = Color.White
)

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
    background = BellisObsidian,
    onBackground = BellisTextPrimary,
    surface = BellisCard,
    onSurface = BellisTextPrimary,
    surfaceVariant = BellisCardElevated,
    onSurfaceVariant = BellisTextSecondary,
    outline = BellisGlassBorder,
    outlineVariant = BellisGlassBorder,
    error = BellisErrorLight,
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
fun BellisTripsTheme(
    themeMode: BellisThemeMode = BellisThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        BellisThemeMode.SYSTEM -> isSystemInDarkTheme()
        BellisThemeMode.LIGHT -> false
        BellisThemeMode.DARK -> true
    }
    val bellisColors = if (isDark) DarkBellisColors else LightBellisColors
    val materialColorScheme = if (isDark) BellisDarkColorScheme else BellisLightColorScheme

    CompositionLocalProvider(LocalBellisColors provides bellisColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = BellisTypography,
            shapes = BellisShapes,
            content = content
        )
    }
}

