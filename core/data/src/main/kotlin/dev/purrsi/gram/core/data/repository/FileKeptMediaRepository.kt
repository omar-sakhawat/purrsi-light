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
import dev.purrsi.gram.core.data.updates.updatesOf
import dev.purrsi.gram.core.domain.model.KeptMedia
import dev.purrsi.gram.core.domain.repository.KeptMediaRepository
import dev.purrsi.gram.core.tdlib.AccountSlot
import dev.purrsi.gram.core.tdlib.TdlibClient
import dev.purrsi.gram.core.tdlib.TdlibDirectories
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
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
import org.drinkless.tdlib.TdApi
import java.io.File
import java.io.IOException
import javax.inject.Inject

/**
 * [KeptMediaRepository] on a file of the account's own directory (`kept-media.txt`) beside the copies themselves in
 * `kept-media/` — the owner's 2026-12-24 order, on this device only: it listens to TDLib's updates itself, and a
 * view-once photo or video that arrives (or appears through an edit) is downloaded and copied into the app's storage
 * before anyone opens it, while the switch is on. The newest [MAX_KEPT] stay, and everything goes when the account
 * logs out (a [TdlibUpdateCache] for that). The demo keeps its media in memory only. Nothing of it leaves the device
 * or is logged.
 */
@AccountScoped
class FileKeptMediaRepository internal constructor(
    private val client: TdlibClient,
    private val scope: CoroutineScope,
    private val dir: File?,
    private val io: CoroutineDispatcher,
) : KeptMediaRepository,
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
        dir = if (slot.isDemo) null else TdlibDirectories.of(context.filesDir, slot).root,
        io = io,
    )

    /** Everything kept; null until read. */
    private val store = MutableStateFlow<KeptMediaStore?>(null)
    private val mutex = Mutex()

    init {
        // Subscribed before the constructor returns, as for every TdlibUpdateCache.
        val router = client.updateRouter(scope)
        router.onSessionEnd { scope.launch { clear() } }
        scope.launch {
            router.updatesOf<TdApi.UpdateNewMessage>().collect { update ->
                keepIfSecretContent(update.message.chatId, update.message.id, update.message.content)
            }
        }
        scope.launch {
            router.updatesOf<TdApi.UpdateMessageContent>().collect { update ->
                keepIfSecretContent(update.chatId, update.messageId, update.newContent)
            }
        }
    }

    override val keepViewOnceEnabled: Flow<Boolean> = loaded { it.keepViewOnce }

    override val media: Flow<ImmutableList<KeptMedia>> =
        loaded { store -> store.media.sortedByDescending { it.keptAt }.toImmutableList() }

    override suspend fun setKeepViewOnceEnabled(enabled: Boolean): Outcome<Unit> =
        change { store -> store.copy(keepViewOnce = enabled) }

    override suspend fun clear(): Outcome<Unit> =
        change { store -> store.copy(media = emptyList()) }.also {
            withContext(io) { mediaDirOf(dir)?.listFiles()?.forEach { file -> file.delete() } }
        }

    /** Keeps the view-once photo or video [content] of message [messageId] of chat [chatId], where it is one. */
    private suspend fun keepIfSecretContent(
        chatId: Long,
        messageId: Long,
        content: TdApi.MessageContent,
    ) {
        val target = secretMediaOf(content) ?: return
        val enabled = loadedOnce().keepViewOnce
        if (!enabled) return
        keepMedia(chatId, messageId, target.first, target.second)
    }

    /** Downloads the file [fileId], waits for it, and copies it into the kept-media directory, then records it. */
    private suspend fun keepMedia(
        chatId: Long,
        messageId: Long,
        fileId: Int,
        isVideo: Boolean,
    ) {
        val already = loadedOnce().media.any { it.chatId == chatId && it.messageId == messageId }
        if (already) return
        when (client.request(TdApi.DownloadFile(fileId, DOWNLOAD_PRIORITY, 0, 0, false))) {
            is Outcome.Success, is Outcome.Failure -> Unit
        }
        val name = "${chatId}_$messageId.${if (isVideo) "mp4" else "jpg"}"
        val copy = copyDownloaded(fileId, name)
        if (copy != null) recordKept(chatId, messageId, isVideo, copy)
    }

    /**
     * The kept copy of downloaded file [fileId] named [name] in the kept-media directory; null where it never
     * lands.
     */
    private suspend fun copyDownloaded(
        fileId: Int,
        name: String,
    ): File? {
        val directory = mediaDirOf(dir)
        val source = if (directory == null) null else awaitDownloadedPath(client, fileId)
        return if (directory == null || source == null) {
            null
        } else {
            withContext(io) {
                try {
                    directory.mkdirs()
                    File(source).copyTo(File(directory, name), overwrite = true)
                } catch (_: IOException) {
                    null
                }
            }
        }
    }

    /** Records the kept copy [copy] of message [messageId] of chat [chatId], its sender asked of TDLib. */
    private suspend fun recordKept(
        chatId: Long,
        messageId: Long,
        isVideo: Boolean,
        copy: File,
    ) {
        val sender = senderNameOf(client, chatId)
        val now = System.currentTimeMillis() / MILLIS_PER_SECOND
        val kept = KeptMedia(chatId, messageId, sender, isVideo, copy.absolutePath, now)
        change { store ->
            val all = store.media + kept
            val (dropped, kept2) = prunedMedia(all)
            withContext(io) { dropped.forEach { File(it.path).delete() } }
            store.copy(media = kept2)
        }
    }

    private fun <T> loaded(map: (KeptMediaStore) -> T): Flow<T> =
        flow {
            loadedOnce()
            emitAll(store.filterNotNull().map(map))
        }.distinctUntilChanged()

    private suspend fun loadedOnce(): KeptMediaStore {
        store.value?.let { return it }
        return mutex.withLock {
            store.value ?: withContext(io) { readKeptMedia(indexFile()) }.also { store.value = it }
        }
    }

    private suspend fun change(transform: suspend (KeptMediaStore) -> KeptMediaStore): Outcome<Unit> =
        mutex.withLock {
            val current = store.value ?: withContext(io) { readKeptMedia(indexFile()) }.also { store.value = it }
            val next = transform(current)
            store.value = next
            try {
                indexFile()?.let { target -> withContext(io) { writeKeptMedia(target, next) } }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Kept media not saved: ${error.message}"))
            }
        }

    private fun indexFile(): File? = dir?.resolve(INDEX_FILE_NAME)

    internal companion object {
        const val INDEX_FILE_NAME = "kept-media.txt"

        /** The most view-once items kept; older ones' files are deleted. */
        const val MAX_KEPT = 200

        /** The most bytes the kept copies may take together, so old phones never fill up. */
        const val MAX_TOTAL_BYTES = 256L * 1024 * 1024

        // The lowest priority, so a kept copy's download always yields to what the user is looking at — old,
        // weak phones stay quick (the owner's 2026-12-24 order, «keep26»).
        private const val DOWNLOAD_PRIORITY = 1
        private const val MILLIS_PER_SECOND = 1000L
    }
}

/** How long a kept copy's download is waited for: two minutes of half-second looks. */
private const val DOWNLOAD_ATTEMPTS = 240
private const val DOWNLOAD_POLL_MILLIS = 500L

/**
 * What goes and what stays of [all] kept items, the oldest going first, until at most [FileKeptMediaRepository.MAX_KEPT]
 * items remain and their files take at most [FileKeptMediaRepository.MAX_TOTAL_BYTES] — old, weak phones keep
 * working (the owner's 2026-12-24 order, «keep26»): the count alone would let two hundred videos fill a small phone.
 */
private fun prunedMedia(all: List<KeptMedia>): Pair<List<KeptMedia>, List<KeptMedia>> {
    val newestFirst = all.sortedByDescending { it.keptAt }
    var bytes = 0L
    val staying =
        newestFirst
            .take(FileKeptMediaRepository.MAX_KEPT)
            .takeWhile { media ->
                val size = File(media.path).length()
                val fits = bytes + size <= FileKeptMediaRepository.MAX_TOTAL_BYTES
                if (fits) bytes += size
                fits
            }.toMutableList()
    val dropped = all.filterNot { it in staying }
    return dropped to staying
}

/** The directory the kept copies live in, beside the account's other files; null in the demo. */
private fun mediaDirOf(dir: File?): File? = dir?.resolve(MEDIA_DIR_NAME)

/** The name of the kept copies' own directory, under the account's files. */
private const val MEDIA_DIR_NAME = "kept-media"

/** The file id and whether it is a video, where [content] is a view-once photo or video. */
private fun secretMediaOf(content: TdApi.MessageContent): Pair<Int, Boolean>? =
    when (content) {
        is TdApi.MessagePhoto -> {
            val secret = content.isSecret
            val size = content.photo.sizes.lastOrNull()
            if (secret && size != null) size.photo.id to false else null
        }

        is TdApi.MessageVideo -> {
            if (content.isSecret) content.video.video.id to true else null
        }

        else -> {
            null
        }
    }

/** The file's path once its download completes; null when it never does in time. */
private suspend fun awaitDownloadedPath(
    client: TdlibClient,
    fileId: Int,
): String? {
    var attempt = 0
    while (attempt < DOWNLOAD_ATTEMPTS) {
        val answer = client.request(TdApi.GetFile(fileId))
        if (answer is Outcome.Success && answer.value.local.isDownloadingCompleted) {
            return answer.value.local.path
        }
        attempt++
        delay(DOWNLOAD_POLL_MILLIS)
    }
    return null
}

/** Who sent in chat [chatId], as TDLib names the chat now; empty when it cannot be read. */
private suspend fun senderNameOf(
    client: TdlibClient,
    chatId: Long,
): String =
    when (val chat = client.request(TdApi.GetChat(chatId))) {
        is Outcome.Success -> chat.value.title
        is Outcome.Failure -> ""
    }

/** The switch and the kept items. */
private data class KeptMediaStore(
    val keepViewOnce: Boolean = true,
    val media: List<KeptMedia> = emptyList(),
)

private const val KIND_SWITCH = "V"
private const val KIND_MEDIA = "M"
private const val SWITCH_FIELDS = 2
private const val MEDIA_FIELDS = 7
private const val FIELD_FIRST = 1
private const val FIELD_SECOND = 2
private const val FIELD_THIRD = 3
private const val FIELD_FOURTH = 4
private const val FIELD_FIFTH = 5
private const val FIELD_SIXTH = 6

private fun readKeptMedia(file: File?): KeptMediaStore {
    val lines =
        try {
            file?.takeIf { it.isFile }?.readLines().orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    var store = KeptMediaStore()
    for (line in lines) {
        val fields = line.split('\t')
        store =
            when {
                fields.size == SWITCH_FIELDS && fields[0] == KIND_SWITCH -> {
                    store.copy(keepViewOnce = fields[FIELD_FIRST] == "1")
                }

                fields.size >= MEDIA_FIELDS && fields[0] == KIND_MEDIA -> {
                    val kept = decodeMedia(fields)
                    if (kept == null) store else store.copy(media = store.media + kept)
                }

                else -> {
                    store
                }
            }
    }
    return store
}

private fun decodeMedia(fields: List<String>): KeptMedia? {
    val chatId = fields[FIELD_FIRST].toLongOrNull()
    val messageId = fields[FIELD_SECOND].toLongOrNull()
    return if (chatId == null || messageId == null) {
        null
    } else {
        KeptMedia(
            chatId = chatId,
            messageId = messageId,
            sender = unescape(fields[FIELD_THIRD]),
            isVideo = fields[FIELD_FOURTH] == "1",
            path = unescape(fields[FIELD_FIFTH]),
            keptAt = fields[FIELD_SIXTH].toLongOrNull() ?: 0,
        )
    }
}

private fun writeKeptMedia(
    file: File,
    store: KeptMediaStore,
) {
    val text =
        buildString {
            append(KIND_SWITCH)
                .append('\t')
                .append(if (store.keepViewOnce) "1" else "0")
                .append('\n')
            for (kept in store.media) {
                append(KIND_MEDIA)
                    .append('\t')
                    .append(kept.chatId)
                    .append('\t')
                    .append(kept.messageId)
                    .append('\t')
                    .append(escape(kept.sender))
                    .append('\t')
                    .append(if (kept.isVideo) "1" else "0")
                    .append('\t')
                    .append(escape(kept.path))
                    .append('\t')
                    .append(kept.keptAt)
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
