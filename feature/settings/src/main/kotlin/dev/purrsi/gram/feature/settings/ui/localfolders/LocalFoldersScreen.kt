package dev.purrsi.gram.feature.settings.ui.localfolders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.ui.component.ConfirmationDialog
import dev.purrsi.gram.core.ui.component.EmptyState
import dev.purrsi.gram.core.ui.illustration.Illustrations
import dev.purrsi.gram.core.ui.text.errorMessage
import dev.purrsi.gram.core.ui.text.isDebuggable
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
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

/** [LocalFoldersScreen] with privacy-filtered account state and typed write errors shown in a snackbar. */
@Composable
internal fun LocalFoldersRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LocalFoldersViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val showDetails = isDebuggable()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LocalFoldersEffect.ShowError -> {
                    launch { snackbar.showSnackbar(errorMessage(resources, effect.error, showDetails)) }
                }
            }
        }
    }
    LocalFoldersScreen(state, viewModel::onEvent, onBack, modifier, snackbar)
}

/**
 * Device-local folders and one selected folder. Counts and lists include only permitted visible chats; secret chats and
 * currently hidden locked chats never appear even if an old local file contains their IDs.
 */
@Composable
internal fun LocalFoldersScreen(
    state: LocalFoldersUiState,
    onEvent: (LocalFoldersEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val content = state as? LocalFoldersUiState.Content
    val selected = content?.selected
    val leave = { if (selected != null) onEvent(LocalFoldersEvent.Open(null)) else onBack() }
    if (content == null || content.folders.isEmpty()) {
        SettingsPageFrame(
            title = stringResource(R.string.local_folders_title),
            onBack = leave,
            modifier = modifier,
            snackbarHostState = snackbarHostState,
        ) { innerPadding ->
            SettingsBody(innerPadding) { contentPadding ->
                if (content == null) {
                    SettingsLoading(
                        description = stringResource(R.string.local_folders_loading),
                        modifier = Modifier.padding(contentPadding),
                    )
                } else {
                    LocalFoldersEmpty(onEvent, Modifier.padding(contentPadding))
                }
            }
        }
    } else {
        SettingsPageScaffold(
            title = stringResource(R.string.local_folders_title),
            onBack = leave,
            modifier = modifier,
            snackbarHostState = snackbarHostState,
        ) {
            if (selected == null) FolderList(content, onEvent) else FolderDetails(selected, onEvent)
        }
    }
    content?.dialog?.let { LocalFolderDialog(it, content, onEvent) }
}

@Composable
private fun FolderList(
    state: LocalFoldersUiState.Content,
    onEvent: (LocalFoldersEvent) -> Unit,
) {
    SettingsGroup(footer = stringResource(R.string.local_folders_footer)) {
        item(key = ADD_FOLDER) { shapes ->
            SettingsRow(
                title = stringResource(R.string.local_folders_new),
                shapes = shapes,
                icon = UiR.drawable.ic_add,
                onClick = { onEvent(LocalFoldersEvent.StartAdd) },
            )
        }
        state.folders.forEach { item ->
            item(key = item.folder.id) { shapes ->
                SettingsListItem(
                    shapes = shapes,
                    onClick = { onEvent(LocalFoldersEvent.Open(item.folder.id)) },
                    supportingContent = {
                        Text(
                            pluralStringResource(
                                R.plurals.local_folders_visible_chat_count,
                                item.visibleChats.size,
                                item.visibleChats.size,
                            ),
                        )
                    },
                ) {
                    Text(item.folder.title, style = LocalTextStyle.current.userContent)
                }
            }
        }
    }
}

@Composable
private fun LocalFoldersEmpty(
    onEvent: (LocalFoldersEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        scene = Illustrations.s21,
        title = stringResource(R.string.local_folders_empty_title),
        body = stringResource(R.string.local_folders_empty_body),
        modifier = modifier,
        action = {
            Button(
                onClick = { onEvent(LocalFoldersEvent.StartAdd) },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(stringResource(R.string.local_folders_new))
            }
        },
    )
}

@Composable
private fun FolderDetails(
    selected: LocalFolderItem,
    onEvent: (LocalFoldersEvent) -> Unit,
) {
    val folder = selected.folder
    SettingsGroup {
        item(key = FOLDER_TITLE) { shapes ->
            SettingsListItem(shapes = shapes) {
                Text(folder.title, style = LocalTextStyle.current.userContent)
            }
        }
        item(key = ADD_CHATS) { shapes ->
            SettingsRow(
                title = stringResource(R.string.local_folders_add_chats),
                shapes = shapes,
                icon = UiR.drawable.ic_add,
                onClick = { onEvent(LocalFoldersEvent.StartPickChats(folder.id)) },
            )
        }
        item(key = RENAME_FOLDER) { shapes ->
            SettingsRow(
                title = stringResource(R.string.local_folders_rename),
                shapes = shapes,
                icon = UiR.drawable.ic_edit,
                onClick = { onEvent(LocalFoldersEvent.StartRename(folder.id)) },
            )
        }
        item(key = DELETE_FOLDER) { shapes ->
            SettingsRow(
                title = stringResource(R.string.local_folders_delete),
                shapes = shapes,
                icon = UiR.drawable.ic_delete,
                onClick = { onEvent(LocalFoldersEvent.AskDelete(folder.id)) },
            )
        }
    }
    if (selected.visibleChats.isEmpty()) {
        SettingsGroup {
            item(key = NO_VISIBLE_CHATS) { shapes ->
                SettingsRow(
                    title = stringResource(R.string.local_folders_no_chats_title),
                    shapes = shapes,
                    supportingContent = { Text(stringResource(R.string.local_folders_no_chats_body)) },
                )
            }
        }
    } else {
        SettingsGroup(title = stringResource(R.string.local_folders_chats)) {
            selected.visibleChats.forEach { chat ->
                item(key = chat.id) { shapes ->
                    VisibleChatRow(chat, shapes) { onEvent(LocalFoldersEvent.ToggleChat(folder.id, chat.id)) }
                }
            }
        }
    }
}

@Composable
private fun VisibleChatRow(
    chat: Chat,
    shapes: ListItemShapes,
    onRemove: () -> Unit,
) {
    SettingsListItem(
        shapes = shapes,
        trailingContent = {
            IconButton(onClick = onRemove) {
                Icon(
                    painterResource(UiR.drawable.ic_close),
                    contentDescription = stringResource(R.string.local_folders_remove_chat),
                )
            }
        },
    ) {
        Text(chat.title, style = LocalTextStyle.current.userContent)
    }
}

@Composable
private fun LocalFolderDialog(
    dialog: LocalFoldersDialog,
    state: LocalFoldersUiState.Content,
    onEvent: (LocalFoldersEvent) -> Unit,
) {
    when (dialog) {
        is LocalFoldersDialog.Add -> {
            NameDialog(
                title = stringResource(R.string.local_folders_new),
                text = dialog.title,
                onEvent = onEvent,
            )
        }

        is LocalFoldersDialog.Rename -> {
            NameDialog(
                title = stringResource(R.string.local_folders_rename),
                text = dialog.title,
                onEvent = onEvent,
            )
        }

        is LocalFoldersDialog.Delete -> {
            ConfirmationDialog(
                icon = UiR.drawable.ic_delete,
                title = stringResource(R.string.local_folders_delete_title),
                text = stringResource(R.string.local_folders_delete_question),
                confirm = stringResource(R.string.local_folders_delete_yes),
                onConfirm = { onEvent(LocalFoldersEvent.ConfirmDelete) },
                onDismiss = { onEvent(LocalFoldersEvent.CloseDialog) },
            )
        }

        is LocalFoldersDialog.PickChats -> {
            ChatPicker(dialog.id, state, onEvent)
        }
    }
}

@Composable
private fun NameDialog(
    title: String,
    text: String,
    onEvent: (LocalFoldersEvent) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onEvent(LocalFoldersEvent.CloseDialog) },
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { onEvent(LocalFoldersEvent.EditTitle(it)) },
                label = { Text(stringResource(R.string.local_folders_name_hint)) },
                textStyle = LocalTextStyle.current.userContent,
            )
        },
        confirmButton = {
            TextButton(onClick = { onEvent(LocalFoldersEvent.SaveTitle) }, enabled = text.isNotBlank()) {
                Text(stringResource(R.string.local_folders_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(LocalFoldersEvent.CloseDialog) }) {
                Text(stringResource(R.string.local_folders_cancel))
            }
        },
    )
}

@Composable
private fun ChatPicker(
    folderId: Long,
    state: LocalFoldersUiState.Content,
    onEvent: (LocalFoldersEvent) -> Unit,
) {
    val picked =
        state.folders
            .firstOrNull { it.folder.id == folderId }
            ?.folder
            ?.chatIds
            .orEmpty()
    AlertDialog(
        onDismissRequest = { onEvent(LocalFoldersEvent.CloseDialog) },
        title = { Text(stringResource(R.string.local_folders_add_chats)) },
        text = {
            if (state.availableChats.isEmpty()) {
                Text(stringResource(R.string.local_folders_no_available_chats))
            } else {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = MaterialTheme.sizes.contentMaxWidth)) {
                    items(state.availableChats, key = { it.id }) { chat ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onEvent(LocalFoldersEvent.ToggleChat(folderId, chat.id)) }
                                    .padding(vertical = MaterialTheme.spacing.small),
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = chat.id in picked,
                                onCheckedChange = { onEvent(LocalFoldersEvent.ToggleChat(folderId, chat.id)) },
                            )
                            Text(chat.title, style = LocalTextStyle.current.userContent)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEvent(LocalFoldersEvent.CloseDialog) }) {
                Text(stringResource(R.string.local_folders_done))
            }
        },
    )
}

private const val ADD_FOLDER = "add-local-folder"
private const val FOLDER_TITLE = "folder-title"
private const val ADD_CHATS = "add-chats"
private const val RENAME_FOLDER = "rename-folder"
private const val DELETE_FOLDER = "delete-folder"
private const val NO_VISIBLE_CHATS = "no-visible-chats"
