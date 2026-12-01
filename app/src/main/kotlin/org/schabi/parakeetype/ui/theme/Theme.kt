package org.schabi.parakeetype.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.os.Build

/**
 * Material You colour scheme derived from the system (wallpaper) palette, following the system
 * dark/light mode. Dynamic colour is API 31+; on older platforms a static fallback palette is
 * used. Shared by the keyboard, the companion app and the voice-input sheet so all three look
 * the same.
 */
private val FallbackLightColors = lightColorScheme(
    primary = Color(0xFF3F5D8C),
    secondary = Color(0xFF54626F),
    tertiary = Color(0xFF6B5778),
)

private val FallbackDarkColors = darkColorScheme(
    primary = Color(0xFFA9C4F5),
    secondary = Color(0xFFBCC8D6),
    tertiary = Color(0xFFD6BDE3),
)

@Composable
private fun systemColorScheme(): ColorScheme {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (dark) FallbackDarkColors else FallbackLightColors
    }
}

@Composable
fun ParakeetypeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = systemColorScheme(),
        typography = Typography,
        content = content
    )
}

/**
 * Theme wrapper for the keyboard UI: the same system colours as [ParakeetypeTheme].
 *
 * Also provides [LocalContentColor]: the keyboard is drawn on a plain background, not a
 * [Surface], so nothing else sets it and it would stay at its default (black). Ripples and
 * [IconButton] colours derive from it, which made every ripple black and therefore
 * invisible on the dark keyboard.
 */
@Composable
fun ParakeetypeKeyboardTheme(content: @Composable () -> Unit) {
    val colorScheme = systemColorScheme()
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground, content = content)
    }
}
