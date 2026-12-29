package com.diksoochi.compass.core

import kotlin.math.roundToInt

/**
 * Angle arithmetic for headings.
 *
 * A heading lives on a circle: 359° and 0° are neighbours. Plain subtraction or averaging breaks at
 * that seam, so everything that compares two headings goes through [shortestDelta].
 */
object CompassMath {

    const val FULL_CIRCLE = 360f

    /** Maps any finite angle into `0 <= x < 360`. */
    fun normalize(degrees: Float): Float {
        val remainder = degrees % FULL_CIRCLE
        val positive = if (remainder < 0f) remainder + FULL_CIRCLE else remainder
        // A tiny negative such as -1e-9 rounds up to exactly 360 when 360 is added to it. Adding 0f
        // turns a negative zero into a plain zero.
        return if (positive >= FULL_CIRCLE) 0f else positive + 0f
    }

    /** Whole degrees for display, always 0..359: 359.6° reads as 0°, never as 360°. */
    fun toWholeDegrees(degrees: Float): Int = normalize(degrees).roundToInt() % 360

    /**
     * Signed turn that leads from [from] to [to] the short way round, in `-180 <= x < 180`.
     * Positive is clockwise. From 359° to 1° this is +2, not -358.
     */
    fun shortestDelta(from: Float, to: Float): Float {
        val delta = normalize(to - from)
        return if (delta >= 180f) delta - FULL_CIRCLE else delta
    }
}
