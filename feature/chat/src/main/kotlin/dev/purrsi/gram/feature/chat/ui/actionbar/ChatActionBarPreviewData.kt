package dev.purrsi.gram.feature.chat.ui.actionbar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.domain.model.AccountInfo
import dev.purrsi.gram.core.domain.model.ChatActionBar
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

/** The action bars the previews and goldens show. */
internal object ChatActionBarPreviewData {
    /** Someone new wrote first: March 2024, a German number, a name changed on Oct 3, 2026. */
    val reportAddBlock =
        ActionBarUi(
            ChatActionBar.ReportAddBlock(
                canUnarchive = false,
                account = AccountInfo(3, 2024, "DE", lastNameChangeDate = 1_759_500_000L),
            ),
            name = "Ada",
        )

    val sharePhoneNumber = ActionBarUi(ChatActionBar.SharePhoneNumber, name = "Ada")

    val joinRequest =
        ActionBarUi(ChatActionBar.JoinRequest("Rust Berlin", isChannel = false, requestDate = 1_761_100_000L), "Ada")

    val reportSpam = ActionBarUi(ChatActionBar.ReportSpam(canUnarchive = true), name = null)
}

@PurrsiPreviews
@Composable
private fun ChatActionBarReportAddBlockPreview() {
    PurrsiPreview { ActionBarSlot(ChatActionBarPreviewData.reportAddBlock, onEvent = {}, PaddingValues()) }
}

@PurrsiPreviews
@Composable
private fun ChatActionBarSharePhonePreview() {
    PurrsiPreview { ActionBarSlot(ChatActionBarPreviewData.sharePhoneNumber, onEvent = {}, PaddingValues()) }
}

@PurrsiPreviews
@Composable
private fun ChatActionBarJoinRequestPreview() {
    PurrsiPreview { ActionBarSlot(ChatActionBarPreviewData.joinRequest, onEvent = {}, PaddingValues()) }
}

@PurrsiPreviews
@Composable
private fun BlockAlertPreview() {
    PurrsiPreview { BlockAlert(name = "Ada", onEvent = {}) }
}
