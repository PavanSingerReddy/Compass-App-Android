package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Maithili wording. It must stay as it is, whichever other languages are added. */
class MaithiliTextTest {

    private val texts = StringFiles.read(AppLanguage.MAITHILI)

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
        "app_name" to "मैथिली कम्पास",
        "your_direction" to "अहाँक दिशा",
        "degrees" to "डिग्री",
        "calibration" to "कैलिब्रेशन",
        "settings" to "सेटिंग",
        "how_to_use" to "उपयोगक तरीका",
        "move_your_phone" to "फोनकेँ घुमाउ",
        "status_good" to "नीक सटीकता",
        "status_fair" to "मध्यम सटीकता",
        "status_low" to "कम सटीकता",
        "status_needs_calibration" to "कैलिब्रेशनक जरूरत अछि",
        "status_interference" to "चुम्बकीय बाधा अछि",
        "sensor_missing" to "जरूरी सेन्सर नहि अछि",
        "calibration_done" to "बुझि गेलहुँ",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
