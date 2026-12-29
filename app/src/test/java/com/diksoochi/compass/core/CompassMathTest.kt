package com.diksoochi.compass.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompassMathTest {

    @Test
    fun `normalize leaves headings inside the circle alone`() {
        for (degree in 0..359) {
            assertEquals(degree.toFloat(), CompassMath.normalize(degree.toFloat()), 0f)
        }
    }

    @Test
    fun `normalize wraps angles outside the circle`() {
        assertEquals(0f, CompassMath.normalize(360f), 0f)
        assertEquals(1f, CompassMath.normalize(361f), 0f)
        assertEquals(0f, CompassMath.normalize(720f), 0f)
        assertEquals(359f, CompassMath.normalize(-1f), 0f)
        assertEquals(180f, CompassMath.normalize(-180f), 0f)
        assertEquals(270f, CompassMath.normalize(-450f), 0f)
    }

    @Test
    fun `normalize never returns 360 even for the smallest negative angles`() {
        for (tiny in listOf(-1e-3f, -1e-6f, -1e-9f, -Float.MIN_VALUE, -0f)) {
            val result = CompassMath.normalize(tiny)
            assertTrue("$tiny gave $result", result >= 0f && result < 360f)
        }
    }

    @Test
    fun `whole degrees stay within 0 to 359`() {
        assertEquals(0, CompassMath.toWholeDegrees(0f))
        assertEquals(359, CompassMath.toWholeDegrees(359.4f))
        assertEquals(0, CompassMath.toWholeDegrees(359.5f))
        assertEquals(0, CompassMath.toWholeDegrees(359.99f))
        assertEquals(0, CompassMath.toWholeDegrees(360f))
        assertEquals(359, CompassMath.toWholeDegrees(-1f))
    }

    @Test
    fun `shortest delta crosses the seam the short way`() {
        assertEquals(2f, CompassMath.shortestDelta(359f, 1f), 1e-4f)
        assertEquals(-2f, CompassMath.shortestDelta(1f, 359f), 1e-4f)
        assertEquals(1f, CompassMath.shortestDelta(359f, 0f), 1e-4f)
        assertEquals(90f, CompassMath.shortestDelta(0f, 90f), 1e-4f)
        assertEquals(-90f, CompassMath.shortestDelta(0f, 270f), 1e-4f)
        assertEquals(0f, CompassMath.shortestDelta(123f, 123f), 1e-4f)
    }

    @Test
    fun `shortest delta always leads from start to end within half a turn`() {
        for (from in 0 until 360 step 7) for (to in 0 until 360 step 11) {
            val delta = CompassMath.shortestDelta(from.toFloat(), to.toFloat())
            assertTrue(delta >= -180f && delta < 180f)
            assertEquals(to.toFloat(), CompassMath.normalize(from + delta), 1e-3f)
        }
    }

    @Test
    fun `shortest delta accepts unwrapped angles`() {
        assertEquals(2f, CompassMath.shortestDelta(719f, 1f), 1e-3f)
        assertEquals(-2f, CompassMath.shortestDelta(-359f, 359f), 1e-3f)
    }
}
