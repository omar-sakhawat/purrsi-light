package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AppIcon
import kotlinx.coroutines.flow.Flow

/**
 * The app's launcher icon (the owner's 2026-12-24 order, alternate app icons): which one the launcher shows now,
 * and choosing another through the system, which the launcher follows within seconds. It belongs to the device,
 * not the account, and never changes anything on any server.
 */
interface AppIconRepository {
    /** The icon in use, then every change. */
    val current: Flow<AppIcon>

    /** Shows [icon] in the launcher instead, the app staying alive. */
    suspend fun choose(icon: AppIcon): Outcome<Unit>
}
