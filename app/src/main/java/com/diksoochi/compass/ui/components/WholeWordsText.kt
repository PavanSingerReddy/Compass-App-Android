package com.diksoochi.compass.ui.components

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/**
 * Text for headings, labels and short messages. Some languages have words so long that one alone is
 * wider than its place when the system font is large. The text then shrinks until that word fits,
 * because a word broken in the middle is harder to read than a slightly smaller one.
 */
@Composable
fun WholeWordsText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        autoSize = WholeWords(style.fontSize),
        textAlign = textAlign,
        style = style,
    )
}

private data class WholeWords(private val size: TextUnit) : TextAutoSize {

    override fun TextAutoSizeLayoutScope.getFontSize(constraints: Constraints, text: AnnotatedString): TextUnit {
        if (!constraints.hasBoundedWidth) return size
        var fitting = size
        // More than one round may be needed: letters are placed on whole pixels, so the width of a word
        // does not follow the font size exactly.
        while (true) {
            // For text, the minimum intrinsic width is the width of its longest word.
            val longestWord = performLayout(constraints, text, fitting).multiParagraph.minIntrinsicWidth
            if (longestWord <= constraints.maxWidth) return fitting
            val smaller = fitting.toPx() * minOf(constraints.maxWidth / longestWord, SMALLEST_STEP)
            if (smaller <= SMALLEST.toPx()) return SMALLEST.toSp()
            fitting = smaller.toSp()
        }
    }

    private companion object {
        /** No text outside the dial is smaller than this. */
        val SMALLEST = 16.dp
        const val SMALLEST_STEP = 0.98f
    }
}
