package dev.purrsi.gram.core.domain.model

/**
 * The local message effects (the owner's 2026-12-24 order): a small animation plays in the open conversation when a
 * message arrives — Telegram shows effects only to Premium senders' paid messages, but this one plays on this phone
 * for every message, whoever sent it. [enabled] turns it off; [style] picks which animation plays. It never changes
 * anything the other side sees.
 */
data class MessageEffectsSettings(
    val enabled: Boolean = true,
    val style: MessageEffectStyle = MessageEffectStyle.Sparkle,
)

/** The animations a message's arrival can play on this phone. */
enum class MessageEffectStyle(
    val id: String,
) {
    /** Sparks rising from the bottom of the conversation and fading. */
    Sparkle("sparkle"),

    /** One wave spreading from the middle of the conversation. */
    Ripple("ripple"),
}
