package dev.purrsi.gram.core.domain.model

/**
 * A reply kept on this device to drop into any conversation with one tap (the owner's 2026-12-24 order): [id] is
 * the app's own counter, [text] is what goes into the composer. Telegram's Business quick replies are few and
 * server-side; these are as many as the user likes and never leave the phone.
 */
data class QuickReply(
    val id: Long,
    val text: String,
) {
    override fun toString() = "QuickReply(id=$id, length=${text.length})"
}
