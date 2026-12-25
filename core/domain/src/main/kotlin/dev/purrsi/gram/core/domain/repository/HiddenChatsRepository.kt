package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.HiddenChat
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The chats hidden from the main list on this device (the owner's 2026-12-24 order): hidden and unhidden here, the
 * hidden ones waiting on a page of their own behind the app's passcode where one is set, gone when the account logs
 * out. Unlimited, and nothing of it reaches Telegram.
 */
interface HiddenChatsRepository {
    /** Every hidden chat, the newest hidden first, then every change. */
    val hidden: Flow<ImmutableList<HiddenChat>>

    /** Whether chat [chatId] is hidden, then every change. */
    fun isHidden(chatId: Long): Flow<Boolean>

    /** Hides chat [chatId] from the main list. */
    suspend fun hide(chatId: Long): Outcome<Unit>

    /** Shows chat [chatId] in the main list again. */
    suspend fun unhide(chatId: Long): Outcome<Unit>
}
