package com.diksoochi.compass.localization

import com.diksoochi.compass.data.AppLanguage
import org.w3c.dom.Element
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/** Reads the string files as they are in the source tree, so translations are checked without a phone. */
internal object StringFiles {
    val resources = File("src/main/res")

    /** `values/` holds English, the fallback. */
    fun folderOf(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "values" else "values-${Locale.forLanguageTag(language.tag).language}"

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
