package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Kannada wording. It must stay as it is, whichever other languages are added. */
class KannadaTextTest {

    private val texts = StringFiles.read(AppLanguage.KANNADA)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "ಉತ್ತರ",
        "direction_north_east" to "ಈಶಾನ್ಯ",
        "direction_east" to "ಪೂರ್ವ",
        "direction_south_east" to "ಆಗ್ನೇಯ",
        "direction_south" to "ದಕ್ಷಿಣ",
        "direction_south_west" to "ನೈಋತ್ಯ",
        "direction_west" to "ಪಶ್ಚಿಮ",
        "direction_north_west" to "ವಾಯುವ್ಯ",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "ದಿಕ್ಸೂಚಿ",
        "your_direction" to "ನಿಮ್ಮ ದಿಕ್ಕು",
        "degrees" to "ಡಿಗ್ರಿ",
        "calibration" to "ಕ್ಯಾಲಿಬ್ರೇಶನ್",
        "settings" to "ಸೆಟ್ಟಿಂಗ್‌ಗಳು",
        "how_to_use" to "ಬಳಸುವ ವಿಧಾನ",
        "move_your_phone" to "ಫೋನನ್ನು ತಿರುಗಿಸಿ",
        "status_good" to "ಉತ್ತಮ ನಿಖರತೆ",
        "status_fair" to "ಮಧ್ಯಮ ನಿಖರತೆ",
        "status_low" to "ಕಡಿಮೆ ನಿಖರತೆ",
        "status_needs_calibration" to "ಕ್ಯಾಲಿಬ್ರೇಶನ್ ಅಗತ್ಯವಿದೆ",
        "status_interference" to "ಆಯಸ್ಕಾಂತದ ಅಡಚಣೆ ಇದೆ",
        "sensor_missing" to "ಅಗತ್ಯವಾದ ಸೆನ್ಸರ್ ಇಲ್ಲ",
        "calibration_done" to "ಅರ್ಥವಾಯಿತು",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
