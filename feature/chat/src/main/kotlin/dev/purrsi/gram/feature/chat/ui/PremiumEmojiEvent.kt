package dev.purrsi.gram.feature.chat.ui

/**
 * What the free premium-emoji sheet takes (the owner's 2026-12-23 decision: «@PostBot … can even send premium emoji»,
 * made free inside the app). [Open] comes from the «Premium emoji» row of the emoji tab, an
 * `EmojiPanelEvent.OpenPremiumEmoji` the route hands to `premiumemoji.PremiumEmojiViewModel`.
 */
sealed interface PremiumEmojiEvent : ChatEvent {
    /** The «Premium emoji» row: the sheet opens. */
    data object Open : PremiumEmojiEvent

    /** The scrim, dragging or back. */
    data object Dismiss : PremiumEmojiEvent
}
