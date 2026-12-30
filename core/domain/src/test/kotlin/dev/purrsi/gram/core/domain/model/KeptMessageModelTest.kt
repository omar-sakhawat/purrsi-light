package dev.purrsi.gram.core.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/** The kept deleted message and the edit version: their defaults, and a `toString()` that leaves the text out. */
class KeptMessageModelTest {
    @Test
    fun `a kept deleted message keeps who, what and when`() {
        val kept =
            KeptDeletedMessage(
                chatId = 7,
                messageId = 11,
                sender = "Ada",
                text = "See you at five",
                date = 1_000,
                deletedAt = 2_000,
            )

        assertEquals("Ada", kept.sender)
        assertEquals("See you at five", kept.text)
        assertEquals(1_000, kept.date)
        assertEquals(2_000, kept.deletedAt)
    }

    @Test
    fun `defaults are empty and zero`() {
        val kept = KeptDeletedMessage(chatId = 1, messageId = 2)
        val version = MessageEditVersion(chatId = 1, messageId = 2)

        assertEquals("", kept.sender)
        assertEquals("", kept.text)
        assertEquals(0, kept.date)
        assertEquals("", version.text)
        assertEquals(0, version.editedAt)
    }

    @Test
    fun `toString leaves the text and the sender out`() {
        val kept = KeptDeletedMessage(chatId = 7, messageId = 11, sender = "Ada", text = "secret plans")
        val version = MessageEditVersion(chatId = 7, messageId = 11, text = "older secret")

        assertFalse("secret" in kept.toString())
        assertFalse("Ada" in kept.toString())
        assertFalse("secret" in version.toString())
    }
}
