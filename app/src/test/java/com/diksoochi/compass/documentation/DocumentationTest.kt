package com.diksoochi.compass.documentation

import com.diksoochi.compass.localization.StringFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Catches documents that no longer match the project, in everything a test can check: files, links,
 * versions and tuning values. Whether an explanation is still right, only a reader can tell; see
 * "Keep the documentation true" in AGENTS.md.
 */
class DocumentationTest {

    private val root = File("..")
    private val readme = File(root, "README.md").readText()
    private val architecture = File(root, "ARCHITECTURE.md").readText()

    private val kotlinFiles = listOf("main", "test", "androidTest")
        .flatMap { File("src/$it/java").walk() }
        .filter { it.extension == "kt" }

    @Test
    fun `every Kotlin file is described in ARCHITECTURE`() {
        val missing = kotlinFiles.map { it.name }
            // The agreed wording has one test in each edition, named after its language.
            .filterNot { it.endsWith("TextTest.kt") }
            .filterNot { "`$it`" in architecture }
        assertEquals("Add these files to ARCHITECTURE.md", emptyList<String>(), missing)
    }

    @Test
    fun `every Kotlin file that is mentioned exists`() {
        val existing = kotlinFiles.map { it.name }.toSet()
        val mentioned = Regex("""\b\w+\.kt\b""").findAll(readme + architecture).map { it.value }.toSet()
        assertEquals("These files are gone", emptySet<String>(), mentioned - existing)
    }

    @Test
    fun `links lead somewhere`() {
        val documents = listOf("README.md", "ARCHITECTURE.md", "AGENTS.md", "docs/MULTILINGUAL_ARCHITECTURE.md")
        val dead = documents.map { File(root, it) }.flatMap { document ->
            Regex("""]\(([^)\s]+)\)""").findAll(document.readText()).map { it.groupValues[1] }
                .filterNot { it.startsWith("http") }
                .filterNot { link ->
                    val path = link.substringBefore('#')
                    val target = if (path.isEmpty()) document else File(document.parentFile, path)
                    target.exists() && ('#' !in link || link.substringAfter('#') in anchors(target))
                }
                .map { "${document.name}: $it" }
        }
        assertEquals("Dead links", emptyList<String>(), dead)
    }

    @Test
    fun `versions in README match the build`() {
        val catalog = File(root, "gradle/libs.versions.toml").readText()
        val wrapper = File(root, "gradle/wrapper/gradle-wrapper.properties").readText()
        val build = File("build.gradle.kts").readText()
        fun find(pattern: String, text: String) = Regex(pattern).find(text)!!.groupValues[1]

        val expected = mapOf(
            "Android Gradle Plugin" to find("""agp = "(.+?)"""", catalog),
            "Kotlin" to find("""kotlin = "(.+?)"""", catalog),
            "Compose BOM" to find("""composeBom = "(.+?)"""", catalog),
            "Gradle" to find("""gradle-(.+?)-bin""", wrapper),
            "Compile and target SDK" to find("""targetSdk = (\d+)""", build),
            "Oldest Android" to "API " + find("""minSdk = (\d+)""", build),
        )
        val rows = tableRows(readme).associate { it[0] to it[1] }
        expected.forEach { (name, version) ->
            assertTrue("README.md, $name: $version expected, found ${rows[name]}", version in rows[name].orEmpty())
        }
    }

    @Test
    fun `tuning values in ARCHITECTURE match the code`() {
        val rows = tableRows(architecture.substringAfter("\n### Tuning values\n").substringBefore("\n## "))
            .filter { it.size >= 3 && it[2].endsWith(".kt`") }
        assertTrue("The table of tuning values was not found", rows.size > 10)
        rows.forEach { (name, value, file) ->
            val code = kotlinFiles.find { it.name == file.trim('`') }?.readText().orEmpty()
            val definition = Regex("""\b${name.trim('`')}\b[^=\n]*= *${Regex.escape(value.trim('`'))}(?![\w.])""")
            assertTrue("ARCHITECTURE.md: $name is no longer $value in $file", definition.containsMatchIn(code))
        }
    }

    /** The other apps are on other branches, so this relies on the table that all branches share. */
    @Test
    fun `every app has a name of its own`() {
        // Some rows add a remark, such as "the default branch".
        fun branchIn(cell: String) = cell.trim('`').takeWhile { it.isLetter() || it == '/' }
        val apps = tableRows(File(root, "docs/MULTILINGUAL_ARCHITECTURE.md").readText())
            .filter { it[0].startsWith("`feature/") }
            .associate { branchIn(it[0]) to it[1] }
        assertTrue("The table of apps was not found", apps.size > 10)
        val shared = apps.entries.groupBy({ it.value }, { it.key }).filterValues { it.size > 1 }
        assertEquals("Apps with the same name", emptyMap<String, List<String>>(), shared)

        val branch = branchIn(tableRows(readme).first { it[0] == "Git branch" }[1])
        assertEquals("Name of $branch in the guide", StringFiles.editionName, apps[branch])
        assertTrue("Google Play allows 30 characters", StringFiles.editionName.length <= 30)
    }

    private fun tableRows(markdown: String): List<List<String>> =
        markdown.lines().filter { it.startsWith("|") }.map { row -> row.trim('|').split("|").map(String::trim) }

    /** Headings as GitHub turns them into link targets. */
    private fun anchors(document: File): Set<String> =
        document.readLines().filter { it.startsWith("#") }.map { heading ->
            heading.trimStart('#').trim().lowercase()
                .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '_' }
                .replace(' ', '-')
        }.toSet()
}
