package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.ChatStreak
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The active account's chat streaks counted only on this device. A day counts when this device sees at least one sent
 * or received message in the chat; the streak is the run of local calendar days ending today or yesterday. The data
 * follows the account and is removed when it logs out.
 */
interface StreaksRepository {
    /** Every live streak of two days or more, longest first with deterministic tie ordering, then every change. */
    val streaks: Flow<ImmutableList<ChatStreak>>

    /** Forgets every recorded day, or returns a typed storage failure without changing the live value. */
    suspend fun clear(): Outcome<Unit>
}
