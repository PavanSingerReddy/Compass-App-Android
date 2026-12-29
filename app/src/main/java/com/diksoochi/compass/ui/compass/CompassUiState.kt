package com.diksoochi.compass.ui.compass

import com.diksoochi.compass.core.CompassAccuracy
import com.diksoochi.compass.core.CompassDirection

/** One plain-language verdict on how far the direction can be trusted. */
enum class SensorStatus {
    GOOD,
    FAIR,
    LOW,
    NEEDS_CALIBRATION,
    INTERFERENCE;

    companion object {
        /** A nearby magnet is the cause and poor accuracy the symptom, so the magnet is named first. */
        fun from(accuracy: CompassAccuracy, interference: Boolean): SensorStatus = when {
            interference -> INTERFERENCE
            accuracy == CompassAccuracy.HIGH -> GOOD
            accuracy == CompassAccuracy.MEDIUM -> FAIR
            accuracy == CompassAccuracy.LOW -> LOW
            else -> NEEDS_CALIBRATION
        }
    }
}

sealed interface CompassUiState {
    data object Starting : CompassUiState
    data object SensorMissing : CompassUiState
    data object NotResponding : CompassUiState

    /**
     * Holds only what the text on screen needs, in whole degrees, so Compose recomposes when the
     * text changes and not on every sensor event. The needle follows
     * [CompassViewModel.headingDegrees] instead.
     *
     * @property direction always derived from [degrees], so number and name can never disagree.
     * @property settledDirection follows [direction] with some reluctance; drives vibration/sound.
     */
    data class Active(
        val degrees: Int,
        val direction: CompassDirection,
        val settledDirection: CompassDirection,
        val status: SensorStatus,
    ) : CompassUiState
}
