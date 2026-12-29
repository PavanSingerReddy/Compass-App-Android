package com.diksoochi.compass.sensor

import com.diksoochi.compass.core.CompassAccuracy
import kotlinx.coroutines.flow.Flow

/** What the compass hardware is currently telling us. */
sealed interface CompassReading {
    /** Sensors were switched on and have not delivered anything yet. */
    data object Starting : CompassReading

    /** The phone has no magnetic sensor, so it cannot work as a compass. */
    data object SensorMissing : CompassReading

    /** The sensors exist but have gone silent. */
    data object NotResponding : CompassReading

    /** A real, smoothed heading relative to magnetic north. */
    data class Heading(
        val degrees: Float,
        val accuracy: CompassAccuracy,
        val interference: Boolean,
    ) : CompassReading
}

interface CompassSource {
    /** Sensors run only while this flow is being collected. */
    fun readings(): Flow<CompassReading>
}
