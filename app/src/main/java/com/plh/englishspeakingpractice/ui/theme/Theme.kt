package com.plh.englishspeakingpractice.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF163A5F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCECF8),
    onPrimaryContainer = Color(0xFF0D2238),
    secondary = Color(0xFFE19A62),
    onSecondary = Color(0xFF38200B),
    secondaryContainer = Color(0xFFF8E3D2),
    onSecondaryContainer = Color(0xFF38200B),
    tertiary = Color(0xFF3E7C74),
    background = Color(0xFFF4F0E8),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8EEF3),
    onBackground = Color(0xFF10243A),
    onSurface = Color(0xFF10243A),
    outline = Color(0xFFD5DAD8)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9C5E2),
    onPrimary = Color(0xFF08203A),
    secondary = Color(0xFFF0B687),
    tertiary = Color(0xFF8DD3C9),
    background = Color(0xFF0E1823),
    surface = Color(0xFF132130),
    surfaceVariant = Color(0xFF1C2B3B),
    onBackground = Color(0xFFF2F5F7),
    onSurface = Color(0xFFF2F5F7)
)

@Composable
fun EnglishSpeakingPracticeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
