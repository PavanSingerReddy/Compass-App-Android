package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Telugu wording. It must stay as it is, whichever other languages are added. */
class TeluguTextTest {

    private val texts = StringFiles.read(AppLanguage.TELUGU)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "ఉత్తరం",
        "direction_north_east" to "ఈశాన్యం",
        "direction_east" to "తూర్పు",
        "direction_south_east" to "ఆగ్నేయం",
        "direction_south" to "దక్షిణం",
        "direction_south_west" to "నైరుతి",
        "direction_west" to "పడమర",
        "direction_north_west" to "వాయువ్యం",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "దిక్సూచి",
        "your_direction" to "మీ దిశ",
        "degrees" to "డిగ్రీలు",
        "calibration" to "క్రమాంకనం",
        "settings" to "సెట్టింగులు",
        "how_to_use" to "ఎలా ఉపయోగించాలి?",
        "move_your_phone" to "ఫోన్‌ను కదిలించండి",
        "status_good" to "మంచి ఖచ్చితత్వం",
        "status_fair" to "మధ్యస్థ ఖచ్చితత్వం",
        "status_low" to "తక్కువ ఖచ్చితత్వం",
        "status_needs_calibration" to "క్రమాంకనం అవసరం",
        "status_interference" to "అయస్కాంత జోక్యం ఉంది",
        "sensor_missing" to "సెన్సార్ అందుబాటులో లేదు",
        "calibration_done" to "సరే, అర్థమైంది",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
