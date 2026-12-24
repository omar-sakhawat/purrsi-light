package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.QuickReply
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The user's own quick replies, unlimited and on this device only (the owner's 2026-12-24 order): added and deleted
 * here, dropped into any conversation's composer from its attach menu, and gone when the account logs out. Blank
 * text is refused with `DomainError.Unknown`; everything else works any number of times.
 */
interface QuickReplyRepository {
    /** Every quick reply in the order they were added, then every change. */
    val replies: Flow<ImmutableList<QuickReply>>

    /** Keeps [text] as a new reply; answers with its id. */
    suspend fun add(text: String): Outcome<Long>

    /** Forgets reply [id]. */
    suspend fun delete(id: Long): Outcome<Unit>
}
