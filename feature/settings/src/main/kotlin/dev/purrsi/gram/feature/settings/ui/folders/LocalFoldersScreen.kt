package dev.purrsi.gram.feature.settings.ui.folders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.LocalFolder
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import kotlinx.collections.immutable.ImmutableList
import dev.purrsi.gram.core.ui.R as UiR

/** The local folders page, with its view model. */
@Composable
internal fun LocalFoldersRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LocalFoldersViewModel = hiltViewModel(),
) {
    val folders by viewModel.localFolders.collectAsStateWithLifecycle()
    val picked by viewModel.pickedFolder.collectAsStateWithLifecycle()
    val pickedChats by viewModel.pickedChats.collectAsStateWithLifecycle()
    val mainChats by viewModel.mainChats.collectAsStateWithLifecycle()
    LocalFoldersScreen(
        folders = folders,
        pickedFolder = picked,
        pickedChats = pickedChats,
        mainChats = mainChats,
        actions =
            LocalFoldersActions(
                onCreate = viewModel::createFolder,
                onRename = viewModel::renameFolder,
                onDelete = viewModel::deleteFolder,
                onOpenFolder = viewModel::openFolder,
                onToggleChat = viewModel::toggleChat,
                onBack = onBack,
            ),
        modifier = modifier,
    )
}

/** What the local folders page shows: every folder, the open one, and the main list's chats to pick from. */
internal data class LocalFoldersPage(
    val folders: ImmutableList<LocalFolder>,
    val pickedFolder: LocalFolder?,
    val mainChats: ImmutableList<Chat>,
)

/** Which dialog the local folders page shows, if any. */
private data class LocalFoldersDialogState(
    val naming: Boolean = false,
    val renamingId: Long? = null,
    val deletingId: Long? = null,
    val picking: Boolean = false,
)

/** What the local folders page can do, gathered so the screen takes few parameters. */
internal data class LocalFoldersActions(
    val onCreate: (String) -> Unit,
    val onRename: (Long, String) -> Unit,
    val onDelete: (Long) -> Unit,
    val onOpenFolder: (Long?) -> Unit,
    val onToggleChat: (Long, Long) -> Unit,
    val onBack: () -> Unit,
)

/**
 * The user's own chat folders, unlimited (the owner's 2026-12-24 order): the list of [folders] — a new one from
 * the top bar, each renamed or deleted from its row — or the [pickedFolder] open with its [pickedChats], more chats
 * put in or taken out of it from the [mainChats] list. [actions] do all of it; back leaves the page, or the open
 * folder first.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LocalFoldersScreen(
    folders: ImmutableList<LocalFolder>,
    pickedFolder: LocalFolder?,
    pickedChats: ImmutableList<Chat>,
    mainChats: ImmutableList<Chat>,
    actions: LocalFoldersActions,
    modifier: Modifier = Modifier,
) {
    var dialog by remember { mutableStateOf(LocalFoldersDialogState()) }
    val leave: () -> Unit = { if (pickedFolder != null) actions.onOpenFolder(null) else actions.onBack() }
    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(pickedFolder?.title ?: stringResource(R.string.local_folders_title)) },
            navigationIcon = {
                IconButton(onClick = leave) {
                    Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.local_folders_back))
                }
            },
            actions = {
                if (pickedFolder == null) {
                    IconButton(onClick = { dialog = dialog.copy(naming = true) }) {
                        Icon(painterResource(UiR.drawable.ic_add), stringResource(R.string.local_folders_new))
                    }
                } else {
                    IconButton(onClick = { dialog = dialog.copy(picking = true) }) {
                        Icon(painterResource(UiR.drawable.ic_add), stringResource(R.string.local_folders_add_chats))
                    }
                    IconButton(onClick = { dialog = dialog.copy(renamingId = pickedFolder.id) }) {
                        Icon(painterResource(UiR.drawable.ic_edit), stringResource(R.string.local_folders_rename))
                    }
                    IconButton(onClick = { dialog = dialog.copy(deletingId = pickedFolder.id) }) {
                        Icon(painterResource(UiR.drawable.ic_delete), stringResource(R.string.local_folders_delete))
                    }
                }
            },
        )
        if (pickedFolder == null) {
            FolderList(folders, actions.onOpenFolder)
        } else {
            FoldedChatList(pickedFolder, pickedChats, actions.onToggleChat)
        }
    }
    LocalFoldersDialogs(
        page = LocalFoldersPage(folders = folders, pickedFolder = pickedFolder, mainChats = mainChats),
        dialog = dialog,
        actions = actions,
        onDialogChange = { dialog = it },
    )
}

/** The page's dialogs: naming a new folder, renaming or deleting one, and picking chats into the open folder. */
@Composable
private fun LocalFoldersDialogs(
    page: LocalFoldersPage,
    dialog: LocalFoldersDialogState,
    actions: LocalFoldersActions,
    onDialogChange: (LocalFoldersDialogState) -> Unit,
) {
    if (dialog.naming) {
        NameDialog(
            title = stringResource(R.string.local_folders_new),
            initial = "",
            onDone = { name ->
                actions.onCreate(name)
                onDialogChange(dialog.copy(naming = false))
            },
            onDismiss = { onDialogChange(dialog.copy(naming = false)) },
        )
    }
    dialog.renamingId?.let { id ->
        NameDialog(
            title = stringResource(R.string.local_folders_rename),
            initial =
                page.folders
                    .firstOrNull { it.id == id }
                    ?.title
                    .orEmpty(),
            onDone = { name ->
                actions.onRename(id, name)
                onDialogChange(dialog.copy(renamingId = null))
            },
            onDismiss = { onDialogChange(dialog.copy(renamingId = null)) },
        )
    }
    dialog.deletingId?.let { id ->
        AlertDialog(
            onDismissRequest = { onDialogChange(dialog.copy(deletingId = null)) },
            title = { Text(stringResource(R.string.local_folders_delete)) },
            text = { Text(stringResource(R.string.local_folders_delete_question)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        actions.onDelete(id)
                        onDialogChange(dialog.copy(deletingId = null))
                    },
                ) { Text(stringResource(R.string.local_folders_delete_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { onDialogChange(dialog.copy(deletingId = null)) }) {
                    Text(stringResource(R.string.local_folders_cancel))
                }
            },
        )
    }
    val openForPicking = page.pickedFolder
    if (dialog.picking && openForPicking != null) {
        ChatPickDialog(
            folder = openForPicking,
            mainChats = page.mainChats,
            onToggle = { chatId -> actions.onToggleChat(openForPicking.id, chatId) },
            onDismiss = { onDialogChange(dialog.copy(picking = false)) },
        )
    }
}

/** Every local folder by name, each opening on a tap; deleting one lives in its own view. */
@Composable
private fun FolderList(
    folders: ImmutableList<LocalFolder>,
    onOpenFolder: (Long?) -> Unit,
) {
    if (folders.isEmpty()) {
        Text(
            text = stringResource(R.string.local_folders_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(MaterialTheme.spacing.large),
        )
    } else {
        LazyColumn(Modifier.fillMaxSize()) {
            items(folders, key = { it.id }) { folder ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFolder(folder.id) }
                        .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
                ) {
                    Text(folder.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = pluralStringResource(R.plurals.local_folders_chat_count, folder.size, folder.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** The open folder's chats, each taken out of the folder on a tap. */
@Composable
private fun FoldedChatList(
    folder: LocalFolder,
    chats: ImmutableList<Chat>,
    onToggleChat: (Long, Long) -> Unit,
) {
    if (chats.isEmpty()) {
        Text(
            text = stringResource(R.string.local_folders_no_chats),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(MaterialTheme.spacing.large),
        )
    } else {
        LazyColumn(Modifier.fillMaxSize()) {
            items(chats, key = { it.id }) { chat ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onToggleChat(folder.id, chat.id) }
                        .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
                ) {
                    Text(chat.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.local_folders_tap_to_remove),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** A name typed for a new folder or a new name; done only when it holds something. */
@Composable
private fun NameDialog(
    title: String,
    initial: String,
    onDone: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text(stringResource(R.string.local_folders_name_hint)) },
            )
        },
        confirmButton = {
            TextButton(onClick = { onDone(name) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.local_folders_done))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.local_folders_cancel)) }
        },
    )
}

/** The main list's chats, each put into the folder or taken out with a tap; the folder updates as they are tapped. */
@Composable
private fun ChatPickDialog(
    folder: LocalFolder,
    mainChats: ImmutableList<Chat>,
    onToggle: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.local_folders_add_chats)) },
        text = {
            LazyColumn(Modifier.fillMaxWidth()) {
                items(mainChats, key = { it.id }) { chat ->
                    val inside = chat.id in folder.chatIds
                    Row(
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
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.local_folders_done)) }
        },
    )
}
