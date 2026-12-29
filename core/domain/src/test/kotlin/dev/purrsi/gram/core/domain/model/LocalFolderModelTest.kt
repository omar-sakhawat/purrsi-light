package dev.purrsi.gram.core.domain.model

import kotlinx.collections.immutable.persistentListOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The local folder model: unlimited by design, safe to log, empty by default. */
class LocalFolderModelTest {
    @Test
    fun defaultsToAnEmptyFolder() {
        val folder = LocalFolder(id = 3, title = "Work")
        assertTrue(folder.chatIds.isEmpty())
        assertEquals(0, folder.size)
    }

    @Test
    fun countsItsChatsAndLeavesNamesOutOfToString() {
        val folder = LocalFolder(id = 4, title = "Secret projects", chatIds = persistentListOf(10L, 20L, 30L))
        assertEquals(3, folder.size)
        val text = folder.toString()
        assertTrue(text.contains("id=4"))
        assertTrue(text.contains("chats=3"))
        assertFalse(text.contains("Secret"), "the title must stay out of toString: $text")
        assertFalse(text.contains("10"), "the chat ids must stay out of toString: $text")
    }
}
