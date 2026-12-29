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

private val DarkColorScheme = darkColorScheme(
    primary = CrimsonDarkPrimary,
    onPrimary = Color(0xFF3E0509),
    primaryContainer = CrimsonDarkContainer,
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = GoldDarkSecondary,
    onSecondary = Color(0xFF332500),
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = Color(0xFFFBE6A6),
    tertiary = SapphireDarkTertiary,
    onTertiary = Color(0xFF042547),
    tertiaryContainer = SapphireDarkContainer,
    onTertiaryContainer = Color(0xFFD6E5FA),
    background = PavilionBg,
    onBackground = VellumLightText,
    surface = PavilionSurface,
    onSurface = VellumLightText,
    surfaceVariant = PavilionVariant,
    onSurfaceVariant = VellumMutedText,
    surfaceContainerLowest = Color(0xFF14100D),
    surfaceContainerLow = PavilionSurface,
    surfaceContainer = PavilionVariant,
    surfaceContainerHigh = PavilionHigh,
    surfaceContainerHighest = Color(0xFF473A30),
    outline = PavilionBorder,
    outlineVariant = Color(0xFF41352B),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainerLight,
    onPrimaryContainer = OnCrimsonContainerLight,
    secondary = HeraldicGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = RoyalSapphire,
    onTertiary = Color.White,
    tertiaryContainer = SapphireContainerLight,
    onTertiaryContainer = OnSapphireContainerLight,
    background = ParchmentBg,
    onBackground = IronGallInk,
    surface = ParchmentSurface,
    onSurface = IronGallInk,
    surfaceVariant = ParchmentVariant,
    onSurfaceVariant = SepiaInkMuted,
    surfaceContainerLowest = Color(0xFFFFFCF5),
    surfaceContainerLow = ParchmentSurface,
    surfaceContainer = ParchmentVariant,
    surfaceContainerHigh = ParchmentHigh,
    surfaceContainerHighest = Color(0xFFDCCBB0),
    outline = ParchmentBorder,
    outlineVariant = Color(0xFFDDD0B8),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

val JoustShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ToCryAJoustTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = JoustShapes,
        content = content,
    )
}
