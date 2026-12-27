package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.LocalFolder
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The account's app-local chat folders: created, renamed, filled and deleted on this device, never sent to Telegram,
 * and removed when the account logs out. Implementations impose no configured folder-count or chat-count limit; a
 * write can still fail with a typed [Outcome] when its input is invalid or local persistence fails.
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
