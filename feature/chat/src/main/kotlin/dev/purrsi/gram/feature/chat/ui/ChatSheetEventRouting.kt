package dev.purrsi.gram.feature.chat.ui

import dev.purrsi.gram.feature.chat.ui.panel.EmojiPanelEvent
import dev.purrsi.gram.feature.chat.ui.panel.EmojiPanelViewModel
import dev.purrsi.gram.feature.chat.ui.reminders.ReminderSheetViewModel

/**
 * The events of the sheets with view models of their own (a suggested post's answers, bookmarks, edit history,
 * reminders), each put away with the message's actions and handed to its own view model, the rest to this
 * conversation's.
 */
internal fun ChatViewModel.routeOwnSheetEvent(
    event: ChatEvent,
    suggestedPosts: OnDemand<SuggestedPostEvent>,
    bookmarks: OnDemand<BookmarkEvent>,
    editHistory: OnDemand<EditHistoryEvent>,
    reminderViewModel: ReminderSheetViewModel,
) {
    when (event) {
        is SuggestedPostEvent -> {
            suggestedPosts.send(event)
        }

        is BookmarkEvent -> {
            onEvent(ChatEvent.DismissMessageActions)
            bookmarks.send(event)
        }

        is EditHistoryEvent -> {
            onEvent(ChatEvent.DismissMessageActions)
            editHistory.send(event)
        }

        is ReminderEvent -> {
            onEvent(ChatEvent.DismissMessageActions)
            reminderViewModel.onEvent(event)
        }

        else -> {
            onEvent(event)
        }
    }
}

/**
 * The emoji panel's events for [panelViewModel], except the «Premium emoji, free» row's, which asks [premiumEmoji]
 * for the free premium-emoji sheet.
 */
internal fun premiumEmojiPanelEvents(
    premiumEmoji: OnDemand<PremiumEmojiEvent>,
    panelViewModel: EmojiPanelViewModel,
): (EmojiPanelEvent) -> Unit =
    { event ->
        if (event == EmojiPanelEvent.OpenPremiumEmoji) {
            premiumEmoji.send(PremiumEmojiEvent.Open)
        } else {
            panelViewModel.onEvent(event)
        }
    }
