package dev.purrsi.gram.feature.chat.ui.bookmarks

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import kotlinx.collections.immutable.persistentListOf

/** The tag editor's states for previews and screenshot tests: the tags, one renamed, a new one, a deletion asked. */
internal object BookmarkTagsPreviewData {
    val content =
        BookmarkTagsUiState.Content(
            tags =
                persistentListOf(
                    TagRow(1, "Trip & travel", color = 3, count = 12, alone = 8),
                    TagRow(2, "Work", color = 5, count = 9, alone = 4),
                    TagRow(3, "Read later", color = 2, count = 6, alone = 6),
                    TagRow(4, "Recipes", color = 1, count = 3, alone = 2),
                    TagRow(5, "Ideas", color = 7, count = 5, alone = 1),
                ),
        )

    val renaming = content.copy(draft = TagDraft(id = 1, name = "Trip & travel", color = 3))

    val adding = content.copy(draft = TagDraft(id = null, name = "", color = 5))

    val deleting = content.copy(deleting = content.tags[3])

    val empty = BookmarkTagsUiState.Content(tags = persistentListOf())
}

@PurrsiPreviews
@Composable
private fun BookmarkTagsPreview() {
    PurrsiPreview { BookmarkTagsScreen(BookmarkTagsPreviewData.content, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun BookmarkTagsRenamingPreview() {
    PurrsiPreview { BookmarkTagsScreen(BookmarkTagsPreviewData.renaming, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun BookmarkTagsDeletingPreview() {
    PurrsiPreview { BookmarkTagsScreen(BookmarkTagsPreviewData.deleting, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun BookmarkTagsEmptyPreview() {
    PurrsiPreview { BookmarkTagsScreen(BookmarkTagsPreviewData.empty, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun BookmarkTagsLoadingPreview() {
    PurrsiPreview { BookmarkTagsScreen(BookmarkTagsUiState.Loading, onEvent = {}, onBack = {}) }
}
