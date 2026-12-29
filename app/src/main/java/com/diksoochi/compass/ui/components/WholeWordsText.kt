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
        // For text, the minimum intrinsic width is the width of its longest word.
        val longestWord = performLayout(constraints, text, size).multiParagraph.minIntrinsicWidth
        if (longestWord <= constraints.maxWidth) return size
        // One pixel is kept back for rounding.
        val fitting = size.toPx() * (constraints.maxWidth - 1) / longestWord
        return maxOf(fitting, SMALLEST.toPx()).toSp()
    }

    private companion object {
        /** No text outside the dial is smaller than this. */
        val SMALLEST = 16.dp
    }
}
