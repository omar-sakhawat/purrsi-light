package dev.purrsi.gram.feature.chat.ui.premiumemoji

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.feature.chat.ui.OnDemand
import dev.purrsi.gram.feature.chat.ui.PremiumEmojiEvent
import dev.purrsi.gram.feature.chat.ui.viewModelOrNull

/** The free premium-emoji sheet of [viewModel] while it shows. */
@Composable
internal fun PremiumEmojiSheetHost(viewModel: PremiumEmojiViewModel) {
    val showing by viewModel.sheet.collectAsStateWithLifecycle()
    if (showing) PremiumEmojiSheet(viewModel::onEvent)
}

/**
 * [PremiumEmojiSheetHost] for chat [chatId], its view model made once the «Premium emoji» row first asks for it
 * ([OnDemand]).
 */
@Composable
internal fun PremiumEmojiSheetOnDemand(
    premiumEmoji: OnDemand<PremiumEmojiEvent>,
    chatId: Long,
) {
    val viewModel =
        premiumEmoji.viewModelOrNull(
            create = { hiltViewModel<PremiumEmojiViewModel>(key = "premium-emoji-$chatId") },
            deliver = PremiumEmojiViewModel::onEvent,
        )
    viewModel?.let { PremiumEmojiSheetHost(it) }
}
