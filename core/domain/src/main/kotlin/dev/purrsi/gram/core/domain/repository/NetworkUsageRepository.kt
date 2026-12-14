package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.NetworkUsage

/**
 * How much data Purrsi used (Settings → Data and storage → Network usage), as TDLib counts it on this device; it
 * asks Telegram nothing.
 */
interface NetworkUsageRepository {
    /** What every network carried since the statistics were last reset. */
    suspend fun usage(): Outcome<NetworkUsage>

    /** Starts counting anew from now. */
    suspend fun reset(): Outcome<Unit>
}
