package dev.purrsi.gram.core.domain.model

/**
 * A message someone deleted that this device kept a copy of, on the device only (the owner's 2026-12-23
 * free-Premium decision, «نگه‌داشتن پیام‌های حذف‌شده»): what the message said when it was last seen, who sent it
 * ([sender], empty when unknown), its own [date] and when the deletion was noticed ([deletedAt]), both in Unix
 * seconds. Only messages this device had loaded can be kept — Telegram tells no one else's deletions.
 *
 * `toString()` leaves the text out, so a kept message can be logged.
 */
data class KeptDeletedMessage(
    val chatId: Long,
    val messageId: Long,
    val sender: String = "",
    val text: String = "",
    val date: Long = 0,
    val deletedAt: Long = 0,
) {
    override fun toString() = "KeptDeletedMessage(chatId=$chatId, messageId=$messageId)"
}

/**
 * One earlier version of an edited message's text, kept on this device only (the owner's 2026-12-23 decision,
 * «تاریخچهٔ ویرایش»): what the message said before an edit replaced it, noticed at [editedAt] (Unix seconds).
 * Only edits this device saw happen are kept.
 *
 * `toString()` leaves the text out, so a version can be logged.
 */
data class MessageEditVersion(
    val chatId: Long,
    val messageId: Long,
    val text: String = "",
    val editedAt: Long = 0,
) {
    override fun toString() = "MessageEditVersion(chatId=$chatId, messageId=$messageId)"
}
