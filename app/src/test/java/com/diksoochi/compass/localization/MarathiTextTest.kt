package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Marathi wording. It must stay as it is, whichever other languages are added. */
class MarathiTextTest {

    private val texts = StringFiles.read(AppLanguage.MARATHI)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "उत्तर",
        "direction_north_east" to "ईशान्य",
        "direction_east" to "पूर्व",
        "direction_south_east" to "आग्नेय",
        "direction_south" to "दक्षिण",
        "direction_south_west" to "नैऋत्य",
        "direction_west" to "पश्चिम",
        "direction_north_west" to "वायव्य",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "होकायंत्र",
        "your_direction" to "तुमची दिशा",
        "degrees" to "अंश",
        "calibration" to "कॅलिब्रेशन",
        "settings" to "सेटिंग्ज",
        "how_to_use" to "कसे वापरावे?",
        "move_your_phone" to "फोन हलवा",
        "status_good" to "चांगली अचूकता",
        "status_fair" to "मध्यम अचूकता",
        "status_low" to "कमी अचूकता",
        "status_needs_calibration" to "कॅलिब्रेशन आवश्यक आहे",
        "status_interference" to "चुंबकीय अडथळा आहे",
        "sensor_missing" to "आवश्यक सेन्सर नाही",
        "calibration_done" to "समजले",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
