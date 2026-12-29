package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Sindhi wording. It must stay as it is, whichever other languages are added. */
class SindhiTextTest {

    private val texts = StringFiles.read(AppLanguage.SINDHI)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "उतरु",
        "direction_north_east" to "उतर ओभरु",
        "direction_east" to "ओभरु",
        "direction_south_east" to "ॾखण ओभरु",
        "direction_south" to "ॾखणु",
        "direction_south_west" to "ॾखण ओलहु",
        "direction_west" to "ओलहु",
        "direction_north_west" to "उतर ओलहु",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "क़ुतुबनुमा",
        "your_direction" to "तव्हां जो रुख़ु",
        "degrees" to "डिग्रियूं",
        "calibration" to "कैलिब्रेशन",
        "settings" to "सेटिंगूं",
        "how_to_use" to "मदद",
        "move_your_phone" to "फ़ोन खे घुमायो",
        "status_good" to "रुख़ु सही आहे",
        "status_fair" to "रुख़ु लॻ भॻ सही आहे",
        "status_low" to "रुख़ु पूरो सही नाहे",
        "status_needs_calibration" to "कैलिब्रेशन जी ज़रूरत आहे",
        "status_interference" to "चक़मक़ जी रुकावट",
        "sensor_missing" to "ज़रूरी सेन्सर नाहे",
        "calibration_done" to "समझ में आयो",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
