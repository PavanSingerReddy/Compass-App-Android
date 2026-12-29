package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Nepali wording. It must stay as it is, whichever other languages are added. */
class NepaliTextTest {

    private val texts = StringFiles.read(AppLanguage.NEPALI)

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
        "app_name" to "नेपाली कम्पास",
        "your_direction" to "तपाईँको दिशा",
        "degrees" to "डिग्री",
        "calibration" to "क्यालिब्रेसन",
        "settings" to "सेटिङ",
        "how_to_use" to "प्रयोग गर्ने तरिका",
        "move_your_phone" to "फोन घुमाउनुहोस्",
        "status_good" to "राम्रो सटीकता",
        "status_fair" to "मध्यम सटीकता",
        "status_low" to "कम सटीकता",
        "status_needs_calibration" to "क्यालिब्रेसन चाहिन्छ",
        "status_interference" to "चुम्बकीय बाधा छ",
        "sensor_missing" to "चाहिने सेन्सर छैन",
        "calibration_done" to "बुझेँ",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
