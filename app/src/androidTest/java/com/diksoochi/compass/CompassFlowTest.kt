package com.diksoochi.compass

import android.content.res.Configuration
import android.icu.text.BreakIterator
import android.text.TextUtils
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.LayoutDirection
import androidx.compose.ui.test.SemanticsMatcher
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
import com.diksoochi.compass.ui.language.formatNumber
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
import org.junit.Assert.assertTrue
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

    private fun tapButton(text: String) {
        val button = compose.onNode(hasText(text) and hasClickAction())
        // The buttons at the bottom of a screen are fixed; the others may have to be scrolled to.
        if (generateSequence(button.fetchSemanticsNode()) { it.parent }.any { SemanticsActions.ScrollBy in it.config }) {
            button.performScrollTo()
        }
        button.performClick()
    }

    @Test
    fun allEightDirectionsAreShownInBothLanguagesOfTheScreen() {
        CompassDirection.entries.forEachIndexed { index, direction ->
            val degrees = index * 45
            show(degrees.toFloat())
            val name = text(direction.nameRes)
            compose.onNodeWithText(name).assertIsDisplayed()
            compose.onNodeWithText(text(direction.nameRes, language.companion)).assertIsDisplayed()
            val readAloud = resources(language).getQuantityString(R.plurals.compass_description, degrees)
                .replace("%1\$s", name).replace("%2\$d", language.formatNumber(degrees))
            compose.onNodeWithContentDescription(readAloud).assertIsDisplayed()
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
    fun aSmallPhoneShowsEverythingWithoutScrolling() {
        // As on a 5-inch phone. The status bar and the button bar of the test phone are taken off this height.
        phone = DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 640.dp))
        show(0f)
        for (label in listOf(
            R.string.settings, R.string.direction_north, R.string.status_good, R.string.status_good_detail,
            R.string.calibration, R.string.how_to_use,
        )) {
            val node = compose.onNodeWithText(text(label)).assertIsDisplayed().fetchSemanticsNode()
            assertEquals("cut off: ${text(label)}", node.size.height.toFloat(), node.boundsInRoot.height, 1f)
        }
    }

    @Test
    fun theButtonsAtTheBottomAreVisibleWithoutScrollingWhateverTheTextSize() {
        val smallPhone = DpSize(360.dp, 640.dp)
        val halfTheScreen = DpSize(411.dp, 420.dp)
        val sizes = listOf(1f, 1.15f, 1.3f, 1.5f, 2f).map { smallPhone to it } + (halfTheScreen to 1f)
        for ((size, scale) in sizes) {
            phone = DeviceConfigurationOverride.ForcedSize(size) then DeviceConfigurationOverride.FontScale(scale)
            show(0f)
            compose.onNode(hasText(text(R.string.calibration)) and hasClickAction()).assertIsDisplayed()
            compose.onNode(hasText(text(R.string.how_to_use)) and hasClickAction()).assertIsDisplayed()
            reading.value = CompassReading.SensorMissing
            compose.onNode(hasText(text(R.string.how_to_use)) and hasClickAction()).assertIsDisplayed()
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
                .forEach { assertFalse("cut off at font size $scale", layoutOf(it).hasVisualOverflow) }
        }
    }

    @Test
    fun headingsAndMessagesNeverBreakAWordOnANarrowPhoneInLargeText() {
        phone = DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 800.dp)) then
            DeviceConfigurationOverride.FontScale(2f)
        show(0f, CompassAccuracy.UNRELIABLE)
        assertWordsAreWhole(R.string.status_needs_calibration, R.string.status_needs_calibration_detail)
        show(0f, interference = true)
        assertWordsAreWhole(R.string.status_interference, R.string.status_interference_detail)
        show(0f)
        assertWordsAreWhole(R.string.status_good, R.string.status_good_detail)

        tapButton(text(R.string.how_to_use))
        waitFor(text(R.string.howto_hold_title))
        assertWordsAreWhole(
            R.string.how_to_use, R.string.howto_hold_title, R.string.howto_turn_title, R.string.howto_needle_title,
            R.string.howto_magnet_title, R.string.howto_outdoors_title, R.string.howto_calibrate_title,
        )
        tapButton(text(R.string.back))
        tapButton(text(R.string.calibration))
        waitFor(text(R.string.move_your_phone))
        assertWordsAreWhole(R.string.calibration, R.string.move_your_phone)
        tapButton(text(R.string.back))
        tapButton(text(R.string.settings))
        waitFor(text(R.string.theme))
        assertWordsAreWhole(
            R.string.settings, R.string.language, R.string.theme, R.string.theme_light, R.string.theme_dark,
            R.string.theme_system, R.string.direction_alerts, R.string.haptics, R.string.haptics_detail,
            R.string.sound, R.string.sound_detail, R.string.about,
        )
        tapButton(text(R.string.about))
        waitFor(text(R.string.about_description))
        assertWordsAreWhole(
            R.string.about, R.string.app_name, R.string.about_description, R.string.about_privacy_title,
            R.string.about_north_title,
        )
    }

    private fun layoutOf(node: SemanticsNode): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.single()
    }

    /** Every line has to end where the language allows a line to end. */
    private fun assertWordsAreWhole(@StringRes vararg ids: Int) = ids.forEach { id ->
        val text = text(id)
        val breaks = BreakIterator.getLineInstance(Locale.forLanguageTag(language.tag)).apply { setText(text) }
        val nodes = compose.onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("not on the screen: $text", nodes.isNotEmpty())
        nodes.map(::layoutOf).forEach { layout ->
            for (line in 0 until layout.lineCount) {
                val end = layout.getLineEnd(line)
                assertTrue("broken after \"${text.take(end)}\"", breaks.isBoundary(end))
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

    /** Android chooses the digits, and its versions differ. A test on the computer would not notice. */
    @Test
    fun theDigitsBelongToTheScriptOfTheTextsOrAreLatin() {
        fun readAloud() = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription))
            .fetchSemanticsNodes().flatMap { it.config[SemanticsProperties.ContentDescription] }.joinToString()
        show(45f)
        compose.waitUntil(5_000) { readAloud().any(Char::isDigit) }
        val script = Character.UnicodeBlock.of(text(R.string.app_name).first())
        val foreign = (language.formatNumber(1234567890) + readAloud())
            .filter { it.isDigit() && it !in '0'..'9' && Character.UnicodeBlock.of(it) != script }
        assertEquals("digits of another script", "", foreign)
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun languages() = AppLanguage.entries.toList()
    }
}
