package com.diksoochi.compass.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.diksoochi.compass.R
import com.diksoochi.compass.data.AppLanguage
import com.diksoochi.compass.ui.language.fonts
import com.diksoochi.compass.ui.language.localeList

/**
 * How one script is set. Fonts are bundled because the built-in Indian fonts differ between phone
 * makers.
 *
 * @property text for everything that is read.
 * @property display only for large words: the direction, the app name and screen titles.
 * @property lineHeightScale for scripts that need taller or shorter lines than Telugu.
 * @property displayLineStyle how large words sit in their line. The default suits fonts that fit into
 *   the line heights below; [CompactLines] is for fonts that reserve more room than that.
 */
@Immutable
class ScriptFonts(
    val text: FontFamily,
    val display: FontFamily,
    val lineHeightScale: Float = 1f,
    val displayLineStyle: LineHeightStyle = CenteredLines,
)

private val CenteredLines = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

/**
 * Keeps to the line height although the font asks for more, and takes the difference from the empty
 * space below the letters. Only tight mode together with trimming does this.
 */
internal val CompactLines = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Bottom,
    trim = LineHeightStyle.Trim.Both,
    mode = LineHeightStyle.Mode.Tight,
)

val TeluguFonts = ScriptFonts(
    text = FontFamily(
        Font(R.font.noto_sans_telugu_regular, FontWeight.Normal),
        Font(R.font.noto_sans_telugu_semibold, FontWeight.SemiBold),
        Font(R.font.noto_sans_telugu_bold, FontWeight.Bold),
    ),
    display = FontFamily(Font(R.font.noto_serif_telugu_bold, FontWeight.Bold)),
)

/** Hindi, and any other language written in Devanagari. */
val DevanagariFonts = ScriptFonts(
    text = FontFamily(
        Font(R.font.noto_sans_devanagari_regular, FontWeight.Normal),
        Font(R.font.noto_sans_devanagari_semibold, FontWeight.SemiBold),
        Font(R.font.noto_sans_devanagari_bold, FontWeight.Bold),
    ),
    display = FontFamily(Font(R.font.noto_serif_devanagari_bold, FontWeight.Bold)),
    displayLineStyle = CompactLines,
)

/**
 * The type scale, the same in every language. Indian scripts stack vowel signs above and conjunct
 * consonants below the letter, so they need taller lines than Latin text. Nothing in this app is set
 * smaller than 16sp.
 */
internal fun typographyFor(language: AppLanguage): Typography {
    val fonts = language.fonts

    fun style(size: Int, lineHeight: Int, weight: FontWeight, family: FontFamily = fonts.text) =
        TextStyle(
            fontFamily = family,
            fontWeight = weight,
            fontSize = size.sp,
            lineHeight = (lineHeight * fonts.lineHeightScale).sp,
            letterSpacing = 0.sp,
            localeList = language.localeList,
            lineHeightStyle = if (family === fonts.display) fonts.displayLineStyle else CenteredLines,
        )

    return Typography(
        displayLarge = style(52, 72, FontWeight.Bold, fonts.display),
        displayMedium = style(42, 60, FontWeight.Bold, fonts.display),
        displaySmall = style(34, 50, FontWeight.Bold, fonts.display),
        headlineLarge = style(30, 44, FontWeight.Bold, fonts.display),
        headlineMedium = style(26, 38, FontWeight.Bold),
        headlineSmall = style(24, 36, FontWeight.Bold),
        titleLarge = style(22, 32, FontWeight.Bold),
        titleMedium = style(20, 30, FontWeight.SemiBold),
        titleSmall = style(18, 28, FontWeight.SemiBold),
        bodyLarge = style(19, 30, FontWeight.Normal),
        bodyMedium = style(18, 28, FontWeight.Normal),
        bodySmall = style(16, 25, FontWeight.Normal),
        labelLarge = style(18, 26, FontWeight.SemiBold),
        labelMedium = style(16, 24, FontWeight.SemiBold),
        labelSmall = style(16, 24, FontWeight.Normal),
    )
}
