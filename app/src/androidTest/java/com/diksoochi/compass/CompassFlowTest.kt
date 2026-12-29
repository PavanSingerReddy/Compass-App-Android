package com.diksoochi.compass

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.diksoochi.compass.core.CompassAccuracy
import com.diksoochi.compass.data.SettingsRepository
import com.diksoochi.compass.sensor.CompassReading
import com.diksoochi.compass.sensor.CompassSource
import com.diksoochi.compass.ui.AppNavigation
import com.diksoochi.compass.ui.compass.CompassViewModel
import com.diksoochi.compass.ui.settings.SettingsViewModel
import com.diksoochi.compass.ui.theme.DiksoochiTheme
import com.diksoochi.compass.ui.theme.ProvideAppLanguage
import com.diksoochi.compass.ui.theme.isDark
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

/** Drives the whole app with scripted sensor readings, including ones an emulator cannot produce. */
@RunWith(AndroidJUnit4::class)
class CompassFlowTest {

    @get:Rule
    val compose = createComposeRule()

    private val reading = MutableStateFlow<CompassReading>(CompassReading.Starting)

    @Before
    fun setUp() {
        val directory = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val store = PreferenceDataStoreFactory.create {
            File(directory, "test-${UUID.randomUUID()}.preferences_pb")
        }
        val compassViewModel = CompassViewModel(
            object : CompassSource {
                override fun readings() = reading
            },
        )
        val settingsViewModel = SettingsViewModel(SettingsRepository(store))
        compose.setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            settings?.let {
                ProvideAppLanguage(it.language) {
                    DiksoochiTheme(it.themeMode.isDark()) {
                        AppNavigation(compassViewModel, settingsViewModel, it)
                    }
                }
            }
        }
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText("దిక్సూచి")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun show(degrees: Float, accuracy: CompassAccuracy = CompassAccuracy.HIGH, interference: Boolean = false) {
        reading.value = CompassReading.Heading(degrees, accuracy, interference)
        compose.waitForIdle()
    }

    private fun tapButton(text: String) =
        compose.onNode(hasText(text) and hasClickAction()).performScrollTo().performClick()

    @Test
    fun allEightDirectionsAreShownInTelugu() {
        val names = listOf("ఉత్తరం", "ఈశాన్యం", "తూర్పు", "ఆగ్నేయం", "దక్షిణం", "నైరుతి", "పడమర", "వాయువ్యం")
        names.forEachIndexed { index, name ->
            show(index * 45f)
            compose.onNodeWithText(name).assertIsDisplayed()
            compose.onNodeWithContentDescription("దిక్సూచి. మీ దిశ $name, ${index * 45} డిగ్రీలు.")
                .assertIsDisplayed()
        }
    }

    @Test
    fun beforeTheFirstReadingNoDirectionIsClaimed() {
        compose.onNodeWithText("దిక్సూచి సిద్ధమవుతోంది…").assertIsDisplayed()
        compose.onNodeWithText("ఉత్తరం").assertDoesNotExist()
    }

    @Test
    fun missingSensorIsExplainedAndNoDialIsShown() {
        reading.value = CompassReading.SensorMissing
        compose.onNodeWithText("సెన్సార్ అందుబాటులో లేదు").assertIsDisplayed()
        compose.onNodeWithText("మీ దిశ").assertDoesNotExist()
        compose.onNodeWithText("క్రమాంకనం").assertDoesNotExist()
        compose.onNodeWithText("ఎలా ఉపయోగించాలి?").assertIsDisplayed()
    }

    @Test
    fun aSensorThatGoesSilentRemovesTheOldDirection() {
        show(90f)
        compose.onNodeWithText("తూర్పు").assertIsDisplayed()
        reading.value = CompassReading.NotResponding
        compose.onNodeWithText("సెన్సార్ స్పందించడం లేదు").assertIsDisplayed()
        compose.onNodeWithText("తూర్పు").assertDoesNotExist()
    }

    @Test
    fun everyAccuracyLevelHasItsOwnWords() {
        show(0f, CompassAccuracy.HIGH)
        compose.onNodeWithText("మంచి ఖచ్చితత్వం").assertIsDisplayed()
        show(0f, CompassAccuracy.MEDIUM)
        compose.onNodeWithText("మధ్యస్థ ఖచ్చితత్వం").assertIsDisplayed()
        show(0f, CompassAccuracy.LOW)
        compose.onNodeWithText("తక్కువ ఖచ్చితత్వం").assertIsDisplayed()
        show(0f, CompassAccuracy.UNRELIABLE)
        compose.onNodeWithText("క్రమాంకనం అవసరం").assertIsDisplayed()
        show(0f, CompassAccuracy.HIGH, interference = true)
        compose.onNodeWithText("అయస్కాంత జోక్యం ఉంది").assertIsDisplayed()
    }

    @Test
    fun lowAccuracyLeadsToCalibrationAndBack() {
        show(0f, CompassAccuracy.UNRELIABLE)
        tapButton("క్రమాంకనం అవసరం")
        compose.onNodeWithText("ఫోన్‌ను కదిలించండి").assertIsDisplayed()
        compose.onNodeWithText("క్రమాంకనం అవసరం").assertExists()
        show(0f, CompassAccuracy.HIGH)
        compose.onNodeWithText("మంచి ఖచ్చితత్వం").assertExists()
        compose.onNodeWithText("సరే, అర్థమైంది").performClick()
        compose.onNodeWithText("మీ దిశ").assertIsDisplayed()
    }

    @Test
    fun languageCanBeSwitchedAndSwitchedBack() {
        show(180f)
        tapButton("సెట్టింగులు")
        tapButton("English")
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText("Language")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(hasText("English") and hasClickAction()).assertIsSelected()
        tapButton("Back")
        compose.onNodeWithText("South").assertIsDisplayed()
        tapButton("Settings")
        tapButton("తెలుగు")
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText("భాష")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun aDoubleTapOnBackDoesNotLeaveAnEmptyScreen() {
        show(0f)
        tapButton("ఎలా ఉపయోగించాలి?")
        compose.onNodeWithText("నెమ్మదిగా తిరగండి").assertExists()
        val back = compose.onNodeWithText("వెనక్కి")
        compose.mainClock.autoAdvance = false
        back.performClick()
        compose.mainClock.advanceTimeByFrame()
        back.performClick()
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText("మీ దిశ").assertIsDisplayed()
    }

    @Test
    fun buttonsAreLargeEnoughForUnsteadyFingers() {
        show(0f)
        for (label in listOf("సెట్టింగులు", "క్రమాంకనం", "ఎలా ఉపయోగించాలి?")) {
            compose.onNode(hasText(label) and hasClickAction())
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
        }
    }
}
