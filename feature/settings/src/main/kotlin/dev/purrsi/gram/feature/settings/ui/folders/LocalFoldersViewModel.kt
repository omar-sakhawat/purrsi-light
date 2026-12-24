package dev.purrsi.gram.feature.settings.ui.folders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.LocalFolder
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.LocalFolderRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The user's own chat folders on this device (the owner's 2026-12-24 order, «هیچ محدودیت نمی‌خوام»): as many
 * folders as they like, each with as many chats as they like, made and changed through [LocalFolderRepository].
 * [pickedFolderId] is the folder open on the page; [mainChats] names its chats and fills the picker that adds more
 * from the main list.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class LocalFoldersViewModel
    @Inject
    constructor(
        private val folders: LocalFolderRepository,
        private val chats: ChatRepository,
    ) : ViewModel() {
        /** Every local folder, in the order they were made. */
        val localFolders: StateFlow<ImmutableList<LocalFolder>> =
            folders.folders.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                persistentListOf(),
            )

        /** The main list's chats, for naming a folder's chats and picking more. */
        val mainChats: StateFlow<ImmutableList<Chat>> =
            chats
                .chatList(ChatListType.Main)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), persistentListOf())

        /** The folder open on the page; null shows the list of them all. */
        val pickedFolderId: MutableStateFlow<Long?> = MutableStateFlow(null)

        /** The open folder, with its chats named from the main list (chats it does not hold left unnamed). */
        val pickedFolder: StateFlow<LocalFolder?> =
            combine(pickedFolderId, localFolders) { id, all -> all.firstOrNull { it.id == id } }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

        /** The open folder's chats that the main list knows, in the folder's order. */
        val pickedChats: StateFlow<ImmutableList<Chat>> =
            combine(pickedFolder, mainChats) { folder, main ->
                val byId = main.associateBy { it.id }
                folder
                    ?.chatIds
                    ?.mapNotNull(byId::get)
                    .orEmpty()
                    .toImmutableList()
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), persistentListOf())

        init {
            viewModelScope.launch { chats.loadChats(ChatListType.Main) }
        }

        fun createFolder(title: String) {
            viewModelScope.launch {
                folders.create(title)
            }
        }

        fun renameFolder(
            id: Long,
            title: String,
        ) {
            viewModelScope.launch { folders.rename(id, title) }
        }

        fun deleteFolder(id: Long) {
            viewModelScope.launch {
                folders.delete(id)
                if (pickedFolderId.value == id) pickedFolderId.value = null
            }
        }

        fun openFolder(id: Long?) {
            pickedFolderId.value = id
        }

        fun toggleChat(
            folderId: Long,
            chatId: Long,
        ) {
            viewModelScope.launch {
                val folder = localFolders.value.firstOrNull { it.id == folderId } ?: return@launch
                if (chatId in
                    folder.chatIds
                ) {
                    folders.removeChat(folderId, chatId)
                } else {
                    folders.addChat(folderId, chatId)
                }
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
