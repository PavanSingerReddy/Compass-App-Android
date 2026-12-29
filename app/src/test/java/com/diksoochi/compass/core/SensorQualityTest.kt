package com.diksoochi.compass.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensorQualityTest {

    private fun radians(degrees: Double) = Math.toRadians(degrees).toFloat()

    @Test
    fun `magnetometer status maps to accuracy`() {
        assertEquals(CompassAccuracy.HIGH, CompassAccuracy.from(3))
        assertEquals(CompassAccuracy.MEDIUM, CompassAccuracy.from(2))
        assertEquals(CompassAccuracy.LOW, CompassAccuracy.from(1))
        assertEquals(CompassAccuracy.UNRELIABLE, CompassAccuracy.from(0))
        assertEquals(CompassAccuracy.UNRELIABLE, CompassAccuracy.from(-1))
    }

    @Test
    fun `the worse of the two signals wins`() {
        assertEquals(CompassAccuracy.HIGH, CompassAccuracy.from(3, radians(10.0)))
        assertEquals(CompassAccuracy.MEDIUM, CompassAccuracy.from(3, radians(30.0)))
        assertEquals(CompassAccuracy.LOW, CompassAccuracy.from(3, radians(90.0)))
        assertEquals(CompassAccuracy.UNRELIABLE, CompassAccuracy.from(0, radians(5.0)))
    }

    @Test
    fun `an unknown heading error is ignored`() {
        assertEquals(CompassAccuracy.HIGH, CompassAccuracy.from(3, -1f))
        assertEquals(CompassAccuracy.HIGH, CompassAccuracy.from(3, Float.NaN))
    }

    private fun MagneticInterferenceDetector.hold(strength: Float, fromSecond: Int, seconds: Int): Boolean {
        var result = false
        for (i in 0 until seconds * 25) {
            result = update(0f, 0f, strength, fromSecond * 1_000_000_000L + i * 40_000_000L)
        }
        return result
    }

    @Test
    fun `the field of the earth is not interference`() {
        for (strength in listOf(25f, 40f, 50f, 65f)) {
            assertFalse(MagneticInterferenceDetector().hold(strength, 0, 3))
        }
    }

    @Test
    fun `a magnet is reported and cleared once it is gone`() {
        val detector = MagneticInterferenceDetector()
        assertFalse(detector.hold(45f, 0, 2))
        assertTrue(detector.hold(200f, 2, 2))
        assertFalse(detector.hold(45f, 4, 4))
    }

    @Test
    fun `a shielded sensor is reported`() {
        assertTrue(MagneticInterferenceDetector().hold(8f, 0, 2))
    }

    @Test
    fun `the warning does not blink near the limit`() {
        val detector = MagneticInterferenceDetector()
        assertTrue(detector.hold(80f, 0, 3))
        assertTrue(detector.hold(72f, 3, 3))
        assertFalse(detector.hold(60f, 6, 3))
    }

    @Test
    fun `an empty first sample is not interference`() {
        assertFalse(MagneticInterferenceDetector().update(0f, 0f, 0f, 0L))
    }
}
