package dev.purrsi.gram

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * A translation may only cover names the default `values` files declare, and only names that are translatable: a
 * `values-fa` entry for a `translatable="false"` name fails the build with lint ExtraTranslation, while a name with
 * no fa counterpart shows English instead of Persian (docs/TRANSLATING.md: fa ships at 100%).
 *
 * Walks every `res/values` and `res/values-fa` directory in the repo (skipping `build/` output), so new modules
 * cannot silently ship untranslated or over-translated strings.
 */
class FaTranslationCoverageTest {
    private val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }

    @Test
    fun `every translatable default string has a fa translation and fa adds nothing extra`() {
        val root = repoRoot()
        val default = mutableMapOf<String, MutableSet<String>>()
        val fa = mutableMapOf<String, MutableSet<String>>()
        root
            .walkTopDown()
            .filter { it.isDirectory && it.name == "res" && !it.invariantSeparatorsPath.contains("/build/") }
            .forEach { res ->
                File(res, "values").takeIf { it.isDirectory }?.let { collect(it, default) }
                File(res, "values-fa").takeIf { it.isDirectory }?.let { collect(it, fa) }
            }
        assertTrue("no values directory found under $root", default.isNotEmpty())

        val translatable = default.filterValues { "translatable=false" !in it }.keys
        // Set.filter returns a List in Kotlin, and assertEquals against a Set rejects non-Sets even when empty.
        val missing = translatable.filter { it !in fa }.toSet()
        val noFa = "names present in values but missing from values-fa (each shows English in the Persian UI)"
        assertEquals(noFa, emptySet<String>(), missing)

        val extra = fa.keys - default.keys
        val noEn = "names present in values-fa but absent from values: they fail lint ExtraTranslation"
        assertEquals(noEn, emptySet<String>(), extra)
    }

    // The Gradle test working directory is this module's directory, not the repository root.
    private fun repoRoot(): File =
        generateSequence(File(".").canonicalFile) { it.parentFile }
            .firstOrNull { it.resolve(".git").exists() }
            ?: error("repository root not found from ${File(".").canonicalPath}")

    private fun collect(
        dir: File,
        into: MutableMap<String, MutableSet<String>>,
    ) {
        val files = dir.listFiles { file -> file.isFile && file.extension == "xml" } ?: return
        for (file in files.sortedBy { it.name }) {
            addFile(file, into)
        }
    }

    private fun addFile(
        file: File,
        into: MutableMap<String, MutableSet<String>>,
    ) {
        val nodes = parse(file).childNodes
        var index = 0
        while (index < nodes.length) {
            val node = nodes.item(index)
            index++
            if (node !is Element || !node.isTranslatable()) continue
            if (node.localName == "string" || node.localName == "plurals") record(into, node)
        }
    }

    private fun parse(file: File): Element = factory.newDocumentBuilder().parse(file).documentElement

    private fun record(
        into: MutableMap<String, MutableSet<String>>,
        node: Element,
    ) {
        val name = node.getAttribute("name")
        val kinds = into.getOrPut(name) { mutableSetOf() }
        kinds += node.localName
    }

    private fun Element.isTranslatable(): Boolean {
        var index = 0
        while (index < attributes.length) {
            val attribute = attributes.item(index)
            index++
            if (attribute.localName == "translatable") return attribute.nodeValue != "false"
        }
        return true
    }
}
