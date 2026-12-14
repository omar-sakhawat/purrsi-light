package dev.purrsi.gram.feature.media.storyalbum

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.media.R

@Preview(name = "Albums on a profile")
@Composable
private fun StoryAlbumsPreview() =
    PurrsiPreview {
        Surface {
            StoryAlbumsContent(StoryAlbumPreviewData.albums, {}, Modifier.padding(MaterialTheme.spacing.medium))
        }
    }

@Preview(name = "Album")
@Composable
private fun StoryAlbumPreview() = AlbumPreview(StoryAlbumPreviewData.album)

@Preview(name = "Album, the user's own")
@Composable
private fun StoryAlbumOwnPreview() = AlbumPreview(StoryAlbumPreviewData.album.copy(canEdit = true))

@Preview(name = "Album, renaming")
@Composable
private fun AlbumNameDialogPreview() =
    PurrsiPreview {
        AlbumNameContent(R.string.story_album_rename_title, R.string.story_album_save, {}, {}, initial = "Hampi trip")
    }

@Preview(name = "Album, loading more")
@Composable
private fun StoryAlbumLoadingMorePreview() = AlbumPreview(StoryAlbumPreviewData.loadingMore)

@Preview(name = "Album, next page failed")
@Composable
private fun StoryAlbumMoreFailedPreview() = AlbumPreview(StoryAlbumPreviewData.moreFailed)

@Preview(name = "Album, empty")
@Composable
private fun StoryAlbumEmptyPreview() = AlbumPreview(StoryAlbumPreviewData.empty)

@Preview(name = "Album, loading")
@Composable
private fun StoryAlbumLoadingPreview() = AlbumPreview(StoryAlbumUiState.Loading)

@Preview(name = "Album, error")
@Composable
private fun StoryAlbumErrorPreview() = AlbumPreview(StoryAlbumPreviewData.error)

@Composable
private fun AlbumPreview(state: StoryAlbumUiState) =
    PurrsiPreview { StoryAlbumScreen(state, onEvent = {}, onBack = {}, onOpenStory = {}) }
