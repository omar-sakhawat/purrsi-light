package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.QuickReply
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The account's app-local quick replies: added and deleted on this device, inserted into a conversation's composer,
 * never sent to Telegram as stored reply data, and removed when the account logs out. Implementations impose no
 * configured reply-count limit; a write can still fail with a typed [Outcome] for invalid input or persistence.
 */
interface QuickReplyRepository {
    /** Every quick reply in the order they were added, then every change. */
    val replies: Flow<ImmutableList<QuickReply>>

    /** Keeps [text] as a new reply; answers with its id. */
    suspend fun add(text: String): Outcome<Long>

    /** Forgets reply [id]. */
    suspend fun delete(id: Long): Outcome<Unit>
}
