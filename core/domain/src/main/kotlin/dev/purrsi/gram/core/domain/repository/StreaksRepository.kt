package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.ChatStreak
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The chat streaks of this device (the owner's 2026-12-24 order): a day counts for a chat when a message reached
 * this phone in it, sent or received; the streak is the run of days ending today or yesterday. Everything is kept
 * on the phone alone, follows the messages as they arrive, and goes when the account logs out.
 */
interface StreaksRepository {
    /** Every chat's live streak of two days or more, the longest first, then every change. */
    val streaks: Flow<ImmutableList<ChatStreak>>

    /** Forgets every recorded day. */
    suspend fun clear(): Outcome<Unit>
}
