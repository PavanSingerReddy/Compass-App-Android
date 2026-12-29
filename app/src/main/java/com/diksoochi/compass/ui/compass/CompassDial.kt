package com.diksoochi.compass.ui.compass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diksoochi.compass.ui.theme.DialColors
import com.diksoochi.compass.ui.theme.LocalDialColors
import kotlin.math.cos
import kotlin.math.sin

/** Marks every 30 degrees; the four with a direction's name are printed as that name. */
internal val DIAL_NUMBERS = 0 until 360 step 30

/**
 * Words and numbers printed on the dial, in the app's language.
 *
 * @property numbers one for each of [DIAL_NUMBERS].
 */
@Immutable
data class DialLabels(
    val north: String,
    val east: String,
    val south: String,
    val west: String,
    val numbers: List<String>,
    val degreesUnit: String,
)

/**
 * The compass instrument.
 *
 * The card turns so that the direction the user faces is always under the fixed pointer at the top,
 * and the gold half of the needle always points to north. It is built from separate layers so that a
 * moving frame only re-rotates one cached layer and repositions a dozen pre-measured words.
 *
 * All sizes are fractions of the dial radius, so it looks the same on every screen.
 *
 * @param heading unwrapped heading in degrees; read only while drawing.
 * @param degrees whole degrees for the centre in the language's digits, or null without a reading.
 */
@Composable
fun CompassDial(
    heading: State<Float>,
    degrees: String?,
    labels: DialLabels,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalDialColors.current
    val textMeasurer = rememberTextMeasurer(cacheSize = 32)
    val baseStyle = MaterialTheme.typography.labelLarge.let {
        TextStyle(fontFamily = it.fontFamily, localeList = it.localeList)
    }
    // Without a real reading there is no needle at all, so the dial never suggests a direction.
    val needleAlpha by animateFloatAsState(
        targetValue = if (degrees != null) 1f else 0f,
        animationSpec = tween(400),
        label = "needle",
    )

    Box(
        modifier
            .aspectRatio(1f)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        // Space around the circle for the pointer and the shadow.
        Box(Modifier.fillMaxSize().padding(DIAL_MARGIN)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .shadow(18.dp, CircleShape, ambientColor = colors.shadow, spotColor = colors.shadow)
                    .drawWithCache {
                        val face = Brush.radialGradient(listOf(colors.faceCenter, colors.faceEdge))
                        onDrawBehind { drawFace(colors, face) }
                    },
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = -heading.value }
                    .drawWithCache {
                        val petal = lotusPetal(size)
                        val needle = NeedlePaths(size)
                        onDrawBehind {
                            drawLotus(petal, colors)
                            drawTicks(colors)
                            if (needleAlpha > 0f) drawNeedle(needle, colors, needleAlpha)
                        }
                    },
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val marks = dialMarks(textMeasurer, baseStyle, labels, colors, size.minDimension / 2f, this)
                        onDrawBehind { drawMarks(marks, heading.value) }
                    },
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val radius = size.minDimension / 2f
                        val number = textMeasurer.measureAt(
                            text = degrees?.let { "$it°" } ?: "–",
                            baseStyle = baseStyle,
                            sizePx = radius * 0.192f,
                            weight = FontWeight.Bold,
                            color = colors.hubText,
                            density = this,
                        )
                        val unit = textMeasurer.measureAt(
                            text = labels.degreesUnit,
                            baseStyle = baseStyle,
                            sizePx = radius * 0.085f,
                            weight = FontWeight.SemiBold,
                            color = colors.hubText,
                            density = this,
                        )
                        onDrawBehind { drawHub(colors, number, unit) }
                    },
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .drawWithCache {
                    val pointer = pointerPath(size, DIAL_MARGIN.toPx())
                    onDrawBehind { drawPointer(pointer, colors) }
                },
        )
    }
}

private val DIAL_MARGIN = 12.dp

// Radii as fractions of the dial radius, from the rim inwards.
private const val BEZEL_INNER = 0.968f
private const val TICK_OUTER = 0.945f
private const val TICK_MAJOR_INNER = 0.888f
private const val TICK_MEDIUM_INNER = 0.905f
private const val TICK_MINOR_INNER = 0.922f
private const val NUMBER_RADIUS = 0.775f
private const val LABEL_RADIUS = 0.690f
/** Widest north or south; it has to clear the ticks on one side and the needle on the other. */
private const val LABEL_MAX_WIDTH = 0.345f
/** Widest east or west. Only the hub is beside them, so a long name may reach further in. */
private const val SIDE_LABEL_MAX_WIDTH = 0.500f
private const val NEEDLE_TIP = 0.510f
private const val HUB_RADIUS = 0.295f

private val DrawScope.radius get() = size.minDimension / 2f

private fun DrawScope.drawFace(colors: DialColors, face: Brush) {
    drawCircle(colors.bezel)
    drawCircle(face, radius * BEZEL_INNER)
    drawCircle(colors.ring, radius * 0.994f, style = Stroke(radius * 0.012f))
    drawCircle(colors.ring.copy(alpha = 0.55f), radius * BEZEL_INNER, style = Stroke(radius * 0.005f))
}

private fun DrawScope.drawTicks(colors: DialColors) {
    for (degree in 0 until 360 step 2) {
        val isMajor = degree % 30 == 0
        val isMedium = degree % 10 == 0
        val isNorth = degree == 0
        val inner = when {
            isMajor -> TICK_MAJOR_INNER
            isMedium -> TICK_MEDIUM_INNER
            else -> TICK_MINOR_INNER
        }
        rotate(degree.toFloat()) {
            drawLine(
                color = when {
                    isNorth -> colors.north
                    isMajor -> colors.tick
                    isMedium -> colors.tick.copy(alpha = 0.75f)
                    else -> colors.tick.copy(alpha = 0.40f)
                },
                start = Offset(center.x, center.y - radius * TICK_OUTER),
                end = Offset(center.x, center.y - radius * inner),
                strokeWidth = radius * when {
                    isNorth -> 0.030f
                    isMajor -> 0.017f
                    isMedium -> 0.009f
                    else -> 0.006f
                },
                cap = StrokeCap.Round,
            )
        }
    }
}

/** One petal of the eight-petalled lotus; its tip marks one of the eight directions. */
private fun lotusPetal(size: Size): Path {
    val r = size.minDimension / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f
    return Path().apply {
        moveTo(cx, cy - r * 0.20f)
        cubicTo(cx - r * 0.17f, cy - r * 0.33f, cx - r * 0.11f, cy - r * 0.42f, cx, cy - r * 0.505f)
        cubicTo(cx + r * 0.11f, cy - r * 0.42f, cx + r * 0.17f, cy - r * 0.33f, cx, cy - r * 0.20f)
        close()
    }
}

private fun DrawScope.drawLotus(petal: Path, colors: DialColors) {
    for (index in 0 until 8) {
        rotate(index * 45f) {
            drawPath(petal, colors.tick.copy(alpha = 0.045f))
            drawPath(petal, colors.ring.copy(alpha = 0.38f), style = Stroke(radius * 0.006f))
        }
    }
}

/** Each half of the needle has a light and a dark face, like a folded strip of metal. */
private class NeedlePaths(size: Size) {
    private val r = size.minDimension / 2f
    private val cx = size.width / 2f
    private val cy = size.height / 2f

    val northLeft = facet(side = -1f, tip = -1f)
    val northRight = facet(side = 1f, tip = -1f)
    val southLeft = facet(side = -1f, tip = 1f)
    val southRight = facet(side = 1f, tip = 1f)

    private fun facet(side: Float, tip: Float) = Path().apply {
        moveTo(cx, cy + tip * r * NEEDLE_TIP)
        lineTo(cx + side * r * 0.150f, cy)
        lineTo(cx, cy)
        close()
    }
}

private fun DrawScope.drawNeedle(needle: NeedlePaths, colors: DialColors, alpha: Float) {
    drawPath(needle.southLeft, colors.tailLight, alpha)
    drawPath(needle.southRight, colors.tailDark, alpha)
    drawPath(needle.northLeft, colors.needleLight, alpha)
    drawPath(needle.northRight, colors.needleDark, alpha)
}

private class DialMark(val degrees: Float, val radiusFraction: Float, val layout: TextLayoutResult)

private fun dialMarks(
    measurer: TextMeasurer,
    baseStyle: TextStyle,
    labels: DialLabels,
    colors: DialColors,
    radius: Float,
    density: Density,
): List<DialMark> {
    val cardinals = listOf(labels.north, labels.east, labels.south, labels.west)
    // All four have the same size, so that the longest fits at every angle, whatever the language.
    val scale = cardinals.withIndex().minOf { (index, name) ->
        val room = radius * if (index % 2 == 0) LABEL_MAX_WIDTH else SIDE_LABEL_MAX_WIDTH
        room / measurer.measureAt(name, baseStyle, radius * 0.13f, FontWeight.Bold, colors.label, density).size.width
    }
    val labelSize = radius * 0.13f * minOf(1f, scale)

    return DIAL_NUMBERS.mapIndexed { index, degree ->
        if (degree % 90 == 0) {
            val color = if (degree == 0) colors.north else colors.label
            val name = measurer.measureAt(
                cardinals[degree / 90], baseStyle, labelSize, FontWeight.Bold, color, density,
            )
            // A wide name keeps the same distance from the rim, so its centre moves inwards.
            val excess = (name.size.width / radius - LABEL_MAX_WIDTH).coerceAtLeast(0f)
            DialMark(degrees = degree.toFloat(), radiusFraction = LABEL_RADIUS - excess / 2f, layout = name)
        } else {
            DialMark(
                degrees = degree.toFloat(),
                radiusFraction = NUMBER_RADIUS,
                layout = measurer.measureAt(
                    labels.numbers[index], baseStyle, radius * 0.082f, FontWeight.SemiBold, colors.number, density,
                ),
            )
        }
    }
}

/** Words travel round the dial but stay upright, so none is ever read upside down. */
private fun DrawScope.drawMarks(marks: List<DialMark>, heading: Float) {
    for (mark in marks) {
        val angle = Math.toRadians((mark.degrees - heading).toDouble())
        val distance = radius * mark.radiusFraction
        val x = center.x + distance * sin(angle).toFloat()
        val y = center.y - distance * cos(angle).toFloat()
        drawText(
            mark.layout,
            topLeft = Offset(x - mark.layout.size.width / 2f, y - mark.layout.size.height / 2f),
        )
    }
}

private fun DrawScope.drawHub(colors: DialColors, number: TextLayoutResult, unit: TextLayoutResult) {
    val hubRadius = radius * HUB_RADIUS
    drawCircle(
        brush = Brush.radialGradient(
            0.80f to Color.Black.copy(alpha = 0.40f),
            1f to Color.Transparent,
            center = center.copy(y = center.y + radius * 0.015f),
            radius = hubRadius * 1.14f,
        ),
        radius = hubRadius * 1.14f,
        center = center.copy(y = center.y + radius * 0.015f),
    )
    drawCircle(colors.hub, hubRadius)
    drawCircle(colors.ring, hubRadius, style = Stroke(radius * 0.014f))

    // The degree sign is ignored when centring, otherwise the digits look pushed away from it.
    val opticalShift = radius * if (layoutDirection == LayoutDirection.Rtl) -0.022f else 0.022f
    drawText(
        number,
        topLeft = Offset(
            center.x - number.size.width / 2f + opticalShift,
            center.y - radius * 0.050f - number.size.height / 2f,
        ),
    )
    drawText(
        unit,
        topLeft = Offset(
            center.x - unit.size.width / 2f,
            center.y + radius * 0.130f - unit.size.height / 2f,
        ),
    )
}

/** The fixed "you are facing this way" pointer, set into the rim at the top. */
private fun pointerPath(size: Size, margin: Float): Path {
    val cx = size.width / 2f
    val r = size.minDimension / 2f - margin
    val halfWidth = r * 0.075f
    val top = margin + r * 0.004f
    return Path().apply {
        moveTo(cx - halfWidth, top)
        lineTo(cx + halfWidth, top)
        lineTo(cx, margin + r * 0.150f)
        close()
    }
}

private fun DrawScope.drawPointer(path: Path, colors: DialColors) {
    val outline = Stroke(width = size.minDimension * 0.014f, join = StrokeJoin.Round)
    drawPath(path, colors.bezel, style = outline)
    drawPath(path, colors.hub)
}

/** Measures text at a size tied to the dial, not to the system font scale. */
private fun TextMeasurer.measureAt(
    text: String,
    baseStyle: TextStyle,
    sizePx: Float,
    weight: FontWeight,
    color: Color,
    density: Density,
): TextLayoutResult {
    val fixedScale = Density(density.density, fontScale = 1f)
    return measure(
        text = text,
        style = baseStyle.copy(
            fontWeight = weight,
            fontSize = (sizePx / density.density).sp,
            color = color,
        ),
        softWrap = false,
        maxLines = 1,
        density = fixedScale,
    )
}
