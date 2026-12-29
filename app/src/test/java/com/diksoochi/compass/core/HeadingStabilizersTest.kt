package com.diksoochi.compass.core

import org.junit.Assert.assertEquals
import org.junit.Test

class HeadingStabilizersTest {

    @Test
    fun `number does not flicker around a half degree`() {
        val stabilizer = WholeDegreeStabilizer()
        val shown = listOf(44.4f, 44.6f, 44.45f, 44.55f, 44.6f).map(stabilizer::update)
        assertEquals(listOf(44, 44, 44, 44, 44), shown)
        assertEquals(45, stabilizer.update(44.8f))
    }

    @Test
    fun `number stays stable across north`() {
        val stabilizer = WholeDegreeStabilizer()
        assertEquals(0, stabilizer.update(359.8f))
        assertEquals(0, stabilizer.update(359.4f))
        assertEquals(0, stabilizer.update(0.6f))
        assertEquals(359, stabilizer.update(359.2f))
    }

    @Test
    fun `settled direction ignores wobble on a border`() {
        val detector = SettledDirectionDetector()
        assertEquals(CompassDirection.NORTH, detector.update(20f))
        listOf(23f, 21f, 25f, 22f, 27f).forEach {
            assertEquals(CompassDirection.NORTH, detector.update(it))
        }
        assertEquals(CompassDirection.NORTH_EAST, detector.update(28f))
        assertEquals(CompassDirection.NORTH_EAST, detector.update(21f))
        assertEquals(CompassDirection.NORTH, detector.update(17f))
    }

    @Test
    fun `settled direction works across the seam`() {
        val detector = SettledDirectionDetector()
        assertEquals(CompassDirection.NORTH_WEST, detector.update(330f))
        assertEquals(CompassDirection.NORTH_WEST, detector.update(340f))
        assertEquals(CompassDirection.NORTH, detector.update(359f))
        assertEquals(CompassDirection.NORTH, detector.update(2f))
    }
}
