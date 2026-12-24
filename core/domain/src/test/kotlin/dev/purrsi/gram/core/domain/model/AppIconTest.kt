package dev.purrsi.gram.core.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The launcher icons: five, each with its own id, the default first. */
class AppIconTest {
    @Test
    fun fiveIconsWithDistinctIdsTheDefaultFirst() {
        val icons = AppIcon.entries
        assertEquals(5, icons.size)
        assertEquals(AppIcon.Default, icons.first())
        assertEquals(icons.size, icons.map { it.id }.toSet().size)
        assertTrue(icons.all { it.id == it.id.lowercase() })
    }
}
