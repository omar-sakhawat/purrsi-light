package dev.purrsi.gram.feature.chat.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.purrsi.gram.core.ui.component.DeleteKind
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.text.UiText
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R
import dev.purrsi.gram.feature.chat.ui.BarAction
import dev.purrsi.gram.feature.chat.ui.MoreMenuGroups
import dev.purrsi.gram.core.ui.R as UiR

/**
 * "More options" opened in a private chat, a group and a channel the user is in, and one they are not in, side by
 * side where they fit (owner decision 2026-12-04, `docs/DESIGN_SYSTEM.md` §13.5): each chat's end after its other
 * items. For previews and screenshot tests.
 */
@Composable
internal fun ChatMenuEndGallery() {
    val search = BarAction(R.string.search_open, UiR.drawable.ic_search)
    val mute = BarAction(R.string.chat_mute, UiR.drawable.ic_notifications_off)
    val group = BarAction(R.string.chat_group_info, UiR.drawable.ic_info)
    val channel = BarAction(R.string.chat_channel_info, UiR.drawable.ic_info)
    val spacing = MaterialTheme.spacing.small
    // Each menu as wide as its popup would be, wrapping onto the next row where they no longer fit side by side.
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        Menu(listOf(search, mute), ChatMenuUiState(canClearHistory = true, deleteKind = DeleteKind.DeleteChat))
        Menu(listOf(search, mute, group), ChatMenuUiState(canReport = true, deleteKind = DeleteKind.LeaveGroup))
        Menu(listOf(search, channel), ChatMenuUiState(canReport = true, deleteKind = DeleteKind.LeaveChannel))
        Menu(listOf(search, channel), ChatMenuUiState(canReport = true))
    }
}

@Composable
private fun Menu(
    items: List<BarAction>,
    state: ChatMenuUiState,
) {
    val end = rememberChatMenuEnd(state, UiText.Plain("Ada"), onEvent = {}, onReport = {})
    Column(Modifier.width(IntrinsicSize.Max)) { MoreMenuGroups(items, end, onPick = {}) }
}

@PurrsiPreviews
@Composable
private fun ChatMenuEndPreview() = PurrsiPreview { ChatMenuEndGallery() }
