package com.diksoochi.compass.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class CircularSmootherTest {

    private val stepNanos = 40_000_000L

    private fun CircularSmoother.feed(values: List<Float>): List<Float> =
        values.mapIndexed { index, value -> update(value, (index + 1) * stepNanos) }

    @Test
    fun `first reading is shown immediately`() {
        assertEquals(212f, CircularSmoother().update(212f, stepNanos), 0f)
    }

    @Test
    fun `turning from 350 to 10 passes through north and not through south`() {
        val path = CircularSmoother().feed(listOf(350f) + List(100) { 10f })
        path.forEach { assertTrue("strayed to $it", it >= 349.9f || it <= 10.1f) }
        assertEquals(10f, path.last(), 0.5f)
    }

    @Test
    fun `turning from 10 to 350 passes through north and not through south`() {
        val path = CircularSmoother().feed(listOf(10f) + List(100) { 350f })
        path.forEach { assertTrue("strayed to $it", it >= 349.9f || it <= 10.1f) }
        assertEquals(350f, path.last(), 0.5f)
    }

    @Test
    fun `noise around north averages to north and not to 180`() {
        val random = Random(7)
        val noisy = List(300) { CompassMath.normalize(random.nextFloat() * 6f - 3f) }
        val settled = CircularSmoother().feed(noisy).drop(50)
        settled.forEach { assertTrue("$it", abs(CompassMath.shortestDelta(0f, it)) < 1.5f) }
    }

    @Test
    fun `jitter is reduced several times over`() {
        val random = Random(42)
        val noisy = List(400) { 120f + random.nextFloat() * 4f - 2f }
        val smooth = CircularSmoother().feed(noisy).drop(50)
        fun roughness(values: List<Float>) = values.zipWithNext { a, b -> abs(b - a) }.average()
        assertTrue(roughness(smooth) < roughness(noisy) / 5)
    }

    @Test
    fun `a real quarter turn is followed within half a second`() {
        val smoother = CircularSmoother()
        val path = smoother.feed(listOf(0f) + List(13) { 90f })
        assertTrue("only reached ${path.last()}", path.last() > 80f)
    }

    @Test
    fun `result does not depend on the sensor rate`() {
        fun after(seconds: Float, ratePerSecond: Int): Float {
            val smoother = CircularSmoother()
            smoother.update(0f, 1L)
            val steps = (seconds * ratePerSecond).toInt()
            var last = 0f
            for (i in 1..steps) last = smoother.update(8f, 1L + i * 1_000_000_000L / ratePerSecond)
            return last
        }
        assertEquals(after(0.4f, 100), after(0.4f, 25), 0.5f)
    }

    @Test
    fun `old history is dropped after a pause`() {
        val smoother = CircularSmoother()
        smoother.update(10f, 0L)
        assertEquals(200f, smoother.update(200f, 5_000_000_000L), 0f)
    }

    @Test
    fun `invalid readings are ignored`() {
        val smoother = CircularSmoother()
        smoother.update(75f, stepNanos)
        assertEquals(75f, smoother.update(Float.NaN, 2 * stepNanos), 0f)
        assertEquals(75f, smoother.update(Float.POSITIVE_INFINITY, 3 * stepNanos), 0f)
        assertEquals(75f, smoother.update(75f, 4 * stepNanos), 1e-3f)
    }
}
