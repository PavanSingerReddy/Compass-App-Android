package com.diksoochi.compass.ui.language

import android.content.res.Configuration
import android.content.res.Resources
import android.view.ContextThemeWrapper
import android.view.View
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.LayoutDirection
import com.diksoochi.compass.data.AppLanguage
import com.diksoochi.compass.data.Edition
import java.util.Locale

/** The language the surrounding content is shown in. */
val LocalAppLanguage = staticCompositionLocalOf { Edition.defaultLanguage }

private val LocalCompanionResources = staticCompositionLocalOf<Resources> {
    error("companionStringResource needs ProvideAppLanguage")
}

/**
 * Shows [content] in the language chosen inside the app, whatever language the phone is set to.
 *
 * Many people keep their phone in English although they read their own language more easily, so
 * following the phone would hide that language from exactly the people the app is for. The phone's
 * own setting is never touched. The screen also reads from right to left if this language does,
 * and only then. The wrapper keeps the activity as its base context, which back
 * handling and other lookups through LocalContext rely on.
 */
@Composable
fun ProvideAppLanguage(language: AppLanguage, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val localizedConfiguration = remember(configuration, language) { configuration.inLanguage(language) }
    val localizedContext = remember(context, localizedConfiguration) {
        ContextThemeWrapper(context, context.theme).apply {
            applyOverrideConfiguration(localizedConfiguration)
        }
    }
    val companionResources = remember(context, configuration, language) {
        context.createConfigurationContext(configuration.inLanguage(language.companion)).resources
    }
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfiguration,
        LocalLayoutDirection provides localizedConfiguration.readingDirection,
        LocalCompanionResources provides companionResources,
        content = content,
    )
}

/** Like `stringResource`, but in [AppLanguage.companion]. Style it with [inLanguage]. */
@Composable
@ReadOnlyComposable
fun companionStringResource(@StringRes id: Int): String = LocalCompanionResources.current.getString(id)

/** [value] in the digits its readers expect: 45 in Telugu, ४५ in Marathi. */
fun AppLanguage.formatNumber(value: Int): String = String.format(numberLocale, "%d", value)

/** Like `pluralStringResource` with arguments, but the numbers have the digits of [formatNumber]. */
@Composable
@ReadOnlyComposable
fun pluralNumberResource(@PluralsRes id: Int, count: Int, vararg arguments: Any): String =
    String.format(LocalAppLanguage.current.numberLocale, pluralStringResource(id, count), *arguments)

/**
 * A language whose tag names a script always gets the digits 0 to 9. An Android that does not know the language in
 * this script would write the digits of its usual one: Arabic digits in Sindhi, although the text is in Devanagari.
 * The wish must not be part of [AppLanguage.tag], because Android 8 would not find the texts any more.
 */
private val AppLanguage.numberLocale: Locale
    get() {
        val locale = Locale.forLanguageTag(tag)
        if (locale.script.isEmpty()) return locale
        return Locale.Builder().setLocale(locale).setUnicodeLocaleKeyword("nu", "latn").build()
    }

private val Configuration.readingDirection: LayoutDirection
    get() = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) LayoutDirection.Rtl else LayoutDirection.Ltr

/** Setting the locale also sets the direction it is read in. */
private fun Configuration.inLanguage(language: AppLanguage) =
    Configuration(this).apply { setLocale(Locale.forLanguageTag(language.tag)) }
