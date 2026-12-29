package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Gujarati wording. It must stay as it is, whichever other languages are added. */
class GujaratiTextTest {

    private val texts = StringFiles.read(AppLanguage.GUJARATI)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "ઉત્તર",
        "direction_north_east" to "ઈશાન",
        "direction_east" to "પૂર્વ",
        "direction_south_east" to "અગ્નિ",
        "direction_south" to "દક્ષિણ",
        "direction_south_west" to "નૈઋત્ય",
        "direction_west" to "પશ્ચિમ",
        "direction_north_west" to "વાયવ્ય",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "હોકાયંત્ર",
        "your_direction" to "તમારી દિશા",
        "degrees" to "ડિગ્રી",
        "calibration" to "કેલિબ્રેશન",
        "settings" to "સેટિંગ",
        "how_to_use" to "ઉપયોગની રીત",
        "move_your_phone" to "ફોનને ફેરવો",
        "status_good" to "સારી ચોકસાઈ",
        "status_fair" to "મધ્યમ ચોકસાઈ",
        "status_low" to "ઓછી ચોકસાઈ",
        "status_needs_calibration" to "કેલિબ્રેશન જરૂરી છે",
        "status_interference" to "ચુંબકીય અવરોધ છે",
        "sensor_missing" to "જરૂરી સેન્સર નથી",
        "calibration_done" to "સમજાઈ ગયું",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
