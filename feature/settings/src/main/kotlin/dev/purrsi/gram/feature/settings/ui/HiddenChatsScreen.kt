package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import kotlinx.collections.immutable.ImmutableList
import dev.purrsi.gram.core.ui.R as UiR

/** The hidden chats page, with its view model. */
@Composable
internal fun HiddenChatsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HiddenChatsViewModel = hiltViewModel(),
) {
    val hidden by viewModel.hiddenTitles.collectAsStateWithLifecycle()
    val mainChats by viewModel.mainChats.collectAsStateWithLifecycle()
    HiddenChatsScreen(
        hidden = hidden,
        mainChats = mainChats,
        onToggle = viewModel::toggle,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * The chats hidden from the main list on this phone (the owner's 2026-12-24 order, «هیچ محدودیت نمی‌خوام»): hidden
 * without any passcode — locking with one stays in Privacy → Locked chats — each listed here and shown again with a
 * tap, more hidden from the main list with the plus button. Telegram knows nothing of it. [onBack] leaves the page.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongMethod") // The page declares its scaffold and its picker dialog together, as settings pages do.
@Composable
internal fun HiddenChatsScreen(
    hidden: ImmutableList<Chat>,
    mainChats: ImmutableList<Chat>,
    onToggle: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.hidden_chats_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.hidden_chats_back))
                    }
                },
                actions = {
                    IconButton(onClick = { picking = true }) {
                        Icon(painterResource(UiR.drawable.ic_add), stringResource(R.string.hidden_chats_add))
                    }
                },
            )
        },
    ) { padding ->
        if (hidden.isEmpty()) {
            Text(
                text = stringResource(R.string.hidden_chats_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(padding).padding(MaterialTheme.spacing.large),
            )
        } else {
            HiddenList(hidden, onToggle, Modifier.padding(padding))
        }
    }
    if (picking) {
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.hidden_chats_add)) },
            text = {
                LazyColumn(Modifier.fillMaxWidth()) {
                    items(mainChats, key = { it.id }) { chat ->
                        val inside = hidden.any { it.id == chat.id }
                        androidx.compose.foundation.layout
                            .Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggle(chat.id) },
                            ) {
                                Checkbox(checked = inside, onCheckedChange = { onToggle(chat.id) })
                                Text(
                                    text = chat.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(vertical = MaterialTheme.spacing.small),
                                )
                            }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { picking = false }) { Text(stringResource(R.string.hidden_chats_done)) }
            },
        )
    }
}

/** Every hidden chat by its title, each shown in the main list again with a tap. */
@Composable
private fun HiddenList(
    hidden: ImmutableList<Chat>,
    onToggle: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier.fillMaxSize()) {
        items(hidden, key = { it.id }) { chat ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(chat.id) }
                    .padding(
                        horizontal = MaterialTheme.spacing.large,
                        vertical = MaterialTheme.spacing.medium,
                    ),
            ) {
                Text(text = chat.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.hidden_chats_tap_to_show),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
