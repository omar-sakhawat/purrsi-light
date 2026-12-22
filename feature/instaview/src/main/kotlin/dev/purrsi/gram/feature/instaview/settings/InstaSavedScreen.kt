package dev.purrsi.gram.feature.instaview.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Bookmark
import dev.purrsi.gram.core.domain.repository.BookmarkRepository
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaFaTime
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaBackIcon
import dev.purrsi.gram.feature.instaview.icon.InstaBookmarkIcon
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The saved page's worker: the account's real saved board ([BookmarkRepository] — posts the user really saved from
 * the feed), newest first, as the messenger keeps it on this device.
 */
@HiltViewModel
class InstaSavedViewModel
    @Inject
    constructor(
        bookmarks: BookmarkRepository,
    ) : ViewModel() {
        /** The saved posts, newest first. */
        val saved: StateFlow<ImmutableList<Bookmark>> =
            bookmarks.bookmarks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())
    }

/**
 * The saved page («ذخیره‌شده‌ها»): the real saved posts as rows — the sender's line and what it said, saved when —
 * and tapping one opens its real chat.
 */
@Composable
internal fun InstaSavedScreen(
    onBack: () -> Unit,
    onOpenChat: (Long) -> Unit,
    viewModel: InstaSavedViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val saved by viewModel.saved.collectAsState()
    Column(Modifier.fillMaxSize().background(colors.page)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(dim.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dim.medium),
        ) {
            InstaBackIcon(color = colors.text, modifier = Modifier.clickable(onClick = onBack))
            Text(
                stringResource(R.string.insta_saved),
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        LazyColumn(Modifier.fillMaxSize()) {
            items(saved, key = { "${it.chatId}/${it.messageId}" }) { bookmark ->
                SavedRow(bookmark = bookmark, onClick = { onOpenChat(bookmark.chatId) })
            }
        }
    }
}

/** One saved row: the bookmark's real preview at the start (right), when it was saved at the end (left). */
@Composable
private fun SavedRow(
    bookmark: Bookmark,
    onClick: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(
                    onClick = onClick,
                ).padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dim.medium),
    ) {
        InstaBookmarkIcon(color = colors.text, filled = true)
        Column(Modifier.weight(1f)) {
            val title = bookmark.preview.sender.ifEmpty { stringResource(R.string.insta_saved) }
            Text(title, color = colors.text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            if (bookmark.preview.text.isNotEmpty()) {
                Text(
                    bookmark.preview.text,
                    color = colors.secondary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        }
        Text(
            InstaFaTime.relative(bookmark.savedAt),
            color = colors.secondary,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
