package dev.purrsi.gram.feature.chat.ui.composer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.TextEntity
import dev.purrsi.gram.core.domain.model.TextEntityType
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.text.UiText
import dev.purrsi.gram.feature.chat.R
import kotlinx.collections.immutable.persistentListOf

@PurrsiPreviews
@Composable
private fun ComposerEmptyPreview() {
    PurrsiPreview {
        ChatBottomBar(ComposerUiState.Available(canSchedule = true), remember { ComposerText() }, {}, {})
    }
}

@PurrsiPreviews
@Composable
private fun ComposerFormattedPreview() {
    PurrsiPreview {
        ChatBottomBar(ComposerUiState.Available(canSchedule = true), remember { ComposerText(PREVIEW_TEXT) }, {}, {})
    }
}

@PurrsiPreviews
@Composable
private fun ComposerUnavailablePreview() {
    PurrsiPreview {
        ChatBottomBar(
            ComposerUiState.Unavailable(UiText.resource(R.string.composer_restricted)),
            ComposerText(),
            {},
            {},
        )
    }
}

private val PREVIEW_TEXT =
    FormattedText(
        "Bold, italic and a link",
        persistentListOf(
            TextEntity(0, 4, TextEntityType.Bold),
            TextEntity(6, 6, TextEntityType.Italic),
            TextEntity(19, 4, TextEntityType.TextUrl("https://example.org")),
        ),
    )
