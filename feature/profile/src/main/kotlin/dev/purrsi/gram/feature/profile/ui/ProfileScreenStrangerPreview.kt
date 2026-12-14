package dev.purrsi.gram.feature.profile.ui

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.preview.PurrsiVariantPreviews
import dev.purrsi.gram.feature.profile.ui.preview.ProfilePreviewData

/** Someone not in the contacts who wrote first: the card above the actions, and their phone number hidden. */
@PurrsiPreviews
@PurrsiVariantPreviews
@Composable
private fun ProfileScreenStrangerPreview() {
    ProfileScreenPreviewContent(ProfilePreviewData.stranger, ProfilePreviewData.emptyMedia)
}
