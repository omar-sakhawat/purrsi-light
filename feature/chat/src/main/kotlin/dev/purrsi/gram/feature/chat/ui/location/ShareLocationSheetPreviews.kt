package dev.purrsi.gram.feature.chat.ui.location

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.ui.preview.LocationPreviewData

// Previews of every step of the "Location" sheet ([ShareLocationContent]), light and dark.

@PurrsiPreviews
@Composable
private fun ShareLocationPermissionPreview() {
    PurrsiPreview { ShareLocationPreviewContent(ShareLocationUiState.Permission()) }
}

@PurrsiPreviews
@Composable
private fun ShareLocationDeniedPreview() {
    PurrsiPreview { ShareLocationPreviewContent(ShareLocationUiState.Permission(deniedForGood = true)) }
}

@PurrsiPreviews
@Composable
private fun ShareLocationSearchingPreview() {
    PurrsiPreview { ShareLocationPreviewContent(ShareLocationUiState.Locating()) }
}

@PurrsiPreviews
@Composable
private fun ShareLocationFoundPreview() {
    PurrsiPreview { ShareLocationPreviewContent(LocationPreviewData.found) }
}

@PurrsiPreviews
@Composable
private fun ShareLocationRefiningPreview() {
    PurrsiPreview { ShareLocationPreviewContent(LocationPreviewData.refining) }
}

@PurrsiPreviews
@Composable
private fun ShareLocationApproximatePreview() {
    PurrsiPreview { ShareLocationPreviewContent(LocationPreviewData.approximate) }
}

@PurrsiPreviews
@Composable
private fun ShareLocationNotFoundPreview() {
    PurrsiPreview { ShareLocationPreviewContent(ShareLocationUiState.NotFound) }
}

@Composable
private fun ShareLocationPreviewContent(state: ShareLocationUiState) {
    ShareLocationContent(
        state = state,
        canSchedule = true,
        canOpenMaps = true,
        onEvent = {},
        onSend = { _, _ -> },
        onSchedule = {},
        modifier = Modifier.padding(top = MaterialTheme.spacing.large),
    )
}
