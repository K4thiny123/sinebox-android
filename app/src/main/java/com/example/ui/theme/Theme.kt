package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SineBoxDarkColorScheme = darkColorScheme(
    primary = SineCrimson,
    onPrimary = SineTextPrimary,
    primaryContainer = SineCrimsonContainer,
    onPrimaryContainer = SineTextPrimary,
    secondary = SineGold,
    onSecondary = SineObsidian,
    secondaryContainer = SineElevated,
    onSecondaryContainer = SineGold,
    tertiary = SineEmerald,
    onTertiary = SineObsidian,
    background = SineObsidian,
    onBackground = SineTextPrimary,
    surface = SineObsidian,
    onSurface = SineTextPrimary,
    surfaceVariant = SineCharcoal,
    onSurfaceVariant = SineTextSecondary,
    surfaceContainerLowest = SineObsidian,
    surfaceContainerLow = SineCharcoal,
    surfaceContainer = SineElevated,
    surfaceContainerHigh = SineSurfaceHigh,
    surfaceContainerHighest = ColorExtensions.SurfaceHighest,
    outline = SineOutline,
    outlineVariant = SineOutlineSubtle
)

private object ColorExtensions {
    val SurfaceHighest = androidx.compose.ui.graphics.Color(0xFF30303E)
}

val SineBoxShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SineBoxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SineBoxDarkColorScheme,
        typography = SineBoxTypography,
        shapes = SineBoxShapes,
        content = content
    )
}
