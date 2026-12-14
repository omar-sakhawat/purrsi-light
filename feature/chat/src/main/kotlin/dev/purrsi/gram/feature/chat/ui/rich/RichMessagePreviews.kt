package dev.purrsi.gram.feature.chat.ui.rich

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.chat.ui.ChatScreen
import dev.purrsi.gram.feature.chat.ui.content.rememberSampleMinithumbnail
import dev.purrsi.gram.feature.chat.ui.preview.RichPreviewData

// A channel's rich message with its sections closed, opened, and with only its start sent.
@PurrsiPreviews
@Composable
private fun RichMessageCollapsedPreview() {
    PurrsiPreview {
        ChatScreen(state = RichPreviewData.collapsed(rememberSampleMinithumbnail()), onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun RichMessageExpandedPreview() {
    PurrsiPreview {
        ChatScreen(state = RichPreviewData.expanded(rememberSampleMinithumbnail()), onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun RichMessagePartialPreview() {
    PurrsiPreview {
        ChatScreen(state = RichPreviewData.partial(rememberSampleMinithumbnail()), onEvent = {}, onBack = {})
    }
}
