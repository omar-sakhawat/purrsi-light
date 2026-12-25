package dev.purrsi.gram.core.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The hidden chat model: safe to log, and it carries its chat and moment. */
class HiddenChatModelTest {
    @Test
    fun toStringCarriesTheChatOnly() {
        val hidden = HiddenChat(chatId = 9, hiddenAt = 123_456)
        val text = hidden.toString()
        assertTrue(text.contains("chatId=9"))
        assertFalse(text.contains("123456"), "the moment stays out of toString: $text")
    }

    @Test
    fun defaultsItsMomentToZero() {
        assertEquals(0, HiddenChat(chatId = 1).hiddenAt)
    }
}
