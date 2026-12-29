package dev.purrsi.gram.core.domain.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * A chat folder that lives on this device only, independently of Telegram's server-side folders and their account
 * limits. The app imposes no item-count limit beyond the device's available resources. [id] is an app-local counter,
 * never a Telegram folder id; [title] is what the user named it; [chatIds] are the chats in insertion order. Nothing
 * of it leaves the device, and account-scoped persistence removes it when that account logs out.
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
