package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.LocalFolder
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The user's own chat folders, on this device only and without Telegram's limits on their number or size (the
 * owner's 2026-12-24 order): made, renamed, filled and deleted here, never sent anywhere, gone when the account
 * logs out. A blank title is refused with `DomainError.Unknown`; everything else works any number of times.
 */
interface LocalFolderRepository {
    /** Every local folder in the order they were made, then every change. */
    val folders: Flow<ImmutableList<LocalFolder>>

    /** Makes a folder named [title]; answers with its id. */
    suspend fun create(title: String): Outcome<Long>

    /** Renames folder [id] to [title]. */
    suspend fun rename(
        id: Long,
        title: String,
    ): Outcome<Unit>

    /** Deletes folder [id]; its chats stay where they are. */
    suspend fun delete(id: Long): Outcome<Unit>

    /** Puts chat [chatId] into folder [id]; already being in it changes nothing. */
    suspend fun addChat(
        id: Long,
        chatId: Long,
    ): Outcome<Unit>

    /** Takes chat [chatId] out of folder [id]. */
    suspend fun removeChat(
        id: Long,
        chatId: Long,
    ): Outcome<Unit>
}
