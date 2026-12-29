package com.diksoochi.compass.core

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/** How far the screen content is rotated from the phone's natural orientation. */
enum class ScreenRotation { NONE, QUARTER, HALF, THREE_QUARTERS }

object HeadingCalculator {

    /**
     * Turns a rotation matrix from Android's SensorManager into the direction the user is facing.
     *
     * The matrix `r` is row-major and maps device axes to world axes, so each *column* is a device
     * axis expressed as (east, north, up): column 0 is the right edge, column 1 the top edge and
     * column 2 points out of the screen.
     *
     * `SensorManager.getOrientation` always uses the top edge. That is right for a phone lying flat
     * but meaningless once the phone is held upright, because the top edge then points at the sky
     * and its compass bearing is just noise. People do hold a phone upright, so as it is raised this
     * blends over to the direction the back of the phone faces, which is where the user is looking.
     * The top edge is used on its own up to 45° so that a sideways roll does not shift the heading.
     *
     * @return heading in `0 <= x < 360`, or null if the matrix holds no usable direction.
     */
    fun headingDegrees(r: FloatArray, screenRotation: ScreenRotation = ScreenRotation.NONE): Float? {
        require(r.size >= 9) { "Expected a 3x3 rotation matrix" }

        // The edge that is currently the top of the *screen*: it is +Y on an unrotated phone.
        val column = when (screenRotation) {
            ScreenRotation.NONE, ScreenRotation.HALF -> 1
            ScreenRotation.QUARTER, ScreenRotation.THREE_QUARTERS -> 0
        }
        val sign = when (screenRotation) {
            ScreenRotation.NONE, ScreenRotation.QUARTER -> 1f
            ScreenRotation.HALF, ScreenRotation.THREE_QUARTERS -> -1f
        }
        val topEast = sign * r[column]
        val topNorth = sign * r[3 + column]
        val topUp = sign * r[6 + column]

        // With the top edge raised the user looks along the back of the phone (-Z). With it lowered
        // the view flips, and the forward direction is out of the screen (+Z).
        val viewSign = if (topUp >= 0f) -1f else 1f
        val viewEast = viewSign * r[2]
        val viewNorth = viewSign * r[5]

        val topLength = hypot(topEast, topNorth)
        val viewLength = hypot(viewEast, viewNorth)
        val viewWeight = smoothStep(SIN_45, SIN_70, abs(topUp))

        var east = 0f
        var north = 0f
        if (topLength > EPSILON) {
            east += (1f - viewWeight) * topEast / topLength
            north += (1f - viewWeight) * topNorth / topLength
        }
        if (viewLength > EPSILON) {
            east += viewWeight * viewEast / viewLength
            north += viewWeight * viewNorth / viewLength
        }

        val length = hypot(east, north)
        if (!length.isFinite() || length < EPSILON) return null

        // atan2(east, north), not the usual atan2(y, x): headings start at north and run clockwise.
        return CompassMath.normalize(Math.toDegrees(atan2(east, north).toDouble()).toFloat())
    }

    private fun smoothStep(start: Float, end: Float, x: Float): Float {
        val t = ((x - start) / (end - start)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private const val EPSILON = 1e-4f
    private const val SIN_45 = 0.7071f
    private const val SIN_70 = 0.9397f
}
