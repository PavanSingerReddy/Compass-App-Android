package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Santali wording. It must stay as it is, whichever other languages are added. */
class SantaliTextTest {

    private val texts = StringFiles.read(AppLanguage.SANTALI)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "ᱩᱛᱟᱹᱨ",
        "direction_north_east" to "ᱩᱛᱟᱹᱨ-ᱯᱩᱨᱩᱵᱽ",
        "direction_east" to "ᱯᱩᱨᱩᱵᱽ",
        "direction_south_east" to "ᱫᱟᱹᱠᱷᱤᱱ-ᱯᱩᱨᱩᱵᱽ",
        "direction_south" to "ᱫᱟᱹᱠᱷᱤᱱ",
        "direction_south_west" to "ᱫᱟᱹᱠᱷᱤᱱ-ᱯᱟᱪᱷᱤᱢ",
        "direction_west" to "ᱯᱟᱪᱷᱤᱢ",
        "direction_north_west" to "ᱩᱛᱟᱹᱨ-ᱯᱟᱪᱷᱤᱢ",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "ᱠᱚᱢᱯᱟᱥ",
        "your_direction" to "ᱟᱢᱟᱜ ᱱᱟᱠᱷᱟ",
        "degrees" to "ᱰᱤᱜᱽᱨᱤ",
        "calibration" to "ᱠᱮᱞᱤᱵᱽᱨᱮᱥᱚᱱ",
        "settings" to "ᱥᱟᱡᱟᱣ",
        "how_to_use" to "ᱜᱚᱲᱚ",
        "move_your_phone" to "ᱯᱷᱚᱱ ᱦᱤᱞᱟᱣ ᱢᱮ",
        "status_good" to "ᱵᱮᱥ ᱴᱷᱤᱠ",
        "status_fair" to "ᱛᱟᱞᱟ ᱴᱷᱤᱠ",
        "status_low" to "ᱠᱚᱢ ᱴᱷᱤᱠ",
        "status_needs_calibration" to "ᱠᱮᱞᱤᱵᱽᱨᱮᱥᱚᱱ ᱞᱟᱹᱠᱛᱤ",
        "status_interference" to "ᱪᱩᱢᱵᱚᱠ ᱨᱮᱭᱟᱜ ᱵᱟᱫᱷᱟ",
        "sensor_missing" to "ᱞᱟᱹᱠᱛᱤᱭᱟᱱ ᱥᱮᱱᱥᱚᱨ ᱵᱟᱹᱱᱩᱜᱼᱟ",
        "calibration_done" to "ᱵᱩᱡᱷᱟᱹᱣ ᱠᱮᱫᱟ",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
