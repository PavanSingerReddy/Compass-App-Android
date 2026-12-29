package com.diksoochi.compass.ui.compass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diksoochi.compass.core.CompassDirection
import com.diksoochi.compass.core.SettledDirectionDetector
import com.diksoochi.compass.core.WholeDegreeStabilizer
import com.diksoochi.compass.sensor.CompassReading
import com.diksoochi.compass.sensor.CompassSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CompassViewModel(source: CompassSource) : ViewModel() {

    private val degreeStabilizer = WholeDegreeStabilizer()
    private val directionDetector = SettledDirectionDetector()

    /**
     * The single subscription to the hardware, however many screens are watching. Sensors switch off
     * shortly after the last screen stops; the delay only bridges the hop from one screen to another.
     */
    private val readings: StateFlow<CompassReading> = source.readings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SENSOR_LINGER_MILLIS), CompassReading.Starting)

    /** Continuous heading for the moving dial. */
    val headingDegrees: Flow<Float> = readings
        .filterIsInstance<CompassReading.Heading>()
        .map { it.degrees }

    val uiState: StateFlow<CompassUiState> = readings
        .map(::toUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), CompassUiState.Starting)

    private fun toUiState(reading: CompassReading): CompassUiState = when (reading) {
        CompassReading.Starting -> CompassUiState.Starting
        CompassReading.SensorMissing -> CompassUiState.SensorMissing
        CompassReading.NotResponding -> CompassUiState.NotResponding
        is CompassReading.Heading -> {
            val degrees = degreeStabilizer.update(reading.degrees)
            CompassUiState.Active(
                degrees = degrees,
                direction = CompassDirection.fromDegrees(degrees.toFloat()),
                settledDirection = directionDetector.update(reading.degrees),
                status = SensorStatus.from(reading.accuracy, reading.interference),
            )
        }
    }

    private companion object {
        const val SENSOR_LINGER_MILLIS = 800L
    }
}
