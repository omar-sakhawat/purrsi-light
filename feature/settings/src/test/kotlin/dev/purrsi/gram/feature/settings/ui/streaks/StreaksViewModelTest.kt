package dev.purrsi.gram.feature.settings.ui.streaks

import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatPermissions
import dev.purrsi.gram.core.domain.model.ChatStreak
import dev.purrsi.gram.core.domain.model.ChatType
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StreaksViewModelTest {
    @Test
    fun `regular chat becomes a row without exposing its title in logs`() {
        val row = streakRowOf(ChatStreak(CHAT, days = 4, lastDay = TODAY), chat(), TODAY)!!

        assertEquals("Ada", row.title)
        assertEquals(4, row.days)
        assertTrue(row.isActiveToday)
        assertFalse(row.toString().contains("Ada"))
    }

    @Test
    fun `yesterday remains active but is labeled as yesterday`() {
        val row = streakRowOf(ChatStreak(CHAT, days = 3, lastDay = TODAY - 1), chat(), TODAY)!!

        assertFalse(row.isActiveToday)
    }

    @Test
    fun `secret and missing chats never become rows`() {
        val streak = ChatStreak(CHAT, days = 2, lastDay = TODAY)

        assertNull(streakRowOf(streak, chat(ChatType.Secret(secretChatId = 4, userId = 8)), TODAY))
        assertNull(streakRowOf(streak, null, TODAY))
    }

    @Test
    fun `hidden locked chats are removed before names are resolved`() {
        val visible = ChatStreak(CHAT, days = 2, lastDay = TODAY)
        val locked = ChatStreak(LOCKED, days = 5, lastDay = TODAY)

        assertEquals(listOf(visible), withoutHidden(listOf(locked, visible), setOf(LOCKED)))
    }

    private fun chat(type: ChatType = ChatType.Private(userId = CHAT)) =
        Chat(
            id = CHAT,
            type = type,
            title = "Ada",
            photo = null,
            lastMessage = null,
            positions = persistentListOf(),
            unreadCount = 0,
            unreadMentionCount = 0,
            unreadReactionCount = 0,
            lastReadInboxMessageId = 0,
            lastReadOutboxMessageId = 0,
            isMarkedAsUnread = false,
            isMuted = false,
            draft = null,
            hasProtectedContent = false,
            messageAutoDeleteTime = 0,
            permissions = ChatPermissions.All,
        )

    private companion object {
        const val CHAT = 7L
        const val LOCKED = 8L
        const val TODAY = 20_000L
    }
}
