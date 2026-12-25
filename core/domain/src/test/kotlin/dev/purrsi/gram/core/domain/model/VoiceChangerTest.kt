package dev.purrsi.gram.core.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The voice changer's model: distinct stored ids, and how each effect changes a recording's duration. */
class VoiceChangerTest {
    @Test
    fun `every effect has its own stored id`() {
        val ids = VoiceEffect.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "effect ids must be distinct")
    }

    @Test
    fun `original and echo keep the recorded duration`() {
        assertEquals(12, VoiceEffect.Original.adjustedDuration(12))
        assertEquals(12, VoiceEffect.Echo.adjustedDuration(12))
    }

    @Test
    fun `the chipmunk shortens and the deep voice lengthens`() {
        assertTrue(VoiceEffect.Chipmunk.adjustedDuration(100) < 100, "chipmunk must be shorter")
        assertTrue(VoiceEffect.Deep.adjustedDuration(100) > 100, "deep must be longer")
    }

    @Test
    fun `duration never falls below one second`() {
        assertEquals(1, VoiceEffect.Chipmunk.adjustedDuration(1))
        assertEquals(1, VoiceEffect.Original.adjustedDuration(0))
    }
}
