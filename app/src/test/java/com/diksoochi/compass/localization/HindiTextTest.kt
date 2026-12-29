package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Hindi wording. It must stay as it is, whichever other languages are added. */
class HindiTextTest {

    private val texts = StringFiles.read(AppLanguage.HINDI)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "उत्तर",
        "direction_north_east" to "उत्तर-पूर्व",
        "direction_east" to "पूर्व",
        "direction_south_east" to "दक्षिण-पूर्व",
        "direction_south" to "दक्षिण",
        "direction_south_west" to "दक्षिण-पश्चिम",
        "direction_west" to "पश्चिम",
        "direction_north_west" to "उत्तर-पश्चिम",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "दिशासूचक",
        "app_subtitle" to "Hindi Compass",
        "your_direction" to "आपकी दिशा",
        "degrees" to "डिग्री",
        "sensor_status" to "सेंसर की स्थिति",
        "calibration" to "कैलिब्रेशन",
        "settings" to "सेटिंग्स",
        "how_to_use" to "इस्तेमाल कैसे करें?",
        "move_your_phone" to "फ़ोन को हिलाएँ",
        "status_interference" to "चुंबकीय बाधा का पता चला",
        "sensor_missing" to "सेंसर उपलब्ध नहीं है",
        "calibration_instruction" to "अपने फ़ोन को हवा में धीरे-धीरे 8 के आकार में घुमाएँ।",
        "calibration_done" to "समझ गया",
        "about_description" to "आपको सही दिशा दिखाने वाला एक सरल और उपयोगी दिशासूचक।",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
