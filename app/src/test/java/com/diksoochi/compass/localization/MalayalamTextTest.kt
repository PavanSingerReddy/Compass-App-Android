package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Malayalam wording. It must stay as it is, whichever other languages are added. */
class MalayalamTextTest {

    private val texts = StringFiles.read(AppLanguage.MALAYALAM)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "വടക്ക്",
        "direction_north_east" to "വടക്കുകിഴക്ക്",
        "direction_east" to "കിഴക്ക്",
        "direction_south_east" to "തെക്കുകിഴക്ക്",
        "direction_south" to "തെക്ക്",
        "direction_south_west" to "തെക്കുപടിഞ്ഞാറ്",
        "direction_west" to "പടിഞ്ഞാറ്",
        "direction_north_west" to "വടക്കുപടിഞ്ഞാറ്",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "വടക്കുനോക്കി",
        "your_direction" to "നിങ്ങളുടെ ദിശ",
        "degrees" to "ഡിഗ്രി",
        "calibration" to "കാലിബ്രേഷൻ",
        "settings" to "ക്രമീകരണം",
        "how_to_use" to "സഹായം",
        "move_your_phone" to "ഫോൺ ചലിപ്പിക്കുക",
        "status_good" to "നല്ല കൃത്യത",
        "status_fair" to "ഇടത്തരം കൃത്യത",
        "status_low" to "കുറഞ്ഞ കൃത്യത",
        "status_needs_calibration" to "കാലിബ്രേഷൻ വേണം",
        "status_interference" to "കാന്തിക തടസ്സമുണ്ട്",
        "sensor_missing" to "ആവശ്യമായ സെൻസർ ഇല്ല",
        "calibration_done" to "മനസ്സിലായി",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
