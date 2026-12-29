package com.diksoochi.compass.ui.theme

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.diksoochi.compass.data.AppLanguage
import com.diksoochi.compass.data.ThemeMode
import java.util.Locale

@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun DiksoochiTheme(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDialColors provides if (dark) DarkDial else LightDial) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = DiksoochiTypography,
            content = content,
        )
    }
}

/**
 * Shows [content] in the language chosen inside the app, whatever language the phone is set to.
 *
 * Many Telugu speakers keep their phone in English, so following the phone would hide the Telugu
 * text from exactly the people it is for. The wrapper keeps the activity as its base context, which
 * back handling and other lookups through LocalContext rely on.
 */
@Composable
fun ProvideAppLanguage(language: AppLanguage, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val localizedConfiguration = remember(configuration, language) {
        Configuration(configuration).apply { setLocale(Locale.forLanguageTag(language.tag)) }
    }
    val localizedContext = remember(context, localizedConfiguration) {
        ContextThemeWrapper(context, context.theme).apply {
            applyOverrideConfiguration(localizedConfiguration)
        }
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfiguration,
        content = content,
    )
}
