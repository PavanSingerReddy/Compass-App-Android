package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Sindhi wording. It must stay as it is, whichever other languages are added. */
class SindhiTextTest {

    private val texts = StringFiles.read(AppLanguage.SINDHI)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "اتر",
        "direction_north_east" to "اتر اوڀر",
        "direction_east" to "اوڀر",
        "direction_south_east" to "ڏکڻ اوڀر",
        "direction_south" to "ڏکڻ",
        "direction_south_west" to "ڏکڻ اولهه",
        "direction_west" to "اولهه",
        "direction_north_west" to "اتر اولهه",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "قطب نما",
        "your_direction" to "توهان جو رخ",
        "degrees" to "درجا",
        "calibration" to "ڪيليبريشن",
        "settings" to "سيٽنگون",
        "how_to_use" to "مدد",
        "move_your_phone" to "فون کي گهمايو",
        "status_good" to "سٺي درستگي",
        "status_fair" to "وچولي درستگي",
        "status_low" to "گهٽ درستگي",
        "status_needs_calibration" to "ڪيليبريشن جي ضرورت آهي",
        "status_interference" to "مقناطيسي رڪاوٽ",
        "sensor_missing" to "ضروري سينسر ناهي",
        "calibration_done" to "سمجهي ويس",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
