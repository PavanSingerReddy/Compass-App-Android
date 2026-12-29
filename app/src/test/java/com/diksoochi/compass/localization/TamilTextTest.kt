package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

/** The agreed Tamil wording. It must stay as it is, whichever other languages are added. */
class TamilTextTest {

    private val texts = StringFiles.read(AppLanguage.TAMIL)

    @Test
    fun directions() = assertTexts(
        "direction_north" to "வடக்கு",
        "direction_north_east" to "வடகிழக்கு",
        "direction_east" to "கிழக்கு",
        "direction_south_east" to "தென்கிழக்கு",
        "direction_south" to "தெற்கு",
        "direction_south_west" to "தென்மேற்கு",
        "direction_west" to "மேற்கு",
        "direction_north_west" to "வடமேற்கு",
    )

    @Test
    fun mainWords() = assertTexts(
        "app_name" to "திசைகாட்டி",
        "app_subtitle" to "Tamil Compass",
        "your_direction" to "உங்கள் திசை",
        "degrees" to "டிகிரி",
        "calibration" to "சரிசெய்தல்",
        "settings" to "அமைப்புகள்",
        "how_to_use" to "உதவி",
        "move_your_phone" to "ஃபோனை நகர்த்துங்கள்",
        "status_good" to "நல்ல துல்லியம்",
        "status_fair" to "மிதமான துல்லியம்",
        "status_low" to "குறைந்த துல்லியம்",
        "status_needs_calibration" to "திசைகாட்டியைச் சரிசெய்யவும்",
        "status_interference" to "காந்த இடையூறு உள்ளது",
        "sensor_missing" to "தேவையான சென்சார் இல்லை",
        "calibration_done" to "சரி, புரிந்தது",
    )

    private fun assertTexts(vararg expected: Pair<String, String>) =
        expected.forEach { (name, text) -> assertEquals(name, text, texts[name]) }
}
