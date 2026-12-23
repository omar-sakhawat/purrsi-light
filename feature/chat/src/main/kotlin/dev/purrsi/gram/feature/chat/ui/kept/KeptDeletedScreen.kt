package dev.purrsi.gram.feature.chat.ui.kept

import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.KeptDeletedMessage
import dev.purrsi.gram.core.domain.repository.KeptMessagesRepository
import dev.purrsi.gram.feature.chat.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The messages others deleted that this phone kept (the owner's 2026-12-23 free-Premium decision): the newest
 * deletion first, each with its sender and what it said, and a "Clear all" that really forgets them. They live on
 * this device only and go when the account logs out.
 */
@HiltViewModel
internal class KeptDeletedViewModel
    @Inject
    constructor(
        kept: KeptMessagesRepository,
    ) : ViewModel() {
        /** Every kept deleted message, the newest deletion first. */
        val deleted: StateFlow<ImmutableList<KeptDeletedMessage>> =
            kept.deleted.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                persistentListOf(),
            )

        private val repository = kept

        fun clearAll() {
            viewModelScope.launch { repository.clearDeleted() }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }

/** The kept deleted messages page, with its view model. */
@Composable
internal fun KeptDeletedRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KeptDeletedViewModel = hiltViewModel(),
) {
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    KeptDeletedScreen(deleted = deleted, onClearAll = viewModel::clearAll, onBack = onBack, modifier = modifier)
}

/** The kept deleted messages page: what this phone kept ([deleted]), forgetting it all ([onClearAll]), [onBack]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KeptDeletedScreen(
    deleted: ImmutableList<KeptDeletedMessage>,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.kept_deleted_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.kept_deleted_back))
                    }
                },
                actions = {
                    if (deleted.isNotEmpty()) {
                        TextButton(onClick = onClearAll) { Text(stringResource(R.string.kept_deleted_clear)) }
                    }
                },
            )
        },
    ) { padding ->
        if (deleted.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.kept_deleted_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(32.dp),
                )
            }
        } else {
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                items(deleted, key = { "${it.chatId}_${it.messageId}" }) { message ->
                    KeptDeletedRow(message)
                }
            }
        }
    }
}

/** One kept deleted message: who sent it and what it said when this phone last saw it. */
@Composable
private fun KeptDeletedRow(message: KeptDeletedMessage) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = message.sender.ifBlank { stringResource(R.string.kept_deleted_unknown_sender) },
            style = MaterialTheme.typography.titleSmall,
        )
        Text(text = message.text, style = MaterialTheme.typography.bodyMedium)
    }
}
