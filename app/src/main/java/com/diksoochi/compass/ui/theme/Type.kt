package com.diksoochi.compass.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.diksoochi.compass.R

// The fonts are bundled because the built-in Telugu font differs between phone makers.
val NotoSansTelugu = FontFamily(
    Font(R.font.noto_sans_telugu_regular, FontWeight.Normal),
    Font(R.font.noto_sans_telugu_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_telugu_bold, FontWeight.Bold),
)

/** Used only for large display words: the direction and the app name. */
val NotoSerifTelugu = FontFamily(Font(R.font.noto_serif_telugu_bold, FontWeight.Bold))

/**
 * Telugu stacks vowel signs above and conjunct consonants below the letter, so it needs taller lines
 * than Latin text. Nothing in this app is set smaller than 16sp.
 */
private fun style(size: Int, lineHeight: Int, weight: FontWeight, family: FontFamily = NotoSansTelugu) =
    TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = 0.sp,
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None,
        ),
    )

internal val DiksoochiTypography = Typography(
    displayLarge = style(52, 72, FontWeight.Bold, NotoSerifTelugu),
    displayMedium = style(42, 60, FontWeight.Bold, NotoSerifTelugu),
    displaySmall = style(34, 50, FontWeight.Bold, NotoSerifTelugu),
    headlineLarge = style(30, 44, FontWeight.Bold, NotoSerifTelugu),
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
