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

private val MathraLightColorScheme = lightColorScheme(
    primary = TeddyCaramel,
    onPrimary = Color.White,
    primaryContainer = TeddyHoneySoft,
    onPrimaryContainer = TeddyEspresso,
    secondary = TeddySage,
    onSecondary = Color.White,
    secondaryContainer = TeddySageSoft,
    onSecondaryContainer = Color(0xFF1F4735),
    tertiary = TeddyBlush,
    onTertiary = Color.White,
    tertiaryContainer = TeddyBlushSoft,
    onTertiaryContainer = Color(0xFF5E2628),
    background = TeddyCream,
    onBackground = TeddyEspresso,
    surface = TeddyCream,
    onSurface = TeddyEspresso,
    surfaceVariant = TeddyBiscuit,
    onSurfaceVariant = TeddyCocoa,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = TeddyMilk,
    surfaceContainer = Color(0xFFFBF1E4),
    surfaceContainerHigh = TeddyBiscuit,
    surfaceContainerHighest = TeddySand,
    outline = Color(0xFFD1B9A2),
    outlineVariant = Color(0xFFE8D8C6)
)

private val MathraDarkColorScheme = darkColorScheme(
    primary = AmberGlow,
    onPrimary = CocoaVoid,
    primaryContainer = AmberContainer,
    onPrimaryContainer = Color(0xFFFFDFB5),
    secondary = Color(0xFF83C2A4),
    onSecondary = Color(0xFF103224),
    secondaryContainer = Color(0xFF204837),
    onSecondaryContainer = Color(0xFFC8EBD9),
    tertiary = Color(0xFFF2AFB1),
    onTertiary = Color(0xFF4F1F21),
    tertiaryContainer = Color(0xFF5D2D30),
    onTertiaryContainer = Color(0xFFFFDADA),
    background = CocoaVoid,
    onBackground = CocoaText,
    surface = CocoaVoid,
    onSurface = CocoaText,
    surfaceVariant = CocoaSurfaceHigh,
    onSurfaceVariant = CocoaTextMuted,
    surfaceContainerLowest = Color(0xFF140D0A),
    surfaceContainerLow = CocoaSurface,
    surfaceContainer = Color(0xFF2A1E18),
    surfaceContainerHigh = CocoaSurfaceHigh,
    surfaceContainerHighest = Color(0xFF3D2D24),
    outline = Color(0xFF6B5548),
    outlineVariant = CocoaBorder
)

val MathraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MathraKeyboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MathraDarkColorScheme else MathraLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MathraTypography,
        shapes = MathraShapes,
        content = content
    )
}
