package dev.purrsi.gram.feature.settings.ui.notifications

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.domain.model.ReactionNotificationSettings
import dev.purrsi.gram.core.domain.model.ReactionNotificationSource
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun ReactionNotificationsScreenPreview() {
    PurrsiPreview {
        ReactionNotificationsScreen(
            ReactionNotificationsPreviewStates.content,
            onEvent = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun ReactionNotificationsScreenLoadingPreview() {
    PurrsiPreview {
        ReactionNotificationsScreen(
            ReactionNotificationsPreviewStates.loading,
            onEvent = {},
            onBack = {},
        )
    }
}
