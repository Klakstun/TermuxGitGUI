package com.example.termuxgit.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** API 26–30 没有动态取色，使用这套固定配色。 */
val LightFallback = lightColorScheme(
    primary = Color(0xFF3F5F90),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF001B3E),
    secondary = Color(0xFF565F71),
    tertiary = Color(0xFF705575),
    background = Color(0xFFFDFBFF),
    surface = Color(0xFFFDFBFF),
    error = Color(0xFFBA1A1A),
)

val DarkFallback = darkColorScheme(
    primary = Color(0xFFA9C7FF),
    onPrimary = Color(0xFF05305F),
    primaryContainer = Color(0xFF254777),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = Color(0xFFBEC6DC),
    tertiary = Color(0xFFDDBCE0),
    background = Color(0xFF1A1B1F),
    surface = Color(0xFF1A1B1F),
    error = Color(0xFFFFB4AB),
)
