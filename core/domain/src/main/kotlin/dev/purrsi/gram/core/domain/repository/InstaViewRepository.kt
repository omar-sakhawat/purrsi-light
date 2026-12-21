package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import kotlinx.coroutines.flow.Flow

/**
 * Whether "InstaView" is on (owner decision 2026-12-21): the whole UI dresses as the photo-sharing client's — the
 * feed, the messages list, the profile grid and the reels of the real account underneath — while every Purrsi feature
 * keeps working. Kept on this device and across logouts, like the settings of [AppearanceRepository].
 */
interface InstaViewRepository {
    /** Whether InstaView shows, then every change. Never fails: a setting that cannot be read is `false`. */
    val enabled: Flow<Boolean>

    /** Saves whether InstaView shows; fails with `DomainError.Unknown` if it cannot be written (a full disk). */
    suspend fun setEnabled(enabled: Boolean): Outcome<Unit>
}
