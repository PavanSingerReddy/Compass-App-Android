package com.diksoochi.compass.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.SystemClock
import android.view.Display
import android.view.Surface
import com.diksoochi.compass.core.CircularSmoother
import com.diksoochi.compass.core.CompassAccuracy
import com.diksoochi.compass.core.HeadingCalculator
import com.diksoochi.compass.core.MagneticInterferenceDetector
import com.diksoochi.compass.core.ScreenRotation
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Reads the heading from the phone's hardware sensors.
 *
 * The fused rotation vector is preferred because it uses the gyroscope to stay steady. Phones
 * without it fall back to combining the accelerometer and magnetometer directly.
 *
 * @param allowRotationVector false forces the fallback, so that it can be tested on any phone.
 */
class AndroidCompassSource(
    context: Context,
    private val allowRotationVector: Boolean = true,
) : CompassSource {

    private val sensorManager = context.getSystemService(SensorManager::class.java)
    private val displayManager = context.getSystemService(DisplayManager::class.java)

    override fun readings(): Flow<CompassReading> = callbackFlow {
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            .takeIf { allowRotationVector }
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Without a magnetometer nothing can know where north is. A rotation vector on such a phone
        // would only be relative to wherever it happened to start, so it is not trusted either.
        if (magnetometer == null || (rotationVector == null && accelerometer == null)) {
            send(CompassReading.SensorMissing)
            awaitClose()
            return@callbackFlow
        }

        val session = SensorSession { trySend(it) }

        fun register(sensor: Sensor) =
            sensorManager.registerListener(session, sensor, SAMPLING_PERIOD_MICROS)

        // The magnetometer is always on: it reports calibration quality and nearby magnets, and it
        // is half of the fallback.
        fun listen(preferRotationVector: Boolean) {
            sensorManager.unregisterListener(session)
            register(magnetometer)
            session.useRotationVector = preferRotationVector && rotationVector != null && register(rotationVector)
            if (!session.useRotationVector && accelerometer != null) register(accelerometer)
            session.restartSilenceTimer()
        }
        listen(preferRotationVector = true)

        // Coming back from another screen, the first reading normally arrives within a blink. Saying
        // "getting ready" at once would only make the screen flash, so wait a moment first.
        launch {
            delay(STARTING_NOTICE_MILLIS)
            if (!session.hasHeading) send(CompassReading.Starting)
        }

        // Some phones list a sensor that never delivers. Try the fallback first, then say so
        // instead of leaving an old direction on screen. Keep trying both in turn: the direction
        // returns by itself as soon as either delivers again.
        launch {
            while (isActive) {
                delay(SILENCE_CHECK_MILLIS)
                if (session.millisSinceLastHeading() < SILENCE_LIMIT_MILLIS) continue
                val canFallBack = session.useRotationVector && accelerometer != null
                if (!canFallBack) send(CompassReading.NotResponding)
                listen(preferRotationVector = !canFallBack)
            }
        }

        awaitClose { sensorManager.unregisterListener(session) }
    }.conflate()

    private fun currentScreenRotation(): ScreenRotation =
        when (displayManager.getDisplay(Display.DEFAULT_DISPLAY)?.rotation) {
            Surface.ROTATION_90 -> ScreenRotation.QUARTER
            Surface.ROTATION_180 -> ScreenRotation.HALF
            Surface.ROTATION_270 -> ScreenRotation.THREE_QUARTERS
            else -> ScreenRotation.NONE
        }

    /** State for one collection of [readings]. Called on the main thread only. */
    private inner class SensorSession(
        private val emit: (CompassReading) -> Unit,
    ) : SensorEventListener {

        var useRotationVector = false

        var hasHeading = false
            private set

        private val smoother = CircularSmoother()
        private val interferenceDetector = MagneticInterferenceDetector()
        private val rotationMatrix = FloatArray(9)
        private val rotationValues = FloatArray(4)

        private var gravity: FloatArray? = null
        private var geomagnetic: FloatArray? = null
        private var magnetometerStatus = SensorManager.SENSOR_STATUS_UNRELIABLE
        private var headingErrorRadians: Float? = null
        private var interference = false
        private var lastHeadingMillis = SystemClock.elapsedRealtime()

        fun millisSinceLastHeading() = SystemClock.elapsedRealtime() - lastHeadingMillis

        fun restartSilenceTimer() {
            lastHeadingMillis = SystemClock.elapsedRealtime()
        }

        override fun onSensorChanged(event: SensorEvent) {
            when (event.sensor.type) {
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    magnetometerStatus = event.accuracy
                    geomagnetic = lowPass(event.values, geomagnetic)
                    interference = interferenceDetector.update(
                        event.values[0], event.values[1], event.values[2], event.timestamp,
                    )
                }

                Sensor.TYPE_ROTATION_VECTOR -> if (useRotationVector) {
                    // values[0..3] is the quaternion; values[4] is the estimated heading error in
                    // radians, or -1 if the phone does not provide one.
                    event.values.copyInto(rotationValues, endIndex = minOf(4, event.values.size))
                    headingErrorRadians = event.values.getOrNull(4)
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, rotationValues)
                    publishHeading(event.timestamp)
                }

                Sensor.TYPE_ACCELEROMETER -> if (!useRotationVector) {
                    val down = lowPass(event.values, gravity).also { gravity = it }
                    val field = geomagnetic ?: return
                    headingErrorRadians = null
                    // Returns false in free fall or when the field is parallel to gravity; there is
                    // no direction to be had from such a sample.
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, down, field)) {
                        publishHeading(event.timestamp)
                    }
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
            if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD) magnetometerStatus = accuracy
        }

        private fun publishHeading(timestampNanos: Long) {
            val raw = HeadingCalculator.headingDegrees(rotationMatrix, currentScreenRotation())
                ?: return
            restartSilenceTimer()
            hasHeading = true
            emit(
                CompassReading.Heading(
                    degrees = smoother.update(raw, timestampNanos),
                    accuracy = CompassAccuracy.from(magnetometerStatus, headingErrorRadians),
                    interference = interference,
                ),
            )
        }

        /** Takes the edge off raw vector noise before the two sensors are combined. */
        private fun lowPass(input: FloatArray, previous: FloatArray?): FloatArray {
            if (previous == null) return input.copyOf(3)
            for (i in 0 until 3) previous[i] += VECTOR_BLEND * (input[i] - previous[i])
            return previous
        }
    }

    private companion object {
        /** 25 readings a second: smooth once animated, and far cheaper than the fastest rate. */
        const val SAMPLING_PERIOD_MICROS = 40_000
        const val STARTING_NOTICE_MILLIS = 400L
        const val SILENCE_CHECK_MILLIS = 1_000L
        const val SILENCE_LIMIT_MILLIS = 3_000L
        const val VECTOR_BLEND = 0.25f
    }
}
