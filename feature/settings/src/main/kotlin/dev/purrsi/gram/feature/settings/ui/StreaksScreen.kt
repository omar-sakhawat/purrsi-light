package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ChatStreak
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.StreaksRepository
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dev.purrsi.gram.core.ui.R as UiR

/** The chat streaks page's view model (the owner's 2026-12-24 order). */
@HiltViewModel
internal class StreaksViewModel
    @Inject
    constructor(
        private val streaks: StreaksRepository,
        chats: ChatRepository,
    ) : ViewModel() {
        /** Every live streak with its chat's title, the longest first. */
        val rows: StateFlow<ImmutableList<StreakRow>> =
            combine(streaks.streaks, chats.chatList(ChatListType.Main)) { live, main ->
                val titles = main.associateBy({ it.id }, Chat::title)
                live.map { StreakRow(streak = it, title = titles[it.chatId].orEmpty()) }.toImmutableRows()
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), persistentListOf())

        init {
            viewModelScope.launch { chats.loadChats(ChatListType.Main) }
        }

        fun clearAll() {
            viewModelScope.launch { streaks.clear() }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }

/** A streak and the chat title the main list knows for it. */
internal data class StreakRow(
    val streak: ChatStreak,
    val title: String,
)

private fun List<StreakRow>.toImmutableRows(): ImmutableList<StreakRow> = toImmutableList()

/** The chat streaks page, with its view model. */
@Composable
internal fun StreaksRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StreaksViewModel = hiltViewModel(),
) {
    val rows by viewModel.rows.collectAsStateWithLifecycle()
    StreaksScreen(rows = rows, onClearAll = viewModel::clearAll, onBack = onBack, modifier = modifier)
}

/**
 * The chat streaks this phone counts (the owner's 2026-12-24 order): every chat the user and the other side kept
 * messaging days in a row, the longest first — Telegram keeps no such count, so this one is the app's own and stays
 * on the device. [onClearAll] forgets every recorded day; [onBack] leaves the page.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StreaksScreen(
    rows: ImmutableList<StreakRow>,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.streaks_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.streaks_back))
                    }
                },
                actions = {
                    if (rows.isNotEmpty()) {
                        TextButton(onClick = onClearAll) { Text(stringResource(R.string.streaks_clear)) }
                    }
                },
            )
        },
    ) { padding ->
        if (rows.isEmpty()) {
            Text(
                text = stringResource(R.string.streaks_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(padding).padding(MaterialTheme.spacing.large),
            )
        } else {
            StreakList(
                rows,
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
        }
    }
}

/** The live streaks, longest first: each chat's title over its run of days. */
@Composable
private fun StreakList(
    rows: ImmutableList<StreakRow>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier) {
        items(rows, key = { it.streak.chatId }) { row ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = MaterialTheme.spacing.large,
                        vertical = MaterialTheme.spacing.medium,
                    ),
            ) {
                Text(
                    text = row.title.ifBlank { stringResource(R.string.streaks_unknown_chat) },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text =
                        pluralStringResource(
                            R.plurals.streaks_days,
                            row.streak.days,
                            row.streak.days,
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
