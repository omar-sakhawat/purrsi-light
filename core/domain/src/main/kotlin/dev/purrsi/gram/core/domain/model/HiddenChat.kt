package dev.purrsi.gram.core.domain.model

/**
 * A chat the user hid from the main list on this device (the owner's 2026-12-24 order): [chatId] is the hidden
 * chat, [hiddenAt] when it was hidden, in Unix seconds. Telegram has no hidden chats — this is the app's own, on
 * this phone only: the chat leaves the main list and its folder tabs, waits behind the app's passcode where one is
 * set, and nothing of it reaches any server.
 */
data class HiddenChat(
    val chatId: Long,
    val hiddenAt: Long = 0,
) {
    override fun toString() = "HiddenChat(chatId=$chatId)"
}
