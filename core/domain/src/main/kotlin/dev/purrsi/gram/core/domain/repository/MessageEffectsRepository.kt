package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.MessageEffectStyle
import dev.purrsi.gram.core.domain.model.MessageEffectsSettings
import kotlinx.coroutines.flow.Flow

/**
 * The local message effects' switch and style (the owner's 2026-12-24 order): kept on this device across logouts,
 * like the Appearance settings, and never sent anywhere.
 */
interface MessageEffectsRepository {
    /** The settings, then every change. Never fails: unreadable settings read as the defaults. */
    val settings: Flow<MessageEffectsSettings>

    /** Turns the arrival animation on or off. */
    suspend fun setEnabled(enabled: Boolean): Outcome<Unit>

    /** Picks which animation plays. */
    suspend fun setStyle(style: MessageEffectStyle): Outcome<Unit>
}
