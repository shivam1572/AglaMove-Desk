package com.aglamove.desk.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.aglamove.desk.data.ThemeMode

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
val SoftGreen = Color(0xFFEAF7DC)
val MutedText = Color(0xFF5C6B64)
val BorderColor = Color(0xFFE2E8E4)
val DangerRed = Color(0xFFD32F2F)

// Dark theme palette tuned to AglaMove brand
val DarkBg = Color(0xFF0A1411)
val DarkSurface = Color(0xFF12221D)
val DarkSurfaceVariant = Color(0xFF1B312A)
val DarkText = Color(0xFFF4F1EA)
val DarkMuted = Color(0xFFB4C4BC)
val DarkBorder = Color(0xFF28453B)

// Dark-mode semantic tinted containers (high-contrast with light text)
val DarkMint = Color(0xFF19352B)
val DarkRose = Color(0xFF422123)
val DarkAmber = Color(0xFF423219)
val DarkBlue = Color(0xFF1B2E40)
val DarkGreen = Color(0xFF1D3A24)
val DangerRedDark = Color(0xFFFF8A80)

private val AglaMoveLightColorScheme = lightColorScheme(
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

private val AglaMoveDarkColorScheme = darkColorScheme(
    primary = FreshLime,
    onPrimary = ForestGreenDark,
    secondary = SoftPeach,
    onSecondary = ForestGreenDark,
    tertiary = ForestGreen,
    onTertiary = Color.White,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder
)

@Composable
fun isAppDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
fun appMintContainer(): Color = if (isAppDark()) DarkMint else SoftMint

@Composable
fun appAmberContainer(): Color = if (isAppDark()) DarkAmber else SoftAmber

@Composable
fun appRoseContainer(): Color = if (isAppDark()) DarkRose else SoftRose

@Composable
fun appBlueContainer(): Color = if (isAppDark()) DarkBlue else SoftBlue

@Composable
fun appGreenContainer(): Color = if (isAppDark()) DarkGreen else SoftGreen

@Composable
fun appDangerColor(): Color = if (isAppDark()) DangerRedDark else DangerRed

@Composable
fun AglaMoveDeskTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.AUTO -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (useDark) AglaMoveDarkColorScheme else AglaMoveLightColorScheme,
        content = content
    )
}
