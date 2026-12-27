package dev.purrsi.gram.feature.settings.ui.localfolders

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ChatType
import dev.purrsi.gram.core.domain.model.LocalFolder
import dev.purrsi.gram.core.domain.repository.ChatLockRepository
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.LocalFolderRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** A folder with only chats whose names this screen is allowed to reveal. */
@Immutable
internal data class LocalFolderItem(
    val folder: LocalFolder,
    val visibleChats: ImmutableList<Chat>,
) {
    override fun toString() = "LocalFolderItem(id=${folder.id}, visibleChatCount=${visibleChats.size}, …)"
}

@Immutable
internal sealed interface LocalFoldersDialog {
    data class Add(
        val title: String,
    ) : LocalFoldersDialog {
        override fun toString() = "LocalFoldersDialog.Add(length=${title.length})"
    }

    data class Rename(
        val id: Long,
        val title: String,
    ) : LocalFoldersDialog {
        override fun toString() = "LocalFoldersDialog.Rename(id=$id, length=${title.length})"
    }

    data class Delete(
        val id: Long,
    ) : LocalFoldersDialog

    data class PickChats(
        val id: Long,
    ) : LocalFoldersDialog
}

@Immutable
internal sealed interface LocalFoldersUiState {
    data object Loading : LocalFoldersUiState

    data class Content(
        val folders: ImmutableList<LocalFolderItem>,
        val availableChats: ImmutableList<Chat>,
        val selectedId: Long? = null,
        val dialog: LocalFoldersDialog? = null,
    ) : LocalFoldersUiState {
        val selected: LocalFolderItem? get() = folders.firstOrNull { it.folder.id == selectedId }

        override fun toString() =
            "LocalFoldersUiState.Content(folderCount=${folders.size}, availableChatCount=${availableChats.size}, " +
                "selectedId=$selectedId, dialog=${dialog?.javaClass?.simpleName})"
    }
}

internal sealed interface LocalFoldersEvent {
    data class Open(
        val id: Long?,
    ) : LocalFoldersEvent

    data object StartAdd : LocalFoldersEvent

    data class StartRename(
        val id: Long,
    ) : LocalFoldersEvent

    data class EditTitle(
        val title: String,
    ) : LocalFoldersEvent

    data object SaveTitle : LocalFoldersEvent

    data class AskDelete(
        val id: Long,
    ) : LocalFoldersEvent

    data object ConfirmDelete : LocalFoldersEvent

    data class StartPickChats(
        val id: Long,
    ) : LocalFoldersEvent

    data class ToggleChat(
        val folderId: Long,
        val chatId: Long,
    ) : LocalFoldersEvent

    data object CloseDialog : LocalFoldersEvent
}

internal sealed interface LocalFoldersEffect {
    data class ShowError(
        val error: DomainError,
    ) : LocalFoldersEffect
}

/**
 * Manages app-local folders while excluding secret and currently hidden locked chats from every title, row, picker and
 * visible count. It waits for the lock repository's hidden set before publishing content.
 */
@HiltViewModel
internal class LocalFoldersViewModel
    @Inject
    constructor(
        private val savedStateHandle: SavedStateHandle,
        private val folders: LocalFolderRepository,
        private val chats: ChatRepository,
        chatLocks: ChatLockRepository,
    ) : ViewModel() {
        private val selectedId = savedStateHandle.getStateFlow<Long?>(KEY_SELECTED, null)
        private val dialogKind = savedStateHandle.getStateFlow<String?>(KEY_DIALOG, null)
        private val dialogFolderId = savedStateHandle.getStateFlow<Long?>(KEY_DIALOG_FOLDER, null)
        private val draftTitle = savedStateHandle.getStateFlow(KEY_TITLE, "")
        private val dialog = combine(dialogKind, dialogFolderId, draftTitle, ::dialogOf)
        private val effectChannel = Channel<LocalFoldersEffect>(Channel.BUFFERED)

        val effects: Flow<LocalFoldersEffect> = effectChannel.receiveAsFlow()
        val uiState: StateFlow<LocalFoldersUiState> =
            combine(
                folders.folders,
                chats.chatList(ChatListType.Main),
                chatLocks.hiddenChatIds.filterNotNull(),
                selectedId,
                dialog,
            ) { saved, mainChats, hidden, selected, shownDialog ->
                val available =
                    mainChats
                        .filterNot { it.id in hidden || it.type is ChatType.Secret }
                        .toImmutableList()
                val byId = available.associateBy { it.id }
                LocalFoldersUiState.Content(
                    folders =
                        saved
                            .map { folder ->
                                LocalFolderItem(folder, folder.chatIds.mapNotNull(byId::get).toImmutableList())
                            }.toImmutableList(),
                    availableChats = available,
                    selectedId = selected,
                    dialog = shownDialog,
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), LocalFoldersUiState.Loading)

        init {
            viewModelScope.launch { chats.loadChats(ChatListType.Main) }
        }

        fun onEvent(event: LocalFoldersEvent) {
            when (event) {
                is LocalFoldersEvent.Open -> savedStateHandle[KEY_SELECTED] = event.id
                LocalFoldersEvent.StartAdd -> openDialog(DIALOG_ADD, null, "")
                is LocalFoldersEvent.StartRename -> startRename(event.id)
                is LocalFoldersEvent.EditTitle -> savedStateHandle[KEY_TITLE] = event.title
                LocalFoldersEvent.SaveTitle -> saveTitle()
                is LocalFoldersEvent.AskDelete -> openDialog(DIALOG_DELETE, event.id)
                LocalFoldersEvent.ConfirmDelete -> confirmDelete()
                is LocalFoldersEvent.StartPickChats -> openDialog(DIALOG_PICK, event.id)
                is LocalFoldersEvent.ToggleChat -> toggleChat(event.folderId, event.chatId)
                LocalFoldersEvent.CloseDialog -> closeDialog()
            }
        }

        private fun content() = uiState.value as? LocalFoldersUiState.Content

        private fun startRename(id: Long) {
            val title =
                content()
                    ?.folders
                    ?.firstOrNull { it.folder.id == id }
                    ?.folder
                    ?.title ?: return
            openDialog(DIALOG_RENAME, id, title)
        }

        private fun saveTitle() {
            val title = draftTitle.value
            if (title.isBlank()) return
            viewModelScope.launch {
                val result =
                    when (dialogKind.value) {
                        DIALOG_ADD -> {
                            folders.create(title)
                        }

                        DIALOG_RENAME -> {
                            val id = dialogFolderId.value ?: return@launch
                            folders.rename(id, title)
                        }

                        else -> {
                            return@launch
                        }
                    }
                finish(result)
            }
        }

        private fun confirmDelete() {
            val id = dialogFolderId.value ?: return
            viewModelScope.launch {
                when (val result = folders.delete(id)) {
                    is Outcome.Success -> {
                        if (selectedId.value == id) savedStateHandle[KEY_SELECTED] = null
                        closeDialog()
                    }

                    is Outcome.Failure -> {
                        effectChannel.send(LocalFoldersEffect.ShowError(result.error))
                    }
                }
            }
        }

        private fun toggleChat(
            folderId: Long,
            chatId: Long,
        ) {
            val state = content() ?: return
            val folder = state.folders.firstOrNull { it.folder.id == folderId }?.folder
            if (folder == null || state.availableChats.none { it.id == chatId }) return
            viewModelScope.launch {
                val result =
                    if (chatId in folder.chatIds) {
                        folders.removeChat(folderId, chatId)
                    } else {
                        folders.addChat(folderId, chatId)
                    }
                if (result is Outcome.Failure) effectChannel.send(LocalFoldersEffect.ShowError(result.error))
            }
        }

        private suspend fun finish(result: Outcome<*>) {
            when (result) {
                is Outcome.Success -> closeDialog()
                is Outcome.Failure -> effectChannel.send(LocalFoldersEffect.ShowError(result.error))
            }
        }

        private fun openDialog(
            kind: String,
            folderId: Long?,
            title: String = "",
        ) {
            savedStateHandle[KEY_DIALOG_FOLDER] = folderId
            savedStateHandle[KEY_TITLE] = title
            savedStateHandle[KEY_DIALOG] = kind
        }

        private fun closeDialog() {
            savedStateHandle[KEY_DIALOG] = null
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
            const val KEY_SELECTED = "localFolders.selected"
            const val KEY_DIALOG = "localFolders.dialog"
            const val KEY_DIALOG_FOLDER = "localFolders.dialogFolder"
            const val KEY_TITLE = "localFolders.title"
            const val DIALOG_ADD = "add"
            const val DIALOG_RENAME = "rename"
            const val DIALOG_DELETE = "delete"
            const val DIALOG_PICK = "pick"

            fun dialogOf(
                kind: String?,
                id: Long?,
                title: String,
            ): LocalFoldersDialog? =
                when (kind) {
                    DIALOG_ADD -> LocalFoldersDialog.Add(title)
                    DIALOG_RENAME -> id?.let { LocalFoldersDialog.Rename(it, title) }
                    DIALOG_DELETE -> id?.let(LocalFoldersDialog::Delete)
                    DIALOG_PICK -> id?.let(LocalFoldersDialog::PickChats)
                    else -> null
                }
        }
    }
