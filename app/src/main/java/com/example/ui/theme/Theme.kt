package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TitaniumRoyalColorScheme = darkColorScheme(
    primary = RoyalBlue600,
    onPrimary = Color.White,
    primaryContainer = RoyalBlue700,
    onPrimaryContainer = Color.White,
    secondary = RoyalBlue500,
    onSecondary = Color.White,
    secondaryContainer = Charcoal800,
    onSecondaryContainer = TextPrimary,
    tertiary = Emerald500,
    onTertiary = Color.Black,
    background = Charcoal950,
    onBackground = TextPrimary,
    surface = Charcoal900,
    onSurface = TextPrimary,
    surfaceVariant = Charcoal800,
    onSurfaceVariant = TextSecondary,
    outline = Charcoal700,
    outlineVariant = Charcoal600,
    error = Red500,
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CtaSaoudiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TitaniumRoyalColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
