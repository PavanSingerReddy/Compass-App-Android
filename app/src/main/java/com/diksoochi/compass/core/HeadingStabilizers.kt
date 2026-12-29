package com.diksoochi.compass.core

import kotlin.math.abs

/**
 * Keeps the printed number from flickering between two neighbouring degrees.
 *
 * The number changes only once the heading is clearly past the half-way point, so it is never more
 * than [thresholdDegrees] away from the real heading.
 */
class WholeDegreeStabilizer(private val thresholdDegrees: Float = 0.7f) {
    private var shown: Int? = null

    fun update(headingDegrees: Float): Int {
        val previous = shown
        if (previous != null &&
            abs(CompassMath.shortestDelta(previous.toFloat(), headingDegrees)) <= thresholdDegrees
        ) {
            return previous
        }
        return CompassMath.toWholeDegrees(headingDegrees).also { shown = it }
    }
}

/**
 * Reports a new direction only once the heading is well inside its sector.
 *
 * This drives vibration and sound. Someone standing right on the border between two directions, with
 * an unsteady hand, should not get a buzz on every wobble.
 */
class SettledDirectionDetector(private val marginDegrees: Float = 5f) {
    private var settled: CompassDirection? = null

    fun update(headingDegrees: Float): CompassDirection {
        val candidate = CompassDirection.fromDegrees(headingDegrees)
        val previous = settled
        if (previous == null || candidate == previous) {
            return candidate.also { settled = it }
        }
        val offCentre = abs(CompassMath.shortestDelta(candidate.centerDegrees, headingDegrees))
        val wellInside = offCentre <= CompassDirection.SECTOR_DEGREES / 2f - marginDegrees
        return if (wellInside) candidate.also { settled = it } else previous
    }
}
