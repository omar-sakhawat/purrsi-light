package dev.purrsi.gram.core.domain.model

/**
 * A reply kept on this device to insert into a conversation's composer. [id] is an app-local counter and [text] is
 * the exact text inserted. It is independent of Telegram Business quick replies, never leaves the phone, and has no
 * product-imposed item-count limit beyond the device's available resources.
 */
data class QuickReply(
    val id: Long,
    val text: String,
) {
    override fun toString() = "QuickReply(id=$id, length=${text.length})"
}
