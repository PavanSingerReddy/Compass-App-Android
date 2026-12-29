package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.w3c.dom.Element
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/** Reads the string files as they are in the source tree, so translations are checked without a phone. */
internal object StringFiles {
    val resources = File("src/main/res")

    /** `values/` holds English, the fallback. A language tag that names a script has it in the folder name too. */
    fun folderOf(language: AppLanguage): String {
        val locale = Locale.forLanguageTag(language.tag)
        return when {
            language == AppLanguage.ENGLISH -> "values"
            locale.script.isEmpty() -> "values-${locale.language}"
            else -> "values-b+${locale.language}+${locale.script}"
        }
    }

    /** The app's name on the launcher. */
    val editionName: String get() = read(File(resources, "values/edition.xml")).getValue("edition_name")

    /** Text by name. A plural contributes one entry for each quantity, named `name#quantity`. */
    fun read(language: AppLanguage): Map<String, String> = read(File(resources, "${folderOf(language)}/strings.xml"))

    private fun read(file: File): Map<String, String> {
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        return buildMap {
            for (element in root.children()) {
                val name = element.getAttribute("name")
                if (element.tagName == "plurals") {
                    element.children().forEach { put("$name#${it.getAttribute("quantity")}", it.textContent) }
                } else {
                    put(name, element.textContent)
                }
            }
        }
    }

    private fun Element.children(): List<Element> =
        (0 until childNodes.length).map(childNodes::item).filterIsInstance<Element>()
}
