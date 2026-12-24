package dev.purrsi.gram.feature.chat.ui.premiumemoji

import androidx.compose.runtime.Immutable

/**
 * One premium (custom) emoji of the free gallery: its Telegram [customEmojiId], which every client may load and show,
 * and the plain [emoji] it falls back to wherever the animation cannot show.
 */
@Immutable
internal data class PremiumEmojiOption(
    val customEmojiId: Long,
    val emoji: String,
)
