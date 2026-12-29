package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Bengali wording. It must stay as it is, whichever other languages are added. */
class BengaliTextTest {

    private val texts = StringFiles.read(AppLanguage.BENGALI)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "উত্তর",
        "direction_north_east" to "উত্তর-পূর্ব",
        "direction_east" to "পূর্ব",
        "direction_south_east" to "দক্ষিণ-পূর্ব",
        "direction_south" to "দক্ষিণ",
        "direction_south_west" to "দক্ষিণ-পশ্চিম",
        "direction_west" to "পশ্চিম",
        "direction_north_west" to "উত্তর-পশ্চিম",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "কম্পাস",
        "your_direction" to "আপনার দিক",
        "degrees" to "ডিগ্রি",
        "calibration" to "ক্যালিব্রেশন",
        "settings" to "সেটিংস",
        "how_to_use" to "ব্যবহারবিধি",
        "move_your_phone" to "ফোনটি নাড়ান",
        "status_good" to "নির্ভুলতা ভালো",
        "status_fair" to "নির্ভুলতা মাঝারি",
        "status_low" to "নির্ভুলতা কম",
        "status_needs_calibration" to "ক্যালিব্রেশন দরকার",
        "status_interference" to "চুম্বকের বাধা রয়েছে",
        "sensor_missing" to "প্রয়োজনীয় সেন্সর নেই",
        "calibration_done" to "বুঝেছি",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
