package dev.purrsi.gram.feature.profile.ui

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.profile.ui.preview.ProfilePreviewData

/** A private chat with "Disable sharing" on: the Info group says so. */
@PurrsiPreviews
@Composable
private fun ProfileScreenSharingDisabledPreview() {
    ProfileScreenPreviewContent(ProfilePreviewData.sharingDisabled)
}
