package com.diksoochi.compass

import android.content.res.Configuration
import android.text.TextUtils
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.LayoutDirection
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.diksoochi.compass.core.CompassAccuracy
import com.diksoochi.compass.core.CompassDirection
import com.diksoochi.compass.data.AppLanguage
import com.diksoochi.compass.data.SettingsRepository
import com.diksoochi.compass.sensor.CompassReading
import com.diksoochi.compass.sensor.CompassSource
import com.diksoochi.compass.ui.AppNavigation
import com.diksoochi.compass.ui.compass.CompassViewModel
import com.diksoochi.compass.ui.compass.nameRes
import com.diksoochi.compass.ui.language.ProvideAppLanguage
import com.diksoochi.compass.ui.language.nameRes
import com.diksoochi.compass.ui.settings.SettingsViewModel
import com.diksoochi.compass.ui.theme.DiksoochiTheme
import com.diksoochi.compass.ui.theme.isDark
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * Drives the whole app with scripted sensor readings, including ones an emulator cannot produce.
 * Runs once for each language, so a new language is tested without writing new tests.
 */
@RunWith(Parameterized::class)
class CompassFlowTest(private val language: AppLanguage) {

    @get:Rule
    val compose = createComposeRule()

    private val reading = MutableStateFlow<CompassReading>(CompassReading.Starting)

    /** The phone as it is, until a test asks for another screen or font size. */
    private var phone by mutableStateOf(DeviceConfigurationOverride { content -> content() })

    @Before
    fun setUp() {
        val directory = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val store = PreferenceDataStoreFactory.create {
            File(directory, "test-${UUID.randomUUID()}.preferences_pb")
        }
        val repository = SettingsRepository(store)
        runBlocking { repository.setLanguage(language) }
        val compassViewModel = CompassViewModel(
            object : CompassSource {
                override fun readings() = reading
            },
        )
        val settingsViewModel = SettingsViewModel(repository)
        compose.setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            settings?.let {
                DeviceConfigurationOverride(phone) {
                    ProvideAppLanguage(it.language) {
                        DiksoochiTheme(it.themeMode.isDark()) {
                            AppNavigation(compassViewModel, settingsViewModel, it)
                        }
                    }
                }
            }
        }
        waitFor(text(R.string.app_name))
    }

    private fun resources(language: AppLanguage) =
        InstrumentationRegistry.getInstrumentation().targetContext.let { context ->
            val configuration = Configuration(context.resources.configuration)
            configuration.setLocale(Locale.forLanguageTag(language.tag))
            context.createConfigurationContext(configuration).resources
        }

    private fun text(@StringRes id: Int, language: AppLanguage = this.language): String =
        resources(language).getString(id)

    private fun waitFor(text: String) = compose.waitUntil(5_000) {
        compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun show(degrees: Float, accuracy: CompassAccuracy = CompassAccuracy.HIGH, interference: Boolean = false) {
        reading.value = CompassReading.Heading(degrees, accuracy, interference)
        compose.waitForIdle()
    }

    private fun tapButton(text: String) =
        compose.onNode(hasText(text) and hasClickAction()).performScrollTo().performClick()

    @Test
    fun allEightDirectionsAreShownInBothLanguagesOfTheScreen() {
        CompassDirection.entries.forEachIndexed { index, direction ->
            val degrees = index * 45
            show(degrees.toFloat())
            val name = text(direction.nameRes)
            compose.onNodeWithText(name).assertIsDisplayed()
            compose.onNodeWithText(text(direction.nameRes, language.companion)).assertIsDisplayed()
            compose.onNodeWithContentDescription(
                resources(language).getQuantityString(R.plurals.compass_description, degrees, name, degrees),
            ).assertIsDisplayed()
        }
    }

    @Test
    fun beforeTheFirstReadingNoDirectionIsClaimed() {
        compose.onNodeWithText(text(R.string.compass_starting)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.direction_north)).assertDoesNotExist()
    }

    @Test
    fun missingSensorIsExplainedAndNoDialIsShown() {
        reading.value = CompassReading.SensorMissing
        compose.onNodeWithText(text(R.string.sensor_missing)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.your_direction)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.calibration)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.how_to_use)).assertIsDisplayed()
    }

    @Test
    fun aSensorThatGoesSilentRemovesTheOldDirection() {
        show(90f)
        compose.onNodeWithText(text(R.string.direction_east)).assertIsDisplayed()
        reading.value = CompassReading.NotResponding
        compose.onNodeWithText(text(R.string.sensor_not_responding)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.direction_east)).assertDoesNotExist()
    }

    @Test
    fun everyAccuracyLevelHasItsOwnWords() {
        show(0f, CompassAccuracy.HIGH)
        compose.onNodeWithText(text(R.string.status_good)).assertIsDisplayed()
        show(0f, CompassAccuracy.MEDIUM)
        compose.onNodeWithText(text(R.string.status_fair)).assertIsDisplayed()
        show(0f, CompassAccuracy.LOW)
        compose.onNodeWithText(text(R.string.status_low)).assertIsDisplayed()
        show(0f, CompassAccuracy.UNRELIABLE)
        compose.onNodeWithText(text(R.string.status_needs_calibration)).assertIsDisplayed()
        show(0f, CompassAccuracy.HIGH, interference = true)
        compose.onNodeWithText(text(R.string.status_interference)).assertIsDisplayed()
    }

    @Test
    fun lowAccuracyLeadsToCalibrationAndBack() {
        show(0f, CompassAccuracy.UNRELIABLE)
        tapButton(text(R.string.status_needs_calibration))
        compose.onNodeWithText(text(R.string.move_your_phone)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.status_needs_calibration)).assertExists()
        show(0f, CompassAccuracy.HIGH)
        compose.onNodeWithText(text(R.string.status_good)).assertExists()
        compose.onNodeWithText(text(R.string.calibration_done)).performClick()
        compose.onNodeWithText(text(R.string.your_direction)).assertIsDisplayed()
    }

    @Test
    fun everyOtherLanguageCanBeChosenAndIsUsedOnEveryScreen() {
        show(180f)
        var current = language
        // Ends with the language it started from.
        for (next in AppLanguage.entries - language + language) {
            tapButton(text(R.string.settings, current))
            tapButton(text(next.nameRes))
            waitFor(text(R.string.theme, next))
            compose.onNode(hasText(text(next.nameRes)) and hasClickAction()).assertIsSelected()
            tapButton(text(R.string.about, next))
            compose.onNodeWithText(text(R.string.about_description, next)).assertExists()
            tapButton(text(R.string.back, next))
            tapButton(text(R.string.back, next))
            compose.onNodeWithText(text(R.string.direction_south, next)).assertIsDisplayed()
            tapButton(text(R.string.how_to_use, next))
            compose.onNodeWithText(text(R.string.howto_turn_title, next)).assertExists()
            tapButton(text(R.string.back, next))
            tapButton(text(R.string.calibration, next))
            compose.onNodeWithText(text(R.string.move_your_phone, next)).assertExists()
            tapButton(text(R.string.back, next))
            current = next
        }
    }

    @Test
    fun aDoubleTapOnBackDoesNotLeaveAnEmptyScreen() {
        show(0f)
        tapButton(text(R.string.how_to_use))
        compose.onNodeWithText(text(R.string.howto_turn_title)).assertExists()
        val back = compose.onNodeWithText(text(R.string.back))
        compose.mainClock.autoAdvance = false
        back.performClick()
        compose.mainClock.advanceTimeByFrame()
        back.performClick()
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText(text(R.string.your_direction)).assertIsDisplayed()
    }

    @Test
    fun buttonsAreLargeEnoughForUnsteadyFingers() {
        show(0f)
        for (label in listOf(R.string.settings, R.string.calibration, R.string.how_to_use)) {
            compose.onNode(hasText(text(label)) and hasClickAction())
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
        }
    }

    @Test
    fun theAppNameIsNeverCutOffOnANarrowPhoneOrInLargeText() {
        val narrow = DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 800.dp))
        for (scale in listOf(1f, 1.15f, 1.3f, 1.5f, 2f)) {
            phone = narrow then DeviceConfigurationOverride.FontScale(scale)
            compose.waitForIdle()
            compose.onNode(hasText(text(R.string.settings)) and hasClickAction()).assertIsDisplayed()
            compose.onAllNodes(hasText(text(R.string.app_name))).fetchSemanticsNodes()
                .filter { it.layoutInfo.isPlaced }
                .forEach { name ->
                    val layouts = mutableListOf<TextLayoutResult>()
                    name.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
                    assertFalse("cut off at font size $scale", layouts.single().hasVisualOverflow)
                }
        }
    }

    @Test
    fun theScreenReadsInTheDirectionOfTheLanguageWhateverThePhoneUses() {
        val locale = Locale.forLanguageTag(language.tag)
        val rightToLeft = TextUtils.getLayoutDirectionFromLocale(locale) == View.LAYOUT_DIRECTION_RTL
        for (direction in LayoutDirection.entries) {
            phone = DeviceConfigurationOverride.LayoutDirection(direction)
            compose.waitForIdle()
            val name = compose.onNodeWithText(text(R.string.app_name)).getBoundsInRoot()
            val button = compose.onNode(hasText(text(R.string.settings)) and hasClickAction()).getBoundsInRoot()
            assertEquals("phone set to $direction", rightToLeft, button.left < name.left)
        }
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun languages() = AppLanguage.entries.toList()
    }
}
