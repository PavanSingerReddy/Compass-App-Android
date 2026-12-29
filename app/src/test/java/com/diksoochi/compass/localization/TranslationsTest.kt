package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import com.diksoochi.compass.data.Edition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Rules every language must meet. A new language is covered as soon as it is added to [AppLanguage]. */
class TranslationsTest {

    private val english = StringFiles.read(AppLanguage.ENGLISH)
    private val translations = (AppLanguage.entries - AppLanguage.ENGLISH).associateWith(StringFiles::read)

    @Test
    fun `every language has every text and nothing extra`() {
        val expected = english.keys.withoutQuantity()
        translations.forEach { (language, texts) ->
            assertEquals("$language", expected, texts.keys.withoutQuantity())
            texts.forEach { (name, text) -> assertTrue("$language $name is empty", text.isNotBlank()) }
        }
    }

    @Test
    fun `the app has the same name on the launcher and inside`() {
        assertEquals(StringFiles.editionName, translations.getValue(Edition.defaultLanguage)["app_name"])
    }

    @Test
    fun `placeholders survive translation`() {
        translations.forEach { (language, texts) ->
            texts.forEach { (name, text) ->
                val original = english[name] ?: english.getValue(name.substringBefore('#') + "#other")
                assertEquals("$language $name", original.placeholders(), text.placeholders())
            }
        }
    }

    @Test
    fun `each file is written in one Indian script and nothing is left in English`() {
        translations.forEach { (language, texts) ->
            val scripts = texts.values.flatMap { it.indianScripts() }.toSet()
            assertEquals("$language mixes scripts: $scripts", 1, scripts.size)
            // The subtitle is deliberately English in every edition.
            (texts - "app_subtitle").forEach { (name, text) ->
                assertTrue("$language $name is not translated: $text", text.indianScripts().isNotEmpty())
            }
        }
        english.forEach { (name, text) -> assertTrue("English $name: $text", text.indianScripts().isEmpty()) }
    }

    @Test
    fun `the eight directions have eight different names`() {
        (translations + (AppLanguage.ENGLISH to english)).forEach { (language, texts) ->
            val names = texts.filterKeys { it.startsWith("direction_") && it != "direction_alerts" }.values
            assertEquals("$language", 8, names.size)
            assertEquals("$language", 8, names.toSet().size)
        }
    }

    @Test
    fun `every translation folder belongs to a language that can be chosen`() {
        val folders = StringFiles.resources.listFiles().orEmpty()
            .filter { it.name.startsWith("values") && File(it, "strings.xml").exists() }
            .map { it.name }
        assertEquals(AppLanguage.entries.map(StringFiles::folderOf).toSet(), folders.toSet())
    }

    @Test
    fun `each app offers its own language first, then English, and nothing else`() {
        assertNotEquals(AppLanguage.ENGLISH, Edition.defaultLanguage)
        assertEquals(listOf(Edition.defaultLanguage, AppLanguage.ENGLISH), Edition.languages)
        assertEquals(Edition.languages.toSet(), AppLanguage.entries.toSet())
        AppLanguage.entries.forEach { assertNotEquals(it, it.companion) }
    }

    @Test
    fun `no text in an Indian script is written in Kotlin code`() {
        val offenders = File("src/main/java").walk().filter { it.extension == "kt" }.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                val code = line.trim()
                val isComment = code.startsWith("//") || code.startsWith("*") || code.startsWith("/*")
                if (!isComment && code.indianScripts().isNotEmpty()) "${file.name}:${index + 1}" else null
            }
        }.toList()
        assertEquals(emptyList<String>(), offenders)
    }

    private fun Set<String>.withoutQuantity() = map { it.substringBefore('#') }.toSet()

    private fun String.placeholders() = Regex("""%\d\$[a-z]""").findAll(this).map { it.value }.toSortedSet()

    private fun String.indianScripts(): Set<Character.UnicodeScript> =
        codePoints().toArray().map { Character.UnicodeScript.of(it) }.toSet() - NEUTRAL

    private companion object {
        val NEUTRAL = setOf(
            Character.UnicodeScript.LATIN, Character.UnicodeScript.COMMON, Character.UnicodeScript.INHERITED,
        )
    }
}
