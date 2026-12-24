package dev.purrsi.gram.core.domain.model

/**
 * A chat's streak on this device (the owner's 2026-12-24 order): how many days in a running row the user and the
 * other side have messaged in it, counted from the messages this device saw — Telegram keeps no such count, so it is
 * the app's own and never leaves the phone. [days] is the run ending today or yesterday; a streak that would end
 * before yesterday is over and not listed. [lastDay] is the last active day, as days since 1970-01-01.
 */
data class ChatStreak(
    val chatId: Long,
    val days: Int,
    val lastDay: Long,
) {
    override fun toString() = "ChatStreak(chatId=$chatId, days=$days)"
}
