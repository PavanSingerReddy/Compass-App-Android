package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Assamese wording. It must stay as it is, whichever other languages are added. */
class AssameseTextTest {

    private val texts = StringFiles.read(AppLanguage.ASSAMESE)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "উত্তৰ",
        "direction_north_east" to "উত্তৰ-পূব",
        "direction_east" to "পূব",
        "direction_south_east" to "দক্ষিণ-পূব",
        "direction_south" to "দক্ষিণ",
        "direction_south_west" to "দক্ষিণ-পশ্চিম",
        "direction_west" to "পশ্চিম",
        "direction_north_west" to "উত্তৰ-পশ্চিম",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "কম্পাছ",
        "your_direction" to "আপোনাৰ দিশ",
        "degrees" to "ডিগ্ৰী",
        "calibration" to "কেলিব্ৰেচন",
        "settings" to "ছেটিং",
        "how_to_use" to "ব্যৱহাৰৰ নিয়ম",
        "move_your_phone" to "ফ’নটো ঘূৰাওক",
        "status_good" to "ভাল সঠিকতা",
        "status_fair" to "মধ্যম সঠিকতা",
        "status_low" to "কম সঠিকতা",
        "status_needs_calibration" to "কেলিব্ৰেচনৰ দৰকাৰ",
        "status_interference" to "চুম্বকীয় বাধা আছে",
        "sensor_missing" to "দৰকাৰী ছেন্সৰ নাই",
        "calibration_done" to "বুজি পালোঁ",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
