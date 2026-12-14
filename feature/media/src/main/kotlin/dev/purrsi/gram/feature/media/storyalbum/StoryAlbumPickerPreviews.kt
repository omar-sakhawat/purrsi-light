package dev.purrsi.gram.feature.media.storyalbum

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

@Preview(name = "Picking stories")
@Composable
private fun StoryAlbumPickerPreview() = PickerPreview(StoryAlbumPreviewData.picking)

@Preview(name = "Picking stories, none to pick")
@Composable
private fun StoryAlbumPickerEmptyPreview() =
    PickerPreview(StoryAlbumPreviewData.picking.copy(stories = persistentListOf(), selected = persistentSetOf()))

@Preview(name = "Picking stories, loading")
@Composable
private fun StoryAlbumPickerLoadingPreview() = PickerPreview(StoryAlbumPickerUiState.Loading)

@Preview(name = "Picking stories, error")
@Composable
private fun StoryAlbumPickerErrorPreview() = PickerPreview(StoryAlbumPickerUiState.Error(DomainError.Network))

@Composable
private fun PickerPreview(state: StoryAlbumPickerUiState) =
    PurrsiPreview { StoryAlbumPickerScreen(state, onEvent = {}, onClose = {}) }
