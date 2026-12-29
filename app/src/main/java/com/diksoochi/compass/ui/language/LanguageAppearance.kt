package com.diksoochi.compass.ui.language

import androidx.annotation.StringRes
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import com.diksoochi.compass.R
import com.diksoochi.compass.data.AppLanguage
import com.diksoochi.compass.data.Edition
import com.diksoochi.compass.ui.theme.DevanagariFonts
import com.diksoochi.compass.ui.theme.ScriptFonts
import com.diksoochi.compass.ui.theme.TeluguFonts

/** The language's name for itself. */
@get:StringRes
val AppLanguage.nameRes: Int
    get() = when (this) {
        AppLanguage.TELUGU -> R.string.language_telugu
        AppLanguage.HINDI -> R.string.language_hindi
        AppLanguage.ENGLISH -> R.string.language_english
    }

val AppLanguage.fonts: ScriptFonts
    get() = when (this) {
        AppLanguage.TELUGU -> TeluguFonts
        AppLanguage.HINDI -> DevanagariFonts
        // Every bundled font also has Latin letters, and the app name stays in the edition's script.
        AppLanguage.ENGLISH -> Edition.defaultLanguage.fonts
    }

/** Tells the font which language it is drawing: Marathi and Hindi, for example, shape letters differently. */
val AppLanguage.localeList: LocaleList
    get() = LocaleList(tag)

/** This style for a few words in [language], when the rest of the screen is in another one. */
fun TextStyle.inLanguage(language: AppLanguage): TextStyle =
    copy(fontFamily = language.fonts.text, localeList = language.localeList)
