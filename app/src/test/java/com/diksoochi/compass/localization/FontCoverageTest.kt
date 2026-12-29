package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.util.Locale

/**
 * A letter that a bundled font lacks is taken from whatever the phone has, or shown as an empty box.
 * This finds it without a phone.
 */
class FontCoverageTest {

    @Test
    fun `every bundled font has every letter of every text`() {
        val fonts = File(StringFiles.resources, "font").listFiles().orEmpty().filter { it.extension == "ttf" }
        assertTrue("No fonts found", fonts.isNotEmpty())
        val needed = AppLanguage.entries.flatMap { language ->
            val digits = String.format(Locale.forLanguageTag(language.tag), "%d", 1234567890)
            (StringFiles.read(language).values + digits + "°–").flatMap { it.codePoints().toArray().toList() }
        }.toSet().filterNot { Character.isWhitespace(it) || Character.getType(it) == Character.FORMAT.toInt() }

        fonts.forEach { font ->
            val missing = (needed - charactersIn(font)).map { "U+%04X %s".format(it, Character.getName(it)) }
            assertEquals(font.name, emptyList<String>(), missing)
        }
    }

    /** Reads the font's character map, a table named `cmap` with ranges of characters in format 4. */
    private fun charactersIn(font: File): Set<Int> {
        val data = ByteBuffer.wrap(font.readBytes())
        fun number(at: Int) = data.getShort(at).toInt() and 0xFFFF

        val entry = (0 until number(4)).map { 12 + 16 * it }.first { data.getInt(it) == 0x636D6170 }
        val map = data.getInt(entry + 8)
        val table = (0 until number(map + 2)).map { map + data.getInt(map + 8 + 8 * it) }.first { number(it) == 4 }
        val size = number(table + 6)
        return (0 until size step 2).flatMap { number(table + 16 + size + it)..number(table + 14 + it) }.toSet()
    }
}
