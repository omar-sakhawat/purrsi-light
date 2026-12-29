package dev.purrsi.gram.core.domain.model

/**
 * A chat's streak on this device: the number of consecutive local calendar days on which this device saw at least one
 * message in the chat. Telegram keeps no such count, so it never leaves the phone. [days] is the run ending today or
 * yesterday; an older run is over and is not listed. [lastDay] is the last active day, as days since 1970-01-01.
 */
data class ChatStreak(
    val chatId: Long,
    val days: Int,
    val lastDay: Long,
) {
    override fun toString() = "ChatStreak(chatId=$chatId, days=$days)"
}
