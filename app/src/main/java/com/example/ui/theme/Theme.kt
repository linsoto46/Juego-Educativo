package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MisionColorScheme = darkColorScheme(
    primary = TechBlue,
    onPrimary = CrispWhite,
    primaryContainer = TechCardDark,
    onPrimaryContainer = CrispWhite,
    secondary = TechPurple,
    onSecondary = CrispWhite,
    secondaryContainer = Color(0xFF311E6B),
    onSecondaryContainer = CrispWhite,
    tertiary = CyberCyan,
    onTertiary = TechNavy,
    background = TechNavy,
    onBackground = CrispWhite,
    surface = TechSlateDark,
    onSurface = CrispWhite,
    surfaceVariant = TechCardDark,
    onSurfaceVariant = MutedText,
    error = ErrorCoral,
    onError = CrispWhite,
    outline = Color(0xFF334155)
)

private val MisionShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MisionDigitalTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MisionColorScheme,
        typography = Typography,
        shapes = MisionShapes,
        content = content
    )
}
