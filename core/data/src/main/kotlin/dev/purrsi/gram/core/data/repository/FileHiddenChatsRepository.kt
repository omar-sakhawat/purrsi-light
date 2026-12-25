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
import dev.purrsi.gram.core.domain.model.HiddenChat
import dev.purrsi.gram.core.domain.repository.HiddenChatsRepository
import dev.purrsi.gram.core.tdlib.AccountSlot
import dev.purrsi.gram.core.tdlib.TdlibClient
import dev.purrsi.gram.core.tdlib.TdlibDirectories
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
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
 * [HiddenChatsRepository] on a file of the account's own directory (`hidden-chats.txt`) — the owner's 2026-12-24
 * order, on this device only, unlimited, everything deleted when the account logs out (a [TdlibUpdateCache] for
 * that). The demo keeps its hidden chats in memory only. Nothing of it leaves the device or is logged.
 */
@AccountScoped
class FileHiddenChatsRepository internal constructor(
    client: TdlibClient,
    scope: CoroutineScope,
    private val file: File?,
    private val io: CoroutineDispatcher,
) : HiddenChatsRepository,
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
    private val store = MutableStateFlow<List<HiddenChat>?>(null)
    private val mutex = Mutex()

    init {
        // Subscribed before the constructor returns, as for every TdlibUpdateCache.
        client.updateRouter(scope).onSessionEnd { scope.launch { clearAll() } }
    }

    override val hidden: Flow<ImmutableList<HiddenChat>> =
        flow {
            loadedOnce()
            emitAll(store.filterNotNull().map { list -> list.sortedByDescending { it.hiddenAt }.toImmutableList() })
        }.distinctUntilChanged()

    override fun isHidden(chatId: Long): Flow<Boolean> = hidden.map { list -> list.any { it.chatId == chatId } }

    override suspend fun hide(chatId: Long): Outcome<Unit> =
        change { current ->
            if (current.any { it.chatId == chatId }) {
                current
            } else {
                current + HiddenChat(chatId = chatId, hiddenAt = System.currentTimeMillis() / MILLIS_PER_SECOND)
            }
        }

    override suspend fun unhide(chatId: Long): Outcome<Unit> =
        change { current -> current.filterNot { it.chatId == chatId } }

    private suspend fun clearAll() {
        mutex.withLock {
            store.value = emptyList()
            withContext(io) { file?.delete() }
        }
    }

    private suspend fun loadedOnce(): List<HiddenChat> {
        store.value?.let { return it }
        return mutex.withLock {
            store.value ?: withContext(io) { readHiddenChats(file) }.also { store.value = it }
        }
    }

    private suspend fun change(transform: (List<HiddenChat>) -> List<HiddenChat>): Outcome<Unit> =
        mutex.withLock {
            val current = store.value ?: withContext(io) { readHiddenChats(file) }.also { store.value = it }
            val next = transform(current)
            store.value = next
            try {
                file?.let { target -> withContext(io) { writeHiddenChats(target, next) } }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Hidden chats not saved: ${error.message}"))
            }
        }

    internal companion object {
        const val FILE_NAME = "hidden-chats.txt"
        private const val MILLIS_PER_SECOND = 1000L
    }
}

private const val KIND_HIDDEN = "H"
private const val HIDDEN_FIELDS = 3

private fun readHiddenChats(file: File?): List<HiddenChat> {
    val lines =
        try {
            file?.takeIf { it.isFile }?.readLines().orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    return lines.mapNotNull { line ->
        val fields = line.split('\t')
        val chatId = fields.getOrNull(1)?.toLongOrNull()
        if (fields.size >= HIDDEN_FIELDS && fields[0] == KIND_HIDDEN && chatId != null) {
            HiddenChat(chatId = chatId, hiddenAt = fields[2].toLongOrNull() ?: 0)
        } else {
            null
        }
    }
}

private fun writeHiddenChats(
    file: File,
    hidden: List<HiddenChat>,
) {
    val text =
        buildString {
            for (chat in hidden) {
                append(KIND_HIDDEN)
                    .append('\t')
                    .append(chat.chatId)
                    .append('\t')
                    .append(chat.hiddenAt)
                    .append('\n')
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
