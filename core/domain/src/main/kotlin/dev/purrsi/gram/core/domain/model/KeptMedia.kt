package dev.purrsi.gram.core.domain.model

/**
 * A view-once photo or video this device kept a copy of, on the device only (the owner's 2026-12-24 order, «عکس ها و
 * ویدیو ها … محدودیت ذخیره … نداشته باشه»): Telegram shows such media once and then takes it back, so the file is
 * downloaded and copied into the app's own storage the moment it arrives, before anyone opens it. [path] is that
 * copy's absolute path; [keptAt] is when it was kept, in Unix seconds. Only media that reached this device can be
 * kept — secret chats' own rules are Telegram's, not this app's.
 *
 * `toString()` leaves the path out, so a kept item can be logged.
 */
data class KeptMedia(
    val chatId: Long,
    val messageId: Long,
    val sender: String = "",
    val isVideo: Boolean = false,
    val path: String = "",
    val keptAt: Long = 0,
) {
    override fun toString() = "KeptMedia(chatId=$chatId, messageId=$messageId, isVideo=$isVideo)"
}
