package com.diksoochi.compass.core

import com.diksoochi.compass.core.CompassDirection.EAST
import com.diksoochi.compass.core.CompassDirection.NORTH
import com.diksoochi.compass.core.CompassDirection.NORTH_EAST
import com.diksoochi.compass.core.CompassDirection.NORTH_WEST
import com.diksoochi.compass.core.CompassDirection.SOUTH
import com.diksoochi.compass.core.CompassDirection.SOUTH_EAST
import com.diksoochi.compass.core.CompassDirection.SOUTH_WEST
import com.diksoochi.compass.core.CompassDirection.WEST
import org.junit.Assert.assertEquals
import org.junit.Test

class CompassDirectionTest {

    @Test
    fun `exact headings map to their direction`() {
        val expected = mapOf(
            0f to NORTH, 45f to NORTH_EAST, 90f to EAST, 135f to SOUTH_EAST,
            180f to SOUTH, 225f to SOUTH_WEST, 270f to WEST, 315f to NORTH_WEST,
        )
        expected.forEach { (degrees, direction) ->
            assertEquals(direction, CompassDirection.fromDegrees(degrees))
            assertEquals(degrees, direction.centerDegrees, 0f)
        }
    }

    @Test
    fun `each sector includes its lower edge and excludes its upper edge`() {
        CompassDirection.entries.forEach { direction ->
            val lower = direction.centerDegrees - 22.5f
            val upper = direction.centerDegrees + 22.5f
            val next = CompassDirection.entries[(direction.ordinal + 1) % 8]
            assertEquals(direction, CompassDirection.fromDegrees(lower))
            assertEquals(direction, CompassDirection.fromDegrees(upper - 0.01f))
            assertEquals(next, CompassDirection.fromDegrees(upper))
        }
    }

    @Test
    fun `north spans the seam`() {
        for (degrees in listOf(337.5f, 338f, 359f, 359.99f, 0f, 1f, 22f, 22.49f)) {
            assertEquals("$degrees", NORTH, CompassDirection.fromDegrees(degrees))
        }
        assertEquals(NORTH_WEST, CompassDirection.fromDegrees(337.49f))
        assertEquals(NORTH_EAST, CompassDirection.fromDegrees(22.5f))
    }

    @Test
    fun `headings outside the circle are wrapped first`() {
        assertEquals(NORTH, CompassDirection.fromDegrees(360f))
        assertEquals(WEST, CompassDirection.fromDegrees(-90f))
        assertEquals(EAST, CompassDirection.fromDegrees(450f))
    }

    @Test
    fun `whole degrees are shared out evenly`() {
        val counts = (0..359).groupingBy { CompassDirection.fromDegrees(it.toFloat()) }.eachCount()
        assertEquals(8, counts.size)
        assertEquals(360, counts.values.sum())
        counts.values.forEach { assertEquals(45.0, it.toDouble(), 1.0) }
    }
}
