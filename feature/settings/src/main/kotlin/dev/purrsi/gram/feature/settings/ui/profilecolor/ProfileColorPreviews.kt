package dev.purrsi.gram.feature.settings.ui.profilecolor

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import dev.purrsi.gram.core.domain.model.AccentColorOption
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/** Sample "Your color" pages for previews and goldens. */
internal object ProfileColorPreviewData {
    val content =
        ProfileColorUiState.Content(
            userId = 7,
            name = "YamTee",
            photo = null,
            current = 5,
            chosen = 0,
            colors = (0..6).map { AccentColorOption(it, it) }.toImmutableList(),
            premiumColors =
                persistentListOf(AccentColorOption(8, 0), AccentColorOption(9, 4), AccentColorOption(10, 2)),
        )
}

internal class ProfileColorStates : PreviewParameterProvider<ProfileColorUiState> {
    override val values = sequenceOf(ProfileColorPreviewData.content, ProfileColorUiState.Loading)
}

@PurrsiPreviews
@Composable
private fun ProfileColorScreenPreview(
    @PreviewParameter(ProfileColorStates::class) state: ProfileColorUiState,
) {
    PurrsiPreview { ProfileColorScreen(state, onEvent = {}, onBack = {}) }
}
