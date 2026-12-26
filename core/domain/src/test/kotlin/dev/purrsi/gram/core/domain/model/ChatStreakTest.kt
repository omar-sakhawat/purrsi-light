package dev.purrsi.gram.core.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The streak model: safe to log, and it carries the run and its last day. */
class ChatStreakTest {
    @Test
    fun toStringCarriesTheRunOnly() {
        val streak = ChatStreak(chatId = 7, days = 5, lastDay = 20_000)
        val text = streak.toString()
        assertTrue(text.contains("chatId=7"))
        assertTrue(text.contains("days=5"))
        assertFalse(text.contains("20000"), "the day stays out of toString: $text")
    }

    @Test
    fun holdsItsValues() {
        val streak = ChatStreak(chatId = 1, days = 2, lastDay = 100)
        assertEquals(2, streak.days)
        assertEquals(100, streak.lastDay)
    }
}
