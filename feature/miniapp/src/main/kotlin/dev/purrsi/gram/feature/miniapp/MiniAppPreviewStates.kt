package dev.purrsi.gram.feature.miniapp

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.domain.model.MiniAppUrl
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.miniapp.bridge.MiniAppButton
import dev.purrsi.gram.feature.miniapp.bridge.PageColor

/**
 * The Mini App screen's states: loading, the page with its buttons, a failure, an insecure address, asking first, and
 * the page asking for write access and for the location.
 */
internal class MiniAppPreviewStates : PreviewParameterProvider<MiniAppUiState> {
    override val values =
        sequenceOf(
            MiniAppUiState(MiniAppPage.Loading),
            previewContent,
            MiniAppUiState(MiniAppPage.Failed(DomainError.Network)),
            MiniAppUiState(MiniAppPage.Insecure),
            previewAsking,
            previewContent.copy(question = MiniAppQuestion.WriteAccess),
            previewContent.copy(question = MiniAppQuestion.Location),
        )
}

/** Asked before the first open: the bot's privacy policy, and a link's bot asking to write to the user. */
internal val previewAsking =
    MiniAppUiState(
        MiniAppPage.Asking(MiniAppConsent("pizza.example.org", "https://example.org/privacy", asksWriteAccess = true)),
    )

/** A page with a main and a secondary button, the theme's secondary background as its header and background. */
internal val previewContent =
    MiniAppUiState(
        page = MiniAppPage.Shown(MiniAppUrl("https://example.org/app", requireSameOrigin = true)),
        chrome =
            MiniAppChrome(
                isReady = true,
                mainButton = MiniAppButton(true, true, "Checkout", null, null, false, hasShineEffect = false),
                secondaryButton = MiniAppButton(true, true, "Add more", null, null, false, hasShineEffect = false),
                showsSettingsButton = true,
                headerColor = PageColor.ThemeSecondaryBackground,
                backgroundColor = PageColor.ThemeSecondaryBackground,
            ),
    )

@PurrsiPreviews
@Composable
private fun MiniAppScreenPreview(
    @PreviewParameter(MiniAppPreviewStates::class) state: MiniAppUiState,
) {
    PurrsiPreview {
        MiniAppScreen(state, title = "Pizza Bot", onEvent = {}, onReload = {}, page = { Box(it) })
    }
}
