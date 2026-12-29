package com.diksoochi.compass.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A slight give under the finger, so a press is felt to have registered. */
@Composable
fun Modifier.pressScale(interactionSource: InteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(if (pressed) 0.97f else 1f, tween(120), label = "press")
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

enum class ButtonEmphasis { FILLED, OUTLINED }

/** The app's one button shape: always an icon together with a word, and never below 56dp tall. */
@Composable
fun IconTextButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasis: ButtonEmphasis = ButtonEmphasis.FILLED,
    minHeight: Dp = 64.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val filled = emphasis == ButtonEmphasis.FILLED
    Surface(
        onClick = onClick,
        modifier = modifier
            .pressScale(interactionSource)
            .heightIn(min = minHeight),
        shape = RoundedCornerShape(20.dp),
        color = if (filled) colors.primary else Color.Transparent,
        contentColor = if (filled) colors.onPrimary else colors.onBackground,
        border = if (filled) null else BorderStroke(1.5.dp, colors.outline),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
            Text(
                text = text,
                style = textStyle,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

/**
 * Puts buttons side by side when every word fits on a line, and stacks them at full width when it
 * does not. Long Telugu words must never be broken in the middle, however large the system font is.
 */
@Composable
fun ButtonGroup(modifier: Modifier = Modifier, spacing: Dp = 12.dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { buttons, constraints ->
        val gap = spacing.roundToPx()
        val width = constraints.maxWidth
        // For text, the minimum intrinsic width is the width of its longest word.
        val minimums = buttons.map { it.minIntrinsicWidth(Constraints.Infinity) }
        val spare = width - minimums.sum() - gap * (buttons.size - 1)

        if (buttons.size > 1 && spare >= 0) {
            val widths = minimums.map { it + spare / buttons.size }
            val height = buttons.indices.maxOf { buttons[it].maxIntrinsicHeight(widths[it]) }
            val placeables = buttons.mapIndexed { i, button ->
                button.measure(Constraints.fixed(widths[i], height))
            }
            layout(width, height) {
                var x = 0
                placeables.forEach { it.placeRelative(x, 0); x += it.width + gap }
            }
        } else {
            val placeables = buttons.map {
                it.measure(Constraints(minWidth = width, maxWidth = width))
            }
            layout(width, placeables.sumOf { it.height } + gap * (placeables.size - 1).coerceAtLeast(0)) {
                var y = 0
                placeables.forEach { it.placeRelative(0, y); y += it.height + gap }
            }
        }
    }
}
