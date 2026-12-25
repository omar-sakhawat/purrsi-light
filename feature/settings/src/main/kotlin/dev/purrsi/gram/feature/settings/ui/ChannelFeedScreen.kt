package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.core.ui.R as UiR

/** The channel feed page, with its view model. */
@Composable
internal fun ChannelFeedScreenRoute(
    onOpenChat: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: ChannelFeedViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ChannelFeedScreen(state = state, onRefresh = viewModel::refresh, onOpenChat = onOpenChat, onBack = onBack)
}

/**
 * One page for the newest posts of every channel the account reads, newest first, gathered on this device — the
 * owner's «Channel Feed» order. A post opens its channel; the top bar asks them all again.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongMethod") // The page declares its scaffold, its states and its list together, as settings pages do.
@Composable
internal fun ChannelFeedScreen(
    state: ChannelFeedUiState,
    onRefresh: () -> Unit,
    onOpenChat: (Long) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.channel_feed_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.channel_feed_back))
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(painterResource(UiR.drawable.ic_refresh), stringResource(R.string.channel_feed_refresh))
                    }
                },
            )
        },
    ) { padding ->
        when (state) {
            ChannelFeedUiState.Loading -> {
                CenteredNote(stringResource(R.string.channel_feed_loading), padding)
            }

            is ChannelFeedUiState.Ready -> {
                if (state.posts.isEmpty()) {
                    CenteredNote(stringResource(R.string.channel_feed_empty), padding)
                } else {
                    LazyColumn(
                        Modifier
                            .fillMaxSize()
                            .padding(padding),
                    ) {
                        items(state.posts, key = { "${it.chatId}_${it.messageId}" }) { post ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenChat(post.chatId) }
                                    .padding(
                                        horizontal = MaterialTheme.spacing.large,
                                        vertical = MaterialTheme.spacing.medium,
                                    ),
                            ) {
                                Text(
                                    text = post.chatTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = post.preview,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** A centered line of text under the top bar, for the loading and the empty states. */
@Composable
private fun CenteredNote(
    text: String,
    padding: PaddingValues,
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}
