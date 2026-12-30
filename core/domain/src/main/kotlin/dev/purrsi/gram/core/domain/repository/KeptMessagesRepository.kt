package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.KeptDeletedMessage
import dev.purrsi.gram.core.domain.model.MessageEditVersion
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The messages others deleted and the edit history this device keeps, on this device only — Telegram never sees
 * them, and they go when the account logs out (the owner's 2026-12-23 free-Premium decision). Both are opt-in
 * switches of their own; a record asked for while its switch is off is dropped quietly.
 */
interface KeptMessagesRepository {
    /** Whether deleted messages are kept, then every change. */
    val keepDeletedEnabled: Flow<Boolean>

    /** Turns keeping deleted messages on or off. */
    suspend fun setKeepDeletedEnabled(enabled: Boolean): Outcome<Unit>

    /** Whether edit history is kept, then every change. */
    val keepEditsEnabled: Flow<Boolean>

    /** Turns keeping edit history on or off. */
    suspend fun setKeepEditsEnabled(enabled: Boolean): Outcome<Unit>

    /** Every kept deleted message, the newest deletion first, then every change. */
    val deleted: Flow<ImmutableList<KeptDeletedMessage>>

    /** The kept earlier versions of message [messageId] of chat [chatId], the oldest first, then every change. */
    fun edits(
        chatId: Long,
        messageId: Long,
    ): Flow<ImmutableList<MessageEditVersion>>

    /** Keeps [messages] that were just deleted; nothing happens while [keepDeletedEnabled] is off. */
    suspend fun recordDeleted(messages: List<KeptDeletedMessage>)

    /** Keeps [versions] that were just replaced by edits; nothing happens while [keepEditsEnabled] is off. */
    suspend fun recordEdits(versions: List<MessageEditVersion>)

    /** Forgets every kept deleted message. */
    suspend fun clearDeleted(): Outcome<Unit>
}
