package dev.purrsi.gram.core.domain.text

import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.TextEntity
import dev.purrsi.gram.core.domain.model.TextEntityType
import kotlinx.collections.immutable.persistentListOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * The compose box's typed markup and the continuation split: `||spoiler||` and its friends become entities,
 * unclosed markers stay literal, and a too-long text goes out as several messages that share its formatting.
 */
class TypedMarkupTest {
    @Test
    fun `every typed marker becomes its entity`() {
        val parsed = FormattedText("a **b** __c__ ~~d~~ ||e|| `f` *g*", persistentListOf()).withTypedMarkup()

        assertEquals("a b c d e f g", parsed.text)
        assertEquals(
            listOf(
                TextEntity(2, 1, TextEntityType.Bold),
                TextEntity(4, 1, TextEntityType.Underline),
                TextEntity(6, 1, TextEntityType.Strikethrough),
                TextEntity(8, 1, TextEntityType.Spoiler),
                TextEntity(10, 1, TextEntityType.Code),
                TextEntity(12, 1, TextEntityType.Italic),
            ),
            parsed.entities,
        )
    }

    @Test
    fun `a fenced block keeps its lines`() {
        val parsed = FormattedText("```\nval x = 1\n```", persistentListOf()).withTypedMarkup()

        assertEquals("\nval x = 1\n", parsed.text)
        assertEquals(listOf(TextEntity(0, 11, TextEntityType.Pre)), parsed.entities)
    }

    @Test
    fun `an unclosed marker stays literal`() {
        val parsed = FormattedText("2 ** 3 and ||open", persistentListOf()).withTypedMarkup()

        assertEquals("2 ** 3 and ||open", parsed.text)
        assertEquals(emptyList<TextEntity>(), parsed.entities)
    }

    @Test
    fun `empty pairs stay literal`() {
        val parsed = FormattedText("|||| ****", persistentListOf()).withTypedMarkup()

        assertEquals("|||| ****", parsed.text)
        assertEquals(emptyList<TextEntity>(), parsed.entities)
    }

    @Test
    fun `text that already carries entities is left alone`() {
        val rich = FormattedText("**b**", persistentListOf(TextEntity(0, 5, TextEntityType.Code)))

        assertEquals(rich, rich.withTypedMarkup())
    }

    @Test
    fun `emoji before a marker keep the offsets right`() {
        val parsed = FormattedText("\uD83D\uDE42**b**", persistentListOf()).withTypedMarkup()

        assertEquals("\uD83D\uDE42b", parsed.text)
        assertEquals(listOf(TextEntity(2, 1, TextEntityType.Bold)), parsed.entities)
    }

    @Test
    fun `a short text is one part`() {
        val one = FormattedText("hello", persistentListOf())

        assertEquals(listOf(one), one.splitForSending())
    }

    @Test
    fun `a long text splits into continuations at the last space`() {
        val long = FormattedText("aaaa bbbb cccc dddd", persistentListOf())

        assertEquals(listOf("aaaa bbbb", "cccc dddd"), long.splitForSending(limit = 10).map { it.text })
    }

    @Test
    fun `entities crossing a cut continue in the next part`() {
        val long = FormattedText("aaaa bbbb cccc", persistentListOf(TextEntity(0, 14, TextEntityType.Bold)))

        val parts = long.splitForSending(limit = 10)

        assertEquals(listOf(TextEntity(0, 9, TextEntityType.Bold)), parts[0].entities)
        assertEquals(listOf(TextEntity(0, 4, TextEntityType.Bold)), parts[1].entities)
    }

    @Test
    fun `a word longer than a part is cut through`() {
        val long = FormattedText("abcdefghij", persistentListOf())

        assertEquals(listOf("abcd", "efgh", "ij"), long.splitForSending(limit = 4).map { it.text })
    }
}
