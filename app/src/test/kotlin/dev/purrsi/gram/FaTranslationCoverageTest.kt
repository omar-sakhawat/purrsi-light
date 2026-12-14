package dev.purrsi.gram

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Persian (`values-fa`) is this fork's first-class language (`CHANGELOG.md` 1.0.0): every translatable string and
 * plural of the default `values/` files has a `values-fa` counterpart, and `values-fa` holds no name the default
 * locale lacks. The regression it guards: `feature:chat` splits its strings across `strings_*.xml` files whose
 * translations were missing until 2026-12-14, so the pinned bar, polls, topics, export and more fell back to
 * English in the Persian UI.
 */
class FaTranslationCoverageTest {
    @Test
    fun `every translatable string has a Persian translation, and no Persian string is extra`() {
        val root = repoRoot()
        val failures = mutableListOf<String>()
        var checked = 0
        for (values in defaultValuesDirs(root)) {
            val default = stringNames(values)
            val persian = stringNames(File(values.parentFile, "values-fa"))
            val translatable = default.filterValues { it }.keys
            checked += translatable.size
            val missing = translatable - persian.keys
            val extra = persian.keys - default.keys
            val module = values.toRelativeString(root)
            if (missing.isNotEmpty()) failures += "$module: no Persian for ${missing.sorted()}"
            if (extra.isNotEmpty()) failures += "$module: Persian with no default for ${extra.sorted()}"
        }
        assertTrue(failures.isEmpty()) {
            "values-fa must mirror values/ ($checked translatable names checked):\n" + failures.joinToString("\n")
        }
    }

    /** Every `src/main/res/values` directory of the repository, build and VCS directories skipped. */
    private fun defaultValuesDirs(root: File): List<File> =
        root
            .walkTopDown()
            .maxDepth(8)
            .onEnter { it.name !in SKIP }
            .filter {
                it.isDirectory &&
                    it.name == "values" &&
                    it.parentFile?.name == "res" &&
                    it.parentFile?.parentFile?.name == "main"
            }.toList()

    /** The `name` of each `<string>` and `<plurals>` in [dir]'s `strings*.xml`, and whether it is translatable. */
    private fun stringNames(dir: File): Map<String, Boolean> {
        if (!dir.isDirectory) return emptyMap()
        val parser = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        return dir
            .listFiles { file -> file.name.startsWith("strings") && file.name.endsWith(".xml") }
            .orEmpty()
            .sortedBy { it.name }
            .flatMap { file ->
                val resources = parser.parse(file).documentElement
                (0 until resources.length).mapNotNull { index ->
                    val element = resources.item(index) as? Element ?: return@mapNotNull null
                    if (element.tagName != "string" && element.tagName != "plurals") return@mapNotNull null
                    val name = element.getAttribute("name")
                    val translatable = element.getAttribute("translatable") != "false"
                    name to translatable
                }
            }.toMap()
    }

    /** The repository root: the closest ancestor of the working directory with `settings.gradle.kts`. */
    private fun repoRoot(): File {
        var dir = File("").absoluteFile
        while (dir.parentFile != null && !File(dir, "settings.gradle.kts").exists()) dir = dir.parentFile
        require(File(dir, "settings.gradle.kts").exists()) { "No settings.gradle.kts above ${File("").absolutePath}" }
        return dir
    }

    private companion object {
        val SKIP = setOf(".git", "build", ".gradle", ".idea", "node_modules", "snapshots")
    }
}
