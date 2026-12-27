package dev.purrsi.gram.feature.settings.ui.quickreplies

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.ui.component.ConfirmationDialog
import dev.purrsi.gram.core.ui.component.EmptyState
import dev.purrsi.gram.core.ui.illustration.Illustrations
import dev.purrsi.gram.core.ui.text.errorMessage
import dev.purrsi.gram.core.ui.text.isDebuggable
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.SettingsBody
import dev.purrsi.gram.feature.settings.ui.SettingsGroup
import dev.purrsi.gram.feature.settings.ui.SettingsListItem
import dev.purrsi.gram.feature.settings.ui.SettingsLoading
import dev.purrsi.gram.feature.settings.ui.SettingsPageFrame
import dev.purrsi.gram.feature.settings.ui.SettingsPageScaffold
import dev.purrsi.gram.feature.settings.ui.SettingsRow
import kotlinx.coroutines.launch
import dev.purrsi.gram.core.ui.R as UiR

/** [QuickRepliesScreen] with its account-scoped view model and typed write errors shown in a snackbar. */
@Composable
internal fun QuickRepliesRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuickRepliesViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val showDetails = isDebuggable()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is QuickRepliesEffect.ShowError -> {
                    launch { snackbar.showSnackbar(errorMessage(resources, effect.error, showDetails)) }
                }
            }
        }
    }
    QuickRepliesScreen(state, viewModel::onEvent, onBack, modifier, snackbar)
}

/**
 * Device-local replies: an explicit add action, exact user-authored text, and deletion only after confirmation.
 * Choosing a reply in chat is implemented separately and inserts a draft; this page never sends a message.
 */
@Composable
internal fun QuickRepliesScreen(
    state: QuickRepliesUiState,
    onEvent: (QuickRepliesEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val content = state as? QuickRepliesUiState.Content
    if (content == null || content.replies.isEmpty()) {
        SettingsPageFrame(
            title = stringResource(R.string.quick_replies_title),
            onBack = onBack,
            modifier = modifier,
            snackbarHostState = snackbarHostState,
        ) { innerPadding ->
            SettingsBody(innerPadding) { contentPadding ->
                if (content == null) {
                    SettingsLoading(
                        description = stringResource(R.string.quick_replies_loading),
                        modifier = Modifier.padding(contentPadding),
                    )
                } else {
                    QuickRepliesEmpty(onEvent, Modifier.padding(contentPadding))
                }
            }
        }
    } else {
        SettingsPageScaffold(
            title = stringResource(R.string.quick_replies_title),
            onBack = onBack,
            modifier = modifier,
            snackbarHostState = snackbarHostState,
        ) {
            QuickRepliesContent(content, onEvent)
        }
    }
    content ?: return
    content.draft?.let { draft -> AddReplyDialog(draft, onEvent) }
    if (content.deleting != null) DeleteReplyDialog(onEvent)
}

@Composable
private fun QuickRepliesContent(
    state: QuickRepliesUiState.Content,
    onEvent: (QuickRepliesEvent) -> Unit,
) {
    SettingsGroup(footer = stringResource(R.string.quick_replies_footer)) {
        item(key = ADD_REPLY) { shapes ->
            SettingsRow(
                title = stringResource(R.string.quick_replies_add),
                shapes = shapes,
                icon = UiR.drawable.ic_add,
                onClick = { onEvent(QuickRepliesEvent.StartAdd) },
            )
        }
        state.replies.forEach { reply ->
            item(key = reply.id) { shapes ->
                QuickReplyRow(reply, shapes) { onEvent(QuickRepliesEvent.AskDelete(reply.id)) }
            }
        }
    }
}

@Composable
private fun QuickRepliesEmpty(
    onEvent: (QuickRepliesEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        scene = Illustrations.s21,
        title = stringResource(R.string.quick_replies_empty_title),
        body = stringResource(R.string.quick_replies_empty_body),
        modifier = modifier,
        action = {
            Button(
                onClick = { onEvent(QuickRepliesEvent.StartAdd) },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(R.string.quick_replies_add))
            }
        },
    )
}

@Composable
private fun QuickReplyRow(
    reply: QuickReply,
    shapes: ListItemShapes,
    onDelete: () -> Unit,
) {
    val deleteLabel = stringResource(R.string.quick_replies_delete_one)
    SettingsListItem(
        shapes = shapes,
        modifier = Modifier.fillMaxWidth(),
        trailingContent = {
            IconButton(onClick = onDelete) {
                Icon(painterResource(UiR.drawable.ic_delete), contentDescription = deleteLabel)
            }
        },
    ) {
        Text(text = reply.text, style = LocalTextStyle.current.userContent)
    }
}

@Composable
private fun AddReplyDialog(
    text: String,
    onEvent: (QuickRepliesEvent) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onEvent(QuickRepliesEvent.CancelDraft) },
        title = { Text(stringResource(R.string.quick_replies_add)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { onEvent(QuickRepliesEvent.EditDraft(it)) },
                label = { Text(stringResource(R.string.quick_replies_text_hint)) },
                textStyle = LocalTextStyle.current.userContent,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onEvent(QuickRepliesEvent.SaveDraft) },
                enabled = text.isNotBlank(),
            ) {
                Text(stringResource(R.string.quick_replies_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(QuickRepliesEvent.CancelDraft) }) {
                Text(stringResource(R.string.quick_replies_cancel))
            }
        },
    )
}

@Composable
private fun DeleteReplyDialog(onEvent: (QuickRepliesEvent) -> Unit) {
    ConfirmationDialog(
        icon = UiR.drawable.ic_delete,
        title = stringResource(R.string.quick_replies_delete_title),
        text = stringResource(R.string.quick_replies_delete_question),
        confirm = stringResource(R.string.quick_replies_delete_yes),
        onConfirm = { onEvent(QuickRepliesEvent.ConfirmDelete) },
        onDismiss = { onEvent(QuickRepliesEvent.CancelDelete) },
    )
}

private const val ADD_REPLY = "add-quick-reply"
