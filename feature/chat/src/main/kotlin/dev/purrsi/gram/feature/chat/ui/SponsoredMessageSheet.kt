package dev.purrsi.gram.feature.chat.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import dev.purrsi.gram.core.ui.component.SponsoredSheet
import dev.purrsi.gram.core.ui.component.SponsoredSheetActions
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.chat.ui.preview.SponsoredPreviewData
import dev.purrsi.gram.core.ui.component.SponsoredMessageSheet as SharedSponsoredMessageSheet

/**
 * The conversation's "About this ad": `core:ui`'s shared sheet ([SharedSponsoredMessageSheet]), its actions sent as
 * [SponsoredEvent]s to the view model, which closes it once a report is done.
 */
@Composable
internal fun SponsoredMessageSheet(
    sheet: SponsoredSheet,
    onEvent: (ChatEvent) -> Unit,
) {
    val currentOnEvent by rememberUpdatedState(onEvent)
    val actions =
        remember {
            SponsoredSheetActions(
                onDismiss = { currentOnEvent(SponsoredEvent.DismissInfo) },
                onReport = { currentOnEvent(SponsoredEvent.Report) },
                onChooseOption = { currentOnEvent(SponsoredEvent.ChooseReportOption(it)) },
                onBack = { currentOnEvent(SponsoredEvent.BackToInfo) },
            )
        }
    SharedSponsoredMessageSheet(sheet, actions)
}

@PurrsiPreviews
@Composable
private fun SponsoredMessageSheetInfoPreview() {
    PurrsiPreview { SponsoredMessageSheet(SponsoredPreviewData.info, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun SponsoredMessageSheetReportPreview() {
    PurrsiPreview { SponsoredMessageSheet(SponsoredPreviewData.reportStep, onEvent = {}) }
}
