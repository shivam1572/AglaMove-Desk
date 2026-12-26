package com.aglamove.desk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ForestGreen = Color(0xFF0E3B2E)
val ForestGreenDark = Color(0xFF08271E)
val WarmCream = Color(0xFFFDFBF6)
val SoftPeach = Color(0xFFF4A261)
val FreshLime = Color(0xFFC8E695)
val CardSurface = Color(0xFFFFFFFF)
val SoftMint = Color(0xFFEBF3EE)
val SoftRose = Color(0xFFFDECEC)
val SoftAmber = Color(0xFFFFF4E5)
val SoftBlue = Color(0xFFEDF2FA)
val MutedText = Color(0xFF5C6B64)
val BorderColor = Color(0xFFE2E8E4)
val DangerRed = Color(0xFFC62828)

private val AglaMoveColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    secondary = SoftPeach,
    onSecondary = ForestGreenDark,
    tertiary = FreshLime,
    onTertiary = ForestGreenDark,
    background = WarmCream,
    onBackground = ForestGreenDark,
    surface = CardSurface,
    onSurface = ForestGreenDark,
    surfaceVariant = SoftMint,
    onSurfaceVariant = MutedText,
    outline = BorderColor
)

@Composable
fun AglaMoveDeskTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AglaMoveColorScheme,
        content = content
    )
}
