package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.VoiceEffect
import kotlinx.coroutines.flow.Flow

/**
 * The voice changer's setting, on this device only, like the appearance: the effect new voice messages are given
 * as they are sent. Nothing here reaches Telegram — a processed message is an ordinary voice message.
 */
interface VoiceChangerRepository {
    /** The chosen effect, [VoiceEffect.Original] until the user picks another. */
    val effect: Flow<VoiceEffect>

    /** Chooses [effect] for every voice message recorded from now on. */
    suspend fun setEffect(effect: VoiceEffect): Outcome<Unit>
}
