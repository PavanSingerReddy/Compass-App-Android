package com.diksoochi.compass.ui

import com.diksoochi.compass.core.CompassAccuracy
import com.diksoochi.compass.core.CompassDirection
import com.diksoochi.compass.sensor.CompassReading
import com.diksoochi.compass.sensor.CompassSource
import com.diksoochi.compass.ui.compass.CompassUiState
import com.diksoochi.compass.ui.compass.CompassViewModel
import com.diksoochi.compass.ui.compass.SensorStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CompassViewModelTest {

    /** Stands in for the hardware and counts how often it is switched on. */
    private class FakeSource : CompassSource {
        val current = MutableStateFlow<CompassReading>(CompassReading.Starting)
        var activeListeners = 0
        var maxListeners = 0

        override fun readings(): Flow<CompassReading> = current
            .onStart { maxListeners = maxOf(maxListeners, ++activeListeners) }
            .onCompletion { activeListeners-- }
    }

    private val source = FakeSource()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun heading(
        degrees: Float,
        accuracy: CompassAccuracy = CompassAccuracy.HIGH,
        interference: Boolean = false,
    ) = CompassReading.Heading(degrees, accuracy, interference)

    @Test
    fun `degrees and direction are published together`() = runTest {
        val viewModel = CompassViewModel(source)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        assertEquals(CompassUiState.Starting, viewModel.uiState.value)

        source.current.value = heading(359.7f)
        assertEquals(
            CompassUiState.Active(0, CompassDirection.NORTH, CompassDirection.NORTH, SensorStatus.GOOD),
            viewModel.uiState.value,
        )
        source.current.value = heading(225.2f)
        assertEquals(
            CompassUiState.Active(
                225, CompassDirection.SOUTH_WEST, CompassDirection.SOUTH_WEST, SensorStatus.GOOD,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `missing or silent sensors never look like a heading`() = runTest {
        val viewModel = CompassViewModel(source)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        source.current.value = CompassReading.SensorMissing
        assertEquals(CompassUiState.SensorMissing, viewModel.uiState.value)
        source.current.value = CompassReading.NotResponding
        assertEquals(CompassUiState.NotResponding, viewModel.uiState.value)
    }

    @Test
    fun `status names interference before accuracy`() = runTest {
        val viewModel = CompassViewModel(source)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        fun status() = (viewModel.uiState.value as CompassUiState.Active).status

        source.current.value = heading(10f, CompassAccuracy.MEDIUM)
        assertEquals(SensorStatus.FAIR, status())
        source.current.value = heading(10f, CompassAccuracy.LOW)
        assertEquals(SensorStatus.LOW, status())
        source.current.value = heading(10f, CompassAccuracy.UNRELIABLE)
        assertEquals(SensorStatus.NEEDS_CALIBRATION, status())
        source.current.value = heading(10f, CompassAccuracy.UNRELIABLE, interference = true)
        assertEquals(SensorStatus.INTERFERENCE, status())
    }

    @Test
    fun `sensors are shared between observers and switched off when nobody is watching`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val viewModel = CompassViewModel(source)
        assertEquals("off before any screen is visible", 0, source.activeListeners)

        val text = launch { viewModel.uiState.collect {} }
        val dial = launch { viewModel.headingDegrees.collect {} }
        runCurrent()
        assertEquals(1, source.activeListeners)

        text.cancelAndJoin()
        dial.cancelAndJoin()
        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(0, source.activeListeners)
        assertEquals("never registered twice", 1, source.maxListeners)
    }
}
