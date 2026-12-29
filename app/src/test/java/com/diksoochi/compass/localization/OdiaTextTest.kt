package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Odia wording. It must stay as it is, whichever other languages are added. */
class OdiaTextTest {

    private val texts = StringFiles.read(AppLanguage.ODIA)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "ଉତ୍ତର",
        "direction_north_east" to "ଉତ୍ତର-ପୂର୍ବ",
        "direction_east" to "ପୂର୍ବ",
        "direction_south_east" to "ଦକ୍ଷିଣ-ପୂର୍ବ",
        "direction_south" to "ଦକ୍ଷିଣ",
        "direction_south_west" to "ଦକ୍ଷିଣ-ପଶ୍ଚିମ",
        "direction_west" to "ପଶ୍ଚିମ",
        "direction_north_west" to "ଉତ୍ତର-ପଶ୍ଚିମ",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "କମ୍ପାସ",
        "your_direction" to "ଆପଣଙ୍କ ଦିଗ",
        "degrees" to "ଡିଗ୍ରୀ",
        "calibration" to "କ୍ୟାଲିବ୍ରେସନ୍",
        "settings" to "ସେଟିଂସ୍",
        "how_to_use" to "ବ୍ୟବହାର ବିଧି",
        "move_your_phone" to "ଫୋନକୁ ଘୁରାନ୍ତୁ",
        "status_good" to "ଭଲ ସଠିକତା",
        "status_fair" to "ମଧ୍ୟମ ସଠିକତା",
        "status_low" to "କମ୍ ସଠିକତା",
        "status_needs_calibration" to "କ୍ୟାଲିବ୍ରେସନ୍ ଦରକାର",
        "status_interference" to "ଚୁମ୍ବକୀୟ ବାଧା ଅଛି",
        "sensor_missing" to "ଆବଶ୍ୟକ ସେନ୍ସର ନାହିଁ",
        "calibration_done" to "ବୁଝିଗଲି",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
