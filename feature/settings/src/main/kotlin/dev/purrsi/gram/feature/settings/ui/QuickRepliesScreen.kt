package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import kotlinx.collections.immutable.ImmutableList
import dev.purrsi.gram.core.ui.R as UiR

/** The quick replies page, with its view model. */
@Composable
internal fun QuickRepliesRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuickRepliesViewModel = hiltViewModel(),
) {
    val replies by viewModel.quickReplies.collectAsStateWithLifecycle()
    QuickRepliesScreen(
        replies = replies,
        onAdd = viewModel::add,
        onDelete = viewModel::delete,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * The user's own quick replies, unlimited (the owner's 2026-12-24 order): each kept on this device to drop into
 * any conversation from its attach menu — added with the plus button, deleted with a tap and a question — and gone
 * when the account logs out. [onBack] leaves the page.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongMethod") // The page declares its scaffold and dialogs together, as every settings page does.
@Composable
internal fun QuickRepliesScreen(
    replies: ImmutableList<QuickReply>,
    onAdd: (String) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var deletingId by remember { mutableStateOf<Long?>(null) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quick_replies_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.quick_replies_back))
                    }
                },
                actions = {
                    IconButton(onClick = { adding = true }) {
                        Icon(painterResource(UiR.drawable.ic_add), stringResource(R.string.quick_replies_add))
                    }
                },
            )
        },
    ) { padding ->
        if (replies.isEmpty()) {
            Text(
                text = stringResource(R.string.quick_replies_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(padding).padding(MaterialTheme.spacing.large),
            )
        } else {
            ReplyList(replies, onAskDelete = { deletingId = it }, modifier = Modifier.padding(padding))
        }
    }
    if (adding) {
        AddReplyDialog(
            onDone = { text ->
                onAdd(text)
                adding = false
            },
            onDismiss = { adding = false },
        )
    }
    deletingId?.let { id ->
        AlertDialog(
            onDismissRequest = { deletingId = null },
            title = { Text(stringResource(R.string.quick_replies_delete)) },
            text = { Text(stringResource(R.string.quick_replies_delete_question)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(id)
                        deletingId = null
                    },
                ) { Text(stringResource(R.string.quick_replies_delete_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { deletingId = null }) { Text(stringResource(R.string.quick_replies_cancel)) }
            },
        )
    }
}

/** A reply's text typed whole; done only when it holds something. */
@Composable
private fun AddReplyDialog(
    onDone: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quick_replies_add)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.quick_replies_text_hint)) },
            )
        },
        confirmButton = {
            TextButton(onClick = { onDone(text) }, enabled = text.isNotBlank()) {
                Text(stringResource(R.string.quick_replies_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.quick_replies_cancel)) }
        },
    )
}

/** Every quick reply, each asking before it goes. */
@Composable
private fun ReplyList(
    replies: ImmutableList<QuickReply>,
    onAskDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier.fillMaxSize()) {
        items(replies, key = { it.id }) { reply ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { onAskDelete(reply.id) }
                    .padding(
                        horizontal = MaterialTheme.spacing.large,
                        vertical = MaterialTheme.spacing.medium,
                    ),
            ) {
                Text(text = reply.text, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = stringResource(R.string.quick_replies_tap_to_delete),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
