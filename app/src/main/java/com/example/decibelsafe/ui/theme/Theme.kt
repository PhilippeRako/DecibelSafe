package com.example.decibelsafe.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = TealDark,
    onPrimary = BlueNight,
    secondary = BlueNightDark,
    background = BackgroundDark,
    surface = BackgroundDark,
    error = AlertRed
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealLight,
    onPrimaryContainer = BlueNight,
    secondary = BlueNight,
    onSecondary = Color.White,
    surfaceVariant = BlueLight,
    background = BackgroundLight,
    surface = Color.White,
    onBackground = BlueNight,
    onSurface = BlueNight,
    error = AlertRed
)

@Composable
fun DecibelSafeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Les mêmes couleurs sont utilisées sur tous les téléphones pour garder l'identité de l'app.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
