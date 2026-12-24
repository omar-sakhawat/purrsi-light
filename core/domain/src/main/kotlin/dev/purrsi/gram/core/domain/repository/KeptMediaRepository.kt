package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.KeptMedia
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The view-once photos and videos this device keeps, on this device only — Telegram never sees them, and they go
 * when the account logs out (the owner's 2026-12-24 order). It is a switch of its own, on by default; media that
 * arrives while the switch is off is let go, as Telegram meant it.
 */
interface KeptMediaRepository {
    /** Whether view-once media is kept, then every change. */
    val keepViewOnceEnabled: Flow<Boolean>

    /** Turns keeping view-once media on or off. */
    suspend fun setKeepViewOnceEnabled(enabled: Boolean): Outcome<Unit>

    /** Every kept item, the newest kept first, then every change. */
    val media: Flow<ImmutableList<KeptMedia>>

    /** Forgets every kept item and its file. */
    suspend fun clear(): Outcome<Unit>
}
