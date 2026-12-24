package dev.purrsi.gram.core.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The kept view-once media model: safe to log, and its defaults are a photo. */
class KeptMediaModelTest {
    @Test
    fun toStringLeavesThePathOut() {
        val media =
            KeptMedia(
                chatId = 7,
                messageId = 9,
                sender = "Ana",
                isVideo = true,
                path = "/data/kept-media/x.mp4",
                keptAt = 1,
            )
        val text = media.toString()
        assertTrue(text.contains("chatId=7"))
        assertTrue(text.contains("isVideo=true"))
        assertFalse(text.contains("kept-media"), "the path must stay out of toString: $text")
        assertFalse(text.contains("Ana"), "the sender must stay out of toString: $text")
    }

    @Test
    fun defaultsToAnEmptyPhoto() {
        val media = KeptMedia(chatId = 1, messageId = 2)
        assertEquals("", media.sender)
        assertFalse(media.isVideo)
        assertEquals("", media.path)
        assertEquals(0, media.keptAt)
    }
}
