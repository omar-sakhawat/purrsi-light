package dev.purrsi.gram.feature.profile.chatinfo.requests

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.profile.chatinfo.requests.JoinRequestsPreviewData as Data

// The previews of the join requests page, one per state.

@PurrsiPreviews
@Composable
private fun JoinRequestsPreview() = Requests(Data.content)

@PurrsiPreviews
@Composable
private fun JoinRequestsChannelPreview() = Requests(Data.channel)

@PurrsiPreviews
@Composable
private fun JoinRequestsBusyPreview() = Requests(Data.busy)

@PurrsiPreviews
@Composable
private fun JoinRequestsDismissAllPreview() = Requests(Data.dismissAll)

@PurrsiPreviews
@Composable
private fun JoinRequestsPageErrorPreview() = Requests(Data.pageError)

@PurrsiPreviews
@Composable
private fun JoinRequestsEmptyPreview() = Requests(Data.empty)

@PurrsiPreviews
@Composable
private fun JoinRequestsLoadingPreview() = Requests(JoinRequestsUiState.Loading)

@PurrsiPreviews
@Composable
private fun JoinRequestsErrorPreview() = Requests(Data.error)

@Composable
private fun Requests(state: JoinRequestsUiState) {
    PurrsiPreview { JoinRequestsScreen(state, onEvent = {}, onBack = {}) }
}
