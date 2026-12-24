package dev.purrsi.gram.core.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The message effects settings: on by default, sparks first, distinct style ids. */
class MessageEffectsTest {
    @Test
    fun defaultsToEnabledSparks() {
        val settings = MessageEffectsSettings()
        assertTrue(settings.enabled)
        assertEquals(MessageEffectStyle.Sparkle, settings.style)
    }

    @Test
    fun styleIdsAreDistinct() {
        val styles = MessageEffectStyle.entries
        assertEquals(styles.size, styles.map { it.id }.toSet().size)
    }
}
