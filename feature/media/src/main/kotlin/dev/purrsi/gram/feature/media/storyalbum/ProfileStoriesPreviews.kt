package dev.purrsi.gram.feature.media.storyalbum

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.ui.component.rememberItemMotion
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing

/**
 * The Stories tab's items for [state] in a grid of shared media cells, as a profile lays them out; for previews,
 * goldens and tests. Taps go to [actions].
 */
@Composable
internal fun ProfileStoriesGrid(
    state: ProfileStoriesUiState,
    actions: ProfileStoriesActions = ProfileStoriesActions({}, { _, _ -> }, {}),
    isSelf: Boolean = false,
    archived: Boolean = false,
    onSelectArchived: (Boolean) -> Unit = {},
) {
    val motion = rememberItemMotion()
    val margin = MaterialTheme.spacing.medium
    Surface {
        LazyVerticalGrid(columns = GridCells.Adaptive(MaterialTheme.sizes.sharedMediaCell)) {
            profileStories(
                state,
                actions,
                sizePx = 0,
                margin = margin,
                motion = motion,
                archived = archived,
                isSelf = isSelf,
                onSelectArchived = onSelectArchived,
            )
        }
    }
}

@Preview(name = "Stories tab")
@Composable
private fun ProfileStoriesPreview() = PurrsiPreview { ProfileStoriesGrid(StoryAlbumPreviewData.profileStories) }

@Preview(name = "Stories tab, the user's own")
@Composable
private fun ProfileStoriesOwnPreview() =
    PurrsiPreview { ProfileStoriesGrid(StoryAlbumPreviewData.profileStories.copy(canCreateAlbum = true)) }

@Preview(name = "Stories tab, next page failed")
@Composable
private fun ProfileStoriesMoreFailedPreview() =
    PurrsiPreview { ProfileStoriesGrid(StoryAlbumPreviewData.profileStoriesMoreFailed) }

@Preview(name = "Stories tab, loading")
@Composable
private fun ProfileStoriesLoadingPreview() = PurrsiPreview { ProfileStoriesGrid(ProfileStoriesUiState.Loading) }

@Preview(name = "Stories tab, empty")
@Composable
private fun ProfileStoriesEmptyPreview() = PurrsiPreview { ProfileStoriesGrid(ProfileStoriesUiState.Empty) }

@Preview(name = "Stories tab, error")
@Composable
private fun ProfileStoriesErrorPreview() =
    PurrsiPreview { ProfileStoriesGrid(ProfileStoriesUiState.Error(DomainError.Network)) }
