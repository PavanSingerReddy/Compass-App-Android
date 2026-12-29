package com.diksoochi.compass.core

import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sqrt

/** How far the current heading can be trusted, best first. */
enum class CompassAccuracy {
    HIGH,
    MEDIUM,
    LOW,
    UNRELIABLE;

    companion object {
        /**
         * Combines the two accuracy signals Android offers and keeps the worse one.
         *
         * @param magnetometerStatus `SensorManager.SENSOR_STATUS_*` of the magnetometer. The
         *   rotation vector's own status is not used because many phones never update it.
         * @param headingErrorRadians the rotation vector's estimated heading error, or null/negative
         *   when unknown. Some phones report a fixed pessimistic value here, so on its own it can
         *   lower the result to [LOW] but never to [UNRELIABLE].
         */
        fun from(magnetometerStatus: Int, headingErrorRadians: Float? = null): CompassAccuracy {
            val fromStatus = when (magnetometerStatus) {
                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> HIGH
                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> MEDIUM
                SensorManager.SENSOR_STATUS_ACCURACY_LOW -> LOW
                else -> UNRELIABLE
            }
            val errorDegrees = headingErrorRadians
                ?.takeIf { it.isFinite() && it >= 0f }
                ?.let { Math.toDegrees(it.toDouble()) }
            val fromError = when {
                errorDegrees == null -> HIGH
                errorDegrees >= 45.0 -> LOW
                errorDegrees >= 25.0 -> MEDIUM
                else -> HIGH
            }
            return maxOf(fromStatus, fromError)
        }
    }
}

/**
 * Spots magnets and iron near the phone from the strength of the magnetic field.
 *
 * The Earth's field measures about 25–65 µT anywhere on the surface and 38–50 µT across India. A
 * value clearly outside that range means something nearby is adding to it, and the heading is off.
 * The strength is smoothed, and the range for clearing the warning is tighter than the range for
 * raising it, so the message does not blink on and off.
 */
class MagneticInterferenceDetector {
    private var strength: Float? = null
    private var lastTimestampNanos = 0L
    private var detected = false

    /** Feeds one magnetometer event (µT) and returns whether interference is present. */
    fun update(x: Float, y: Float, z: Float, timestampNanos: Long): Boolean {
        val measured = sqrt(x * x + y * y + z * z)
        // An all-zero vector is a sensor that has not produced data yet, not a magnetic field.
        if (!measured.isFinite() || measured == 0f) return detected

        val elapsedSeconds = (timestampNanos - lastTimestampNanos) / 1e9f
        lastTimestampNanos = timestampNanos

        val previous = strength
        val smoothed = if (previous == null) {
            measured
        } else {
            previous + (measured - previous) * (1f - exp(-abs(elapsedSeconds) / TIME_CONSTANT))
        }
        strength = smoothed

        detected = if (detected) smoothed !in CLEAR_RANGE else smoothed !in EXPECTED_RANGE
        return detected
    }

    private companion object {
        const val TIME_CONSTANT = 0.5f
        val EXPECTED_RANGE = 20f..75f
        val CLEAR_RANGE = 24f..68f
    }
}
