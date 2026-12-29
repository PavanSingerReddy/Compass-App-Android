package com.diksoochi.compass.core

import kotlin.math.abs
import kotlin.math.exp

/**
 * Low-pass filter for headings that works across the 359°/0° seam.
 *
 * The strength adapts to the movement. Small changes are mostly sensor noise and hand tremor, so
 * they are damped heavily. Large changes mean the person is really turning, so the filter opens up
 * and the needle keeps pace. Time constants are used instead of a fixed blend factor, which makes
 * the result independent of how fast a given phone delivers sensor events.
 */
class CircularSmoother(
    private val steadyTimeConstant: Float = 0.40f,
    private val turningTimeConstant: Float = 0.07f,
    private val turningThresholdDegrees: Float = 20f,
) {
    private var current: Float? = null
    private var lastTimestampNanos = 0L

    /** Feeds one raw heading and returns the smoothed heading in `0 <= x < 360`. */
    fun update(headingDegrees: Float, timestampNanos: Long): Float {
        val previous = current
        if (!headingDegrees.isFinite()) return previous ?: 0f

        val elapsedSeconds = (timestampNanos - lastTimestampNanos) / 1e9f
        lastTimestampNanos = timestampNanos

        // First reading, or the sensor was paused: there is no history worth blending with.
        if (previous == null || elapsedSeconds > MAX_GAP_SECONDS || elapsedSeconds < 0f) {
            return CompassMath.normalize(headingDegrees).also { current = it }
        }

        val delta = CompassMath.shortestDelta(previous, headingDegrees)
        val turning = (abs(delta) / turningThresholdDegrees).coerceAtMost(1f)
        val timeConstant =
            steadyTimeConstant + (turningTimeConstant - steadyTimeConstant) * turning
        val blend = 1f - exp(-elapsedSeconds / timeConstant)

        return CompassMath.normalize(previous + delta * blend).also { current = it }
    }

    fun reset() {
        current = null
    }

    private companion object {
        const val MAX_GAP_SECONDS = 1f
    }
}
