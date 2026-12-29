package com.diksoochi.compass.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.diksoochi.compass.data.ThemeMode
import com.diksoochi.compass.ui.language.LocalAppLanguage

@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun DiksoochiTheme(dark: Boolean, content: @Composable () -> Unit) {
    val language = LocalAppLanguage.current
    CompositionLocalProvider(LocalDialColors provides if (dark) DarkDial else LightDial) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = remember(language) { typographyFor(language) },
            content = content,
        )
    }
}
