package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SholawatColors(
    val isDark: Boolean,
    val appBackground: Color,
    val chromeBackground: Color,
    val deskMatBackground: Color,
    val deskGlow: Color,
    val chromeBorder: Color,
    val controlBorder: Color,
    val controlBackground: Color,
    val controlActiveBackground: Color,
    val segmentBackground: Color,
    val segmentBorder: Color,
    val paperSurface: Color,
    val paperBackside: Color,
    val stackLayer1: Color,
    val stackLayer2: Color,
    val stackLayer3: Color,
    val stackBorder: Color,
    val accentColor: Color,
    val primaryActionBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val drawerActiveBackground: Color,
)

private val LightSholawatColors = SholawatColors(
    isDark = false,
    appBackground = LightAppBg,
    chromeBackground = LightChromeBg,
    deskMatBackground = LightDeskMatBg,
    deskGlow = LightDeskGlow,
    chromeBorder = LightBorder,
    controlBorder = LightControlBorder,
    controlBackground = LightControlBg,
    controlActiveBackground = LightControlHoverBg,
    segmentBackground = LightSegmentBg,
    segmentBorder = LightSegmentBorder,
    paperSurface = LightPaperSurface,
    paperBackside = LightPaperBackside,
    stackLayer1 = LightStackLayer1,
    stackLayer2 = LightStackLayer2,
    stackLayer3 = LightStackLayer3,
    stackBorder = LightStackBorder,
    accentColor = LightPrimaryIndigo,
    primaryActionBackground = LightPrimaryIndigo,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    drawerActiveBackground = LightDrawerActiveBg,
)

private val DarkSholawatColors = SholawatColors(
    isDark = true,
    appBackground = DarkAppBg,
    chromeBackground = DarkChromeBg,
    deskMatBackground = DarkDeskMatBg,
    deskGlow = DarkDeskGlow,
    chromeBorder = DarkBorder,
    controlBorder = DarkControlBorder,
    controlBackground = DarkControlBg,
    controlActiveBackground = DarkControlHoverBg,
    segmentBackground = DarkSegmentBg,
    segmentBorder = DarkSegmentBorder,
    paperSurface = DarkPaperSurface,
    paperBackside = DarkPaperBackside,
    stackLayer1 = DarkStackLayer1,
    stackLayer2 = DarkStackLayer2,
    stackLayer3 = DarkStackLayer3,
    stackBorder = DarkStackBorder,
    accentColor = DarkPrimaryBlue,
    primaryActionBackground = DarkPrimaryButton,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textMuted = DarkTextMuted,
    drawerActiveBackground = DarkDrawerActiveBg,
)

val LocalSholawatColors = staticCompositionLocalOf { LightSholawatColors }

private val LightM3Scheme = lightColorScheme(
    primary = LightPrimaryIndigo,
    onPrimary = Color.White,
    background = LightAppBg,
    onBackground = LightTextPrimary,
    surface = LightChromeBg,
    onSurface = LightTextPrimary,
    surfaceVariant = LightControlBg,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
)

private val DarkM3Scheme = darkColorScheme(
    primary = DarkPrimaryBlue,
    onPrimary = DarkAppBg,
    background = DarkAppBg,
    onBackground = DarkTextPrimary,
    surface = DarkChromeBg,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkControlBg,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
)

@Composable
fun SholawatKsmTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkSholawatColors else LightSholawatColors
    val m3Scheme = if (darkTheme) DarkM3Scheme else LightM3Scheme

    CompositionLocalProvider(LocalSholawatColors provides palette) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = SholawatTypography,
            content = content,
        )
    }
}
