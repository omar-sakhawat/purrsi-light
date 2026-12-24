package dev.purrsi.gram.core.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.Dispatcher
import dev.purrsi.gram.core.common.PurrsiDispatchers.IO
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.updates.updateRouter
import dev.purrsi.gram.core.domain.model.LocalFolder
import dev.purrsi.gram.core.domain.repository.LocalFolderRepository
import dev.purrsi.gram.core.tdlib.AccountSlot
import dev.purrsi.gram.core.tdlib.TdlibClient
import dev.purrsi.gram.core.tdlib.TdlibDirectories
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject

/**
 * [LocalFolderRepository] on a file of the account's own directory (`local-folders.txt`) — the owner's 2026-12-24
 * order, on this device only, with no limit on folders or their chats, and everything deleted when the account logs
 * out (a [TdlibUpdateCache] for that). The demo keeps its folders in memory only. Nothing of it leaves the device or
 * is logged.
 */
@AccountScoped
class FileLocalFolderRepository internal constructor(
    client: TdlibClient,
    scope: CoroutineScope,
    private val file: File?,
    private val io: CoroutineDispatcher,
) : LocalFolderRepository,
    TdlibUpdateCache {
    @Inject
    constructor(
        client: TdlibClient,
        slot: AccountSlot,
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(IO) io: CoroutineDispatcher,
    ) : this(
        client = client,
        scope = scope,
        file = if (slot.isDemo) null else TdlibDirectories.of(context.filesDir, slot).root.resolve(FILE_NAME),
        io = io,
    )

    /** Everything; null until read. */
    private val store = MutableStateFlow<LocalFolderStore?>(null)
    private val mutex = Mutex()

    init {
        // Subscribed before the constructor returns, as for every TdlibUpdateCache.
        client.updateRouter(scope).onSessionEnd { scope.launch { clear() } }
    }

    override val folders: Flow<ImmutableList<LocalFolder>> =
        flow {
            loadedOnce()
            emitAll(store.filterNotNull().map { it.folders.toImmutableList() })
        }.distinctUntilChanged()

    override suspend fun create(title: String): Outcome<Long> {
        val name = title.trim()
        if (name.isEmpty()) {
            return Outcome.Failure(DomainError.Unknown(code = 0, message = "A local folder needs a name"))
        }
        var made = 0L
        val result =
            change { current ->
                made = (current.folders.maxOfOrNull { it.id } ?: 0L) + 1L
                current.copy(folders = current.folders + LocalFolder(id = made, title = name))
            }
        return when (result) {
            is Outcome.Success -> Outcome.Success(made)
            is Outcome.Failure -> result
        }
    }

    override suspend fun rename(
        id: Long,
        title: String,
    ): Outcome<Unit> {
        val name = title.trim()
        return if (name.isEmpty()) {
            Outcome.Failure(DomainError.Unknown(code = 0, message = "A local folder needs a name"))
        } else {
            change { current -> current.withFolder(id) { it.copy(title = name) } }
        }
    }

    override suspend fun delete(id: Long): Outcome<Unit> =
        change { current -> current.copy(folders = current.folders.filterNot { it.id == id }) }

    override suspend fun addChat(
        id: Long,
        chatId: Long,
    ): Outcome<Unit> =
        change { current ->
            current.withFolder(id) { folder ->
                if (chatId in
                    folder.chatIds
                ) {
                    folder
                } else {
                    folder.copy(chatIds = (folder.chatIds + chatId).toPersistentList())
                }
            }
        }

    override suspend fun removeChat(
        id: Long,
        chatId: Long,
    ): Outcome<Unit> =
        change { current -> current.withFolder(id) { it.copy(chatIds = (it.chatIds - chatId).toPersistentList()) } }

    private suspend fun clear() {
        mutex.withLock {
            store.value = LocalFolderStore()
            withContext(io) { file?.delete() }
        }
    }

    private suspend fun loadedOnce(): LocalFolderStore {
        store.value?.let { return it }
        return mutex.withLock {
            store.value ?: withContext(io) { readLocalFolders(file) }.also { store.value = it }
        }
    }

    private suspend fun change(transform: (LocalFolderStore) -> LocalFolderStore): Outcome<Unit> =
        mutex.withLock {
            val current = store.value ?: withContext(io) { readLocalFolders(file) }.also { store.value = it }
            val next = transform(current)
            store.value = next
            try {
                file?.let { target -> withContext(io) { writeLocalFolders(target, next) } }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Local folders not saved: ${error.message}"))
            }
        }

    internal companion object {
        const val FILE_NAME = "local-folders.txt"
    }
}

/** The folders, in the order they were made. */
private data class LocalFolderStore(
    val folders: List<LocalFolder> = emptyList(),
) {
    /** The store with folder [id] changed by [transform]; the store itself when no such folder exists. */
    fun withFolder(
        id: Long,
        transform: (LocalFolder) -> LocalFolder,
    ): LocalFolderStore = copy(folders = folders.map { if (it.id == id) transform(it) else it })
}

private const val KIND_FOLDER = "F"
private const val KIND_CHAT = "C"
private const val FOLDER_FIELDS = 3
private const val CHAT_FIELDS = 3
private const val FIELD_ID = 1
private const val FIELD_TITLE_OR_CHAT = 2

private fun readLocalFolders(file: File?): LocalFolderStore {
    val lines =
        try {
            file?.takeIf { it.isFile }?.readLines().orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    var folders = emptyList<LocalFolder>()
    for (line in lines) {
        val fields = line.split('\t')
        folders =
            when {
                fields.size >= FOLDER_FIELDS && fields[0] == KIND_FOLDER -> {
                    val id = fields[FIELD_ID].toLongOrNull()
                    if (id ==
                        null
                    ) {
                        folders
                    } else {
                        folders + LocalFolder(id = id, title = unescape(fields[FIELD_TITLE_OR_CHAT]))
                    }
                }

                fields.size >= CHAT_FIELDS && fields[0] == KIND_CHAT -> {
                    val id = fields[FIELD_ID].toLongOrNull()
                    val chatId = fields[FIELD_TITLE_OR_CHAT].toLongOrNull()
                    if (id == null || chatId == null) {
                        folders
                    } else {
                        folders.map { folder ->
                            if (folder.id ==
                                id
                            ) {
                                folder.copy(chatIds = (folder.chatIds + chatId).toPersistentList())
                            } else {
                                folder
                            }
                        }
                    }
                }

                else -> {
                    folders
                }
            }
    }
    return LocalFolderStore(folders)
}

private fun writeLocalFolders(
    file: File,
    store: LocalFolderStore,
) {
    val text =
        buildString {
            for (folder in store.folders) {
                append(KIND_FOLDER)
                    .append('\t')
                    .append(folder.id)
                    .append('\t')
                    .append(escape(folder.title))
                    .append('\n')
                for (chatId in folder.chatIds) {
                    append(KIND_CHAT)
                        .append('\t')
                        .append(folder.id)
                        .append('\t')
                        .append(chatId)
                        .append('\n')
                }
            }
        }
    file.parentFile?.mkdirs()
    val temp = File(file.parentFile, file.name + ".tmp")
    temp.writeText(text)
    if (!temp.renameTo(file)) {
        file.delete()
        temp.renameTo(file)
    }
}
