package com.diksoochi.compass.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class HeadingCalculatorTest {

    /**
     * Rotation matrix (device to world, row-major) of a phone whose top edge faces [heading], with
     * the top edge then raised by [lift] degrees and the phone rolled about its long axis by [roll].
     */
    private fun phone(heading: Float, lift: Float = 0f, roll: Float = 0f): FloatArray {
        val h = Math.toRadians(heading.toDouble())
        val p = Math.toRadians(lift.toDouble())
        val q = Math.toRadians(roll.toDouble())
        val turn = arrayOf(
            doubleArrayOf(cos(h), sin(h), 0.0),
            doubleArrayOf(-sin(h), cos(h), 0.0),
            doubleArrayOf(0.0, 0.0, 1.0),
        )
        val raise = arrayOf(
            doubleArrayOf(1.0, 0.0, 0.0),
            doubleArrayOf(0.0, cos(p), -sin(p)),
            doubleArrayOf(0.0, sin(p), cos(p)),
        )
        val tip = arrayOf(
            doubleArrayOf(cos(q), 0.0, sin(q)),
            doubleArrayOf(0.0, 1.0, 0.0),
            doubleArrayOf(-sin(q), 0.0, cos(q)),
        )
        val m = turn * raise * tip
        return FloatArray(9) { m[it / 3][it % 3].toFloat() }
    }

    private operator fun Array<DoubleArray>.times(o: Array<DoubleArray>) =
        Array(3) { i -> DoubleArray(3) { j -> (0..2).sumOf { k -> this[i][k] * o[k][j] } } }

    private fun assertHeading(expected: Float, actual: Float?, tolerance: Float = 0.05f) {
        assertNotNull(actual)
        val error = abs(CompassMath.shortestDelta(expected, actual!!))
        assertTrue("expected $expected but was $actual", error <= tolerance)
    }

    @Test
    fun `flat phone reports the direction of its top edge`() {
        for (h in 0 until 360 step 5) {
            assertHeading(h.toFloat(), HeadingCalculator.headingDegrees(phone(h.toFloat())))
        }
    }

    @Test
    fun `heading does not change while the phone is raised from flat to upright`() {
        for (h in 0 until 360 step 45) for (lift in 0..90 step 5) {
            assertHeading(
                h.toFloat(), HeadingCalculator.headingDegrees(phone(h.toFloat(), lift.toFloat())),
            )
        }
    }

    @Test
    fun `heading does not change while the top edge is lowered`() {
        for (h in 0 until 360 step 45) for (lift in 0 downTo -90 step 5) {
            assertHeading(
                h.toFloat(), HeadingCalculator.headingDegrees(phone(h.toFloat(), lift.toFloat())),
            )
        }
    }

    @Test
    fun `rolling a flat phone sideways does not change the heading`() {
        for (roll in -60..60 step 10) {
            assertHeading(75f, HeadingCalculator.headingDegrees(phone(75f, roll = roll.toFloat())))
        }
    }

    @Test
    fun `heading refers to the top of the screen when the screen is rotated`() {
        // Phone's top edge faces north; its right edge therefore faces east.
        val r = phone(0f)
        assertHeading(0f, HeadingCalculator.headingDegrees(r, ScreenRotation.NONE))
        assertHeading(90f, HeadingCalculator.headingDegrees(r, ScreenRotation.QUARTER))
        assertHeading(180f, HeadingCalculator.headingDegrees(r, ScreenRotation.HALF))
        assertHeading(270f, HeadingCalculator.headingDegrees(r, ScreenRotation.THREE_QUARTERS))
    }

    @Test
    fun `unusable matrices give no heading instead of a made-up one`() {
        assertNull(HeadingCalculator.headingDegrees(FloatArray(9)))
        assertNull(HeadingCalculator.headingDegrees(FloatArray(9) { Float.NaN }))
    }

    @Test
    fun `result is always inside the circle`() {
        for (h in 0..3600) {
            val value = HeadingCalculator.headingDegrees(phone(h / 10f))!!
            assertTrue(value >= 0f && value < 360f)
        }
        assertEquals(0f, HeadingCalculator.headingDegrees(phone(0f))!!, 0f)
    }
}
