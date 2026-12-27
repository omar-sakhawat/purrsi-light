package dev.purrsi.gram.core.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The quick reply model: safe to log, and it carries its text. */
class QuickReplyModelTest {
    @Test
    fun toStringLeavesTheTextOut() {
        val reply = QuickReply(id = 5, text = "see you at five")
        val shown = reply.toString()
        assertTrue(shown.contains("id=5"))
        assertTrue(shown.contains("length=15"))
        assertFalse(shown.contains("five"), "the text must stay out of toString: $shown")
        assertFalse(shown.contains("see"), "the text must stay out of toString: $shown")
    }

    @Test
    fun holdsItsValues() {
        val reply = QuickReply(id = 1, text = "salam")
        assertEquals("salam", reply.text)
    }
}
