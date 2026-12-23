package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StorybookColorScheme = lightColorScheme(
    primary = TangerinePlay,
    onPrimary = Color.White,
    primaryContainer = CreamWarm,
    onPrimaryContainer = InkDark,
    secondary = SkyBright,
    onSecondary = Color.White,
    secondaryContainer = SkySoft,
    onSecondaryContainer = InkDark,
    tertiary = MeadowGreen,
    onTertiary = Color.White,
    tertiaryContainer = MeadowSoft,
    onTertiaryContainer = InkDark,
    background = SkySoft,
    onBackground = InkDark,
    surface = CreamSurface,
    onSurface = InkDark,
    surfaceVariant = CreamCard,
    onSurfaceVariant = InkMedium,
    outline = OutlineSoft,
    error = CoralAlert,
    onError = Color.White
)

private val StorybookShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun HappyKidsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StorybookColorScheme,
        typography = AppTypography,
        shapes = StorybookShapes,
        content = content
    )
}
