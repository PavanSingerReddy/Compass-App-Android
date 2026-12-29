package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Punjabi wording. It must stay as it is, whichever other languages are added. */
class PunjabiTextTest {

    private val texts = StringFiles.read(AppLanguage.PUNJABI)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "ਉੱਤਰ",
        "direction_north_east" to "ਉੱਤਰ-ਪੂਰਬ",
        "direction_east" to "ਪੂਰਬ",
        "direction_south_east" to "ਦੱਖਣ-ਪੂਰਬ",
        "direction_south" to "ਦੱਖਣ",
        "direction_south_west" to "ਦੱਖਣ-ਪੱਛਮ",
        "direction_west" to "ਪੱਛਮ",
        "direction_north_west" to "ਉੱਤਰ-ਪੱਛਮ",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "ਦਿਸ਼ਾ ਸੂਚਕ",
        "your_direction" to "ਤੁਹਾਡੀ ਦਿਸ਼ਾ",
        "degrees" to "ਡਿਗਰੀ",
        "calibration" to "ਕੈਲੀਬ੍ਰੇਸ਼ਨ",
        "settings" to "ਸੈਟਿੰਗਾਂ",
        "how_to_use" to "ਵਰਤੋਂ ਦਾ ਤਰੀਕਾ",
        "move_your_phone" to "ਫ਼ੋਨ ਨੂੰ ਘੁਮਾਓ",
        "status_good" to "ਚੰਗੀ ਸਟੀਕਤਾ",
        "status_fair" to "ਦਰਮਿਆਨੀ ਸਟੀਕਤਾ",
        "status_low" to "ਘੱਟ ਸਟੀਕਤਾ",
        "status_needs_calibration" to "ਕੈਲੀਬ੍ਰੇਸ਼ਨ ਦੀ ਲੋੜ ਹੈ",
        "status_interference" to "ਚੁੰਬਕੀ ਰੁਕਾਵਟ ਹੈ",
        "sensor_missing" to "ਲੋੜੀਂਦਾ ਸੈਂਸਰ ਨਹੀਂ ਹੈ",
        "calibration_done" to "ਸਮਝ ਲਿਆ",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
