package dev.purrsi.gram.detekt

import io.gitlab.arturbosch.detekt.api.Finding
import io.gitlab.arturbosch.detekt.test.assertThat
import io.gitlab.arturbosch.detekt.test.lint
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.writeText
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.ValueSource

/** [PurrsiGlobalScope], [PurrsiRunBlocking], [PurrsiComposedModifier] and [PurrsiSubcomposeAsyncImage]. */
class PurrsiBannedNameTest {
    @TempDir
    lateinit var projectDir: Path

    private fun lint(
        rule: PurrsiBannedName,
        code: String,
        path: String = DATA_SOURCE,
    ): List<Finding> {
        val file = projectDir.resolve(path).createParentDirectories()
        file.writeText(code.trimIndent())
        return rule.lint(file)
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("banned")
    fun `reports a banned name in production code`(
        id: String,
        rule: PurrsiBannedName,
        code: String,
    ) {
        val findings = lint(rule, code)

        assertThat(findings).singleElement()
        assertEquals(id, findings.single().id)
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("banned")
    fun `allows a banned name in tests`(
        id: String,
        rule: PurrsiBannedName,
        code: String,
    ) {
        assertThat(lint(rule, code, path = "core/data/src/test/kotlin/dev/purrsi/gram/RepositoryTest.kt"))
            .isEmpty()
        assertThat(lint(rule, code, path = "app/src/testFoss/kotlin/dev/purrsi/gram/ServiceTest.kt")).isEmpty()
        assertThat(lint(rule, code, path = "app/src/androidTest/kotlin/dev/purrsi/gram/FlowTest.kt")).isEmpty()
    }

    @ParameterizedTest
    @ValueSource(strings = [FEATURE_SOURCE, "app/src/gms/kotlin/dev/purrsi/gram/push/Service.kt", DATA_SOURCE])
    fun `checks every production source set`(path: String) {
        assertThat(lint(PurrsiRunBlocking(), "fun read() = runBlocking { 1 }", path)).singleElement()
    }

    @Test
    fun `reports an import that renames a banned name, whose uses no longer say it`() {
        val code =
            """
            import kotlinx.coroutines.runBlocking as block
            import kotlinx.coroutines.GlobalScope as AppScope

            fun read() = block { 1 }
            fun start() = AppScope.launch { }
            """

        assertThat(lint(PurrsiRunBlocking(), code)).singleElement()
        assertThat(lint(PurrsiGlobalScope(), code)).singleElement()
    }

    @Test
    fun `tells a source set by its own folder, wherever the project sits`() {
        val code = "fun read() = runBlocking { 1 }"
        val inTests = "work/src/app/core/data/src/test/kotlin/dev/purrsi/gram/RepositoryTest.kt"
        val inProduction = "src/testing/app/core/data/src/main/kotlin/dev/purrsi/gram/Repository.kt"

        assertThat(lint(PurrsiRunBlocking(), code, path = inTests)).isEmpty()
        assertThat(lint(PurrsiRunBlocking(), code, path = inProduction)).singleElement()
    }

    @Test
    fun `reports a qualified call`() {
        val findings = lint(PurrsiRunBlocking(), "fun read() = kotlinx.coroutines.runBlocking { 1 }")

        assertThat(findings).singleElement()
    }

    @Test
    fun `reports GlobalScope wherever it is named, not its import`() {
        val code =
            """
            import kotlinx.coroutines.GlobalScope

            val scope = GlobalScope
            fun start() = GlobalScope.launch { }
            """

        assertEquals(2, lint(PurrsiGlobalScope(), code).size)
    }

    @Test
    fun `allows other names that only look alike`() {
        val code =
            """
            fun composedTitle(parts: List<String>) = parts.joinToString()
            val composed = composedTitle(listOf("a"))
            fun read(block: () -> Int) = block()
            val image = AsyncImage(model = url, contentDescription = null)
            """

        listOf(PurrsiComposedModifier(), PurrsiRunBlocking(), PurrsiSubcomposeAsyncImage()).forEach {
            assertThat(lint(it, code)).isEmpty()
        }
    }

    @Test
    fun `a commented suppression keeps a call that must block`() {
        val code =
            """
            // The caller's thread must have the result before it returns.
            @Suppress("PurrsiRunBlocking")
            fun onMessage() = runBlocking { 1 }
            """

        assertThat(lint(PurrsiRunBlocking(), code)).isEmpty()
    }

    @Test
    fun `the message says what to do instead`() {
        val message = lint(PurrsiComposedModifier(), "val m = Modifier.composed { this }").single().message

        assertTrue(message.startsWith("`composed` "), message)
        assertTrue(message.endsWith("write a Modifier.Node."), message)
    }

    private companion object {
        const val FEATURE_SOURCE = "feature/chat/src/main/kotlin/dev/purrsi/gram/feature/chat/ChatScreen.kt"
        const val DATA_SOURCE = "core/data/src/main/kotlin/dev/purrsi/gram/core/data/Repository.kt"

        @JvmStatic
        fun banned(): List<Arguments> =
            listOf(
                Arguments.of("PurrsiGlobalScope", PurrsiGlobalScope(), "fun start() = GlobalScope.launch { }"),
                Arguments.of("PurrsiRunBlocking", PurrsiRunBlocking(), "fun read() = runBlocking { 1 }"),
                Arguments.of(
                    "PurrsiComposedModifier",
                    PurrsiComposedModifier(),
                    "fun Modifier.pressed() = composed { this }",
                ),
                Arguments.of(
                    "PurrsiSubcomposeAsyncImage",
                    PurrsiSubcomposeAsyncImage(),
                    "@Composable fun Photo(url: String) = SubcomposeAsyncImage(model = url, contentDescription = null)",
                ),
            )
    }
}
