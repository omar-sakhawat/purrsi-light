package dev.purrsi.gram.core.domain.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * A chat folder that lives on this device only, with no limit on how many a user makes or keeps in one — Telegram
 * allows ten folders (twenty with Premium) and refuses more, but these are the app's own (the owner's 2026-12-24
 * order, «هیچ محدودیت نمی‌خوام»). [id] is the app's own counter, never a Telegram folder id; [title] is what the
 * user named it; [chatIds] are the chats in it, in the order they were added. Nothing of it leaves the device, and it
 * goes when the account logs out.
 */
data class LocalFolder(
    val id: Long,
    val title: String,
    val chatIds: ImmutableList<Long> = persistentListOf(),
) {
    /** How many chats the folder holds. */
    val size: Int get() = chatIds.size

    override fun toString() = "LocalFolder(id=$id, chats=${chatIds.size})"
}
