package com.diksoochi.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.diksoochi.compass.core.CompassMath
import com.diksoochi.compass.sensor.AndroidCompassSource
import com.diksoochi.compass.sensor.CompassReading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

/** Reads the real sensors of the device the test runs on. The device must lie still. */
@RunWith(AndroidJUnit4::class)
class AndroidCompassSourceTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun requireSensors() {
        val manager = context.getSystemService(SensorManager::class.java)
        assumeNotNull(manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD))
        assumeNotNull(manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR))
        assumeNotNull(manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER))
    }

    /** The heading after the filters have had time to settle. */
    private fun settledHeading(source: AndroidCompassSource): Float = runBlocking {
        withContext(Dispatchers.Main) {
            withTimeout(15_000) {
                val start = System.nanoTime()
                source.readings()
                    .filterIsInstance<CompassReading.Heading>()
                    .first { System.nanoTime() - start > 5_000_000_000L }
                    .degrees
            }
        }
    }

    @Test
    fun fallbackAgreesWithTheRotationVector() {
        val fused = settledHeading(AndroidCompassSource(context))
        val fallback = settledHeading(AndroidCompassSource(context, allowRotationVector = false))
        val difference = abs(CompassMath.shortestDelta(fused, fallback))
        assertTrue("fused $fused, fallback $fallback", difference < 5f)
    }
}
