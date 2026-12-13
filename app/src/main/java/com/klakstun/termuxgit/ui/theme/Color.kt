package com.klakstun.termuxgit.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** 报错框颜色：写死的柔和浅红，不跟随主题，不刺眼。 */
val SoftErrorBg = Color(0xFFFDECEA)
val SoftErrorText = Color(0xFF8B3A3A)

/** API 26–30 没有动态取色，使用这套固定配色。 */
val LightColors = lightColorScheme(
    primary = Color(0xFF3F5F90),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E2FF),
    onPrimaryContainer = Color(0xFF001B3D),
    secondary = Color(0xFF565E71),
    surface = Color(0xFFFAF9FD),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE1E2EC),
    onSurfaceVariant = Color(0xFF44474F),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = Color(0xFF8B3A3A),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFFAAC7FF),
    onPrimary = Color(0xFF0A305F),
    primaryContainer = Color(0xFF274777),
    onPrimaryContainer = Color(0xFFD6E2FF),
    secondary = Color(0xFFBEC6DC),
    surface = Color(0xFF1A1C1E),
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = Color(0xFF44474F),
    onSurfaceVariant = Color(0xFFC4C6D0),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF4A2624),
    onErrorContainer = Color(0xFFFFDAD6),
)
