package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AppIcon
import kotlinx.coroutines.flow.Flow

/**
 * The device-wide launcher-icon choice. It is independent of Telegram accounts, changes only Android launcher
 * components, and never writes anything to a server.
 */
interface AppIconRepository {
    /** The icon in use, then every successful change. */
    val current: Flow<AppIcon>

    /** Shows [icon] in the launcher without closing the app. */
    suspend fun choose(icon: AppIcon): Outcome<Unit>
}
