package com.diksoochi.compass.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.diksoochi.compass.ui.theme.AntiqueGold
import com.diksoochi.compass.ui.theme.ForestGreen
import com.diksoochi.compass.ui.theme.MutedSage
import com.diksoochi.compass.ui.theme.WarmIvory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Line drawings for the help screen, all drawn on a 100 x 100 grid over a green disc. */
enum class Picture { HOLD_FLAT, TURN, NEEDLE, NO_MAGNETS, OUTDOORS, FIGURE_EIGHT }

private val PaleGold = Color(0xFFE9D3A0)
private val DeepGreen = Color(0xFF0C2D25)
private val Coral = Color(0xFFF0A48C)

@Composable
fun Illustration(picture: Picture, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawCircle(ForestGreen)
        drawCircle(AntiqueGold, radius = size.minDimension / 2f * 0.97f, style = Stroke(size.minDimension * 0.015f))
        val unit = size.minDimension / 100f
        withTransform({ scale(unit, unit, Offset.Zero) }) {
            when (picture) {
                Picture.HOLD_FLAT -> drawFlatPhone()
                Picture.TURN -> drawTurningPerson()
                Picture.NEEDLE -> drawNorthNeedle()
                Picture.NO_MAGNETS -> drawNoMagnets()
                Picture.OUTDOORS -> drawOutdoors()
                Picture.FIGURE_EIGHT -> drawFigureEightStill()
            }
        }
    }
}

private fun line(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

/** A phone seen lying flat, resting on an open palm. */
private fun DrawScope.drawFlatPhone() {
    val body = Path().apply {
        moveTo(36f, 30f); lineTo(64f, 30f); lineTo(76f, 58f); lineTo(24f, 58f); close()
    }
    val edge = Path().apply {
        moveTo(24f, 58f); lineTo(76f, 58f); lineTo(76f, 62f); lineTo(24f, 62f); close()
    }
    drawPath(edge, MutedSage, style = line(3f))
    drawPath(edge, MutedSage)
    drawPath(body, WarmIvory, style = line(4f))
    drawPath(body, WarmIvory)
    drawOval(ForestGreen, Offset(35f, 35f), Size(30f, 18f))
    val needle = Path().apply { moveTo(50f, 36.5f); lineTo(53f, 44f); lineTo(47f, 44f); close() }
    drawPath(needle, PaleGold)
    // Palm
    val palm = Path().apply {
        moveTo(17f, 63f)
        cubicTo(24f, 80f, 40f, 82f, 52f, 81f)
        cubicTo(66f, 80f, 77f, 76f, 83f, 63f)
    }
    drawPath(palm, PaleGold, style = line(3.5f))
}

/** Head and shoulders from above, with an arrow going round. */
private fun DrawScope.drawTurningPerson() {
    drawOval(MutedSage, Offset(31f, 43f), Size(38f, 18f))
    drawCircle(WarmIvory, 9f, Offset(50f, 51f))
    val nose = Path().apply { moveTo(50f, 37.5f); lineTo(54f, 43f); lineTo(46f, 43f); close() }
    drawPath(nose, WarmIvory)
    drawArc(
        PaleGold, startAngle = -60f, sweepAngle = 285f, useCenter = false,
        topLeft = Offset(20f, 22f), size = Size(60f, 60f), style = line(4f),
    )
    // Arrow head at the end of the sweep (225°)
    rotate(225f, Offset(50f, 52f)) {
        val head = Path().apply { moveTo(80f, 62f); lineTo(73f, 50f); lineTo(87f, 50f); close() }
        drawPath(head, PaleGold)
    }
}

private fun DrawScope.drawNorthNeedle() {
    val center = Offset(50f, 52f)
    drawCircle(WarmIvory.copy(alpha = 0.7f), 30f, center, style = line(2f))
    for (i in 0 until 12) rotate(i * 30f, center) {
        drawLine(WarmIvory, Offset(50f, 25f), Offset(50f, 28.5f), 1.6f, StrokeCap.Round)
    }
    fun facet(side: Float, tipY: Float) = Path().apply {
        moveTo(50f, tipY); lineTo(50f + side * 7f, 52f); lineTo(50f, 52f); close()
    }
    drawPath(facet(-1f, 76f), WarmIvory)
    drawPath(facet(1f, 76f), MutedSage)
    drawPath(facet(-1f, 28f), PaleGold)
    drawPath(facet(1f, 28f), AntiqueGold)
    drawCircle(DeepGreen, 3f, center)
    val pointer = Path().apply { moveTo(50f, 21f); lineTo(45f, 13f); lineTo(55f, 13f); close() }
    drawPath(pointer, PaleGold)
}

private fun DrawScope.drawNoMagnets() {
    rotate(35f, Offset(50f, 50f)) {
        val arch = Path().apply {
            moveTo(37f, 40f); lineTo(37f, 53f)
            cubicTo(37f, 71f, 63f, 71f, 63f, 53f)
            lineTo(63f, 40f)
        }
        drawPath(arch, AntiqueGold, style = Stroke(11f))
        drawLine(WarmIvory, Offset(37f, 31f), Offset(37f, 41f), 11f)
        drawLine(WarmIvory, Offset(63f, 31f), Offset(63f, 41f), 11f)
    }
    drawCircle(Coral, 34f, Offset(50f, 50f), style = Stroke(5f))
    drawLine(Coral, Offset(26f, 26f), Offset(74f, 74f), 5f)
}

private fun DrawScope.drawOutdoors() {
    val sun = Offset(66f, 32f)
    drawCircle(PaleGold, 8f, sun)
    for (i in 0 until 8) rotate(i * 45f, sun) {
        drawLine(PaleGold, Offset(66f, 20f), Offset(66f, 16.5f), 2.4f, StrokeCap.Round)
    }
    val hill = Path().apply {
        moveTo(12f, 72f)
        cubicTo(32f, 60f, 60f, 60f, 88f, 72f)
        cubicTo(80f, 84f, 64f, 93f, 50f, 93f)
        cubicTo(36f, 93f, 20f, 84f, 12f, 72f)
        close()
    }
    drawPath(hill, MutedSage)
    // Coconut palm, a familiar sight in any Telugu village
    val trunk = Path().apply { moveTo(38f, 68f); cubicTo(36f, 58f, 37f, 48f, 40f, 40f) }
    drawPath(trunk, WarmIvory, style = line(3.4f))
    val crown = Offset(40f, 40f)
    listOf(-165f, -130f, -90f, -45f, -10f, 25f, 155f).forEach { angle ->
        rotate(angle, crown) {
            val frond = Path().apply { moveTo(40f, 40f); quadraticTo(49f, 34f, 57f, 41f) }
            drawPath(frond, WarmIvory, style = line(2.8f))
        }
    }
}

private fun DrawScope.drawFigureEightStill() {
    drawPath(figureEightPath(Offset(50f, 50f), 17f, 32f), PaleGold, style = line(3.4f))
    rotate(24f, Offset(66f, 34f)) { drawPhone(Offset(66f, 34f), 15f) }
}

/** A point on a lemniscate standing upright, a round "8"; [t] runs once round for 0..1. */
private fun figureEightPoint(t: Float, center: Offset, halfWidth: Float, halfHeight: Float): Offset {
    val angle = t * 2f * PI.toFloat()
    val s = sin(angle)
    val c = cos(angle)
    val scale = 1f / (1f + s * s)
    // The factor makes halfWidth the true half width: s * c * scale peaks at 1 / (2 * sqrt(2)).
    return Offset(
        center.x + halfWidth * 2f * sqrt(2f) * s * c * scale,
        center.y - halfHeight * c * scale,
    )
}

private fun figureEightPath(center: Offset, halfWidth: Float, halfHeight: Float) = Path().apply {
    val steps = 96
    for (i in 0..steps) {
        val point = figureEightPoint(i / steps.toFloat(), center, halfWidth, halfHeight)
        if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
    }
    close()
}

private fun DrawScope.drawPhone(center: Offset, width: Float) {
    val height = width * 1.9f
    val topLeft = Offset(center.x - width / 2f, center.y - height / 2f)
    drawRoundRect(DeepGreen, topLeft, Size(width, height), CornerRadius(width * 0.2f))
    drawRoundRect(WarmIvory, topLeft, Size(width, height), CornerRadius(width * 0.2f), style = Stroke(width * 0.1f))
    drawCircle(AntiqueGold, width * 0.27f, center, style = Stroke(width * 0.07f))
    val needle = Path().apply {
        moveTo(center.x, center.y - width * 0.2f)
        lineTo(center.x + width * 0.09f, center.y + width * 0.08f)
        lineTo(center.x - width * 0.09f, center.y + width * 0.08f)
        close()
    }
    drawPath(needle, PaleGold)
}

/** A phone slowly tracing a figure of eight, exactly the movement the user is asked to make. */
@Composable
fun FigureEightAnimation(modifier: Modifier = Modifier) {
    val progress = rememberInfiniteTransition(label = "figure eight").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 6_000, easing = LinearEasing)),
        label = "progress",
    )
    Canvas(modifier) {
        val phoneWidth = size.height * 0.16f
        val halfHeight = size.height * 0.33f
        val halfWidth = minOf(size.width * 0.28f, halfHeight * 0.72f)
        drawPath(
            figureEightPath(center, halfWidth, halfHeight),
            AntiqueGold,
            style = line(size.height * 0.018f),
        )
        val t = progress.value
        val position = figureEightPoint(t, center, halfWidth, halfHeight)
        // Lean into the curve the way a wrist does.
        rotate(26f * cos(4f * PI.toFloat() * t), position) { drawPhone(position, phoneWidth) }
    }
}
