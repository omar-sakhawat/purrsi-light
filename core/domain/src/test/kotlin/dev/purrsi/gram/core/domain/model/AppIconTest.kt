package dev.purrsi.gram.core.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** The launcher-icon choices share a stable order, with the manifest-default icon first. */
class AppIconTest {
    @Test
    fun `the five choices put the default icon first`() {
        assertEquals(5, AppIcon.entries.size)
        assertEquals(AppIcon.Default, AppIcon.entries.first())
    }
}
