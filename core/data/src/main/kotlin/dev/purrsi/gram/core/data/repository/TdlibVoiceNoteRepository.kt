package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.Dispatcher
import dev.purrsi.gram.core.common.PurrsiDispatchers.IO
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.data.attachment.UploadFiles
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toInputMessageReplyTo
import dev.purrsi.gram.core.data.mapper.toInputMessageVoiceNote
import dev.purrsi.gram.core.data.voice.MediaVoiceEffectProcessor
import dev.purrsi.gram.core.data.voice.MediaVoiceNoteCutter
import dev.purrsi.gram.core.data.voice.VoiceNoteCutter
import dev.purrsi.gram.core.data.voice.VoiceNoteEffectProcessor
import dev.purrsi.gram.core.domain.model.RecordedVoiceNote
import dev.purrsi.gram.core.domain.model.ReplyTarget
import dev.purrsi.gram.core.domain.model.SendOptions
import dev.purrsi.gram.core.domain.model.VoiceEffect
import dev.purrsi.gram.core.domain.repository.VoiceChangerRepository
import dev.purrsi.gram.core.domain.repository.VoiceNoteRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject

/**
 * [VoiceNoteRepository] on TDLib and the app's upload cache ([UploadFiles]): each recording in a directory of its own
 * in `uploads/`, as `voice.<extension>`, on [io]; deleted with its directory once TDLib uploaded it (`UploadCleaner`),
 * when it is discarded, or when TDLib refuses it. A trimmed recording is cut into a new directory of its own by
 * [cutter] ([MediaVoiceNoteCutter] in the app), the recording deleted then.
 */
@AccountScoped
class TdlibVoiceNoteRepository internal constructor(
    private val client: TdlibClient,
    private val files: UploadFiles,
    private val cutter: VoiceNoteCutter,
    private val io: CoroutineDispatcher,
    private val scope: CoroutineScope,
    // Null where options go as given; the app always has one.
    private val sendDefaults: SendDefaults? = null,
    // Null where no voice changer is chosen; the app always has one.
    private val voiceChanger: VoiceChangerRepository? = null,
    private val effectProcessor: VoiceNoteEffectProcessor = MediaVoiceEffectProcessor,
) : VoiceNoteRepository {
    @Inject
    constructor(
        client: TdlibClient,
        files: UploadFiles,
        @Dispatcher(IO) io: CoroutineDispatcher,
        @ApplicationScope scope: CoroutineScope,
        sendDefaults: SendDefaults,
        voiceChanger: VoiceChangerRepository,
    ) : this(client, files, MediaVoiceNoteCutter, io, scope, sendDefaults, voiceChanger)

    override suspend fun newVoiceNoteFile(extension: String): Outcome<String> =
        withContext(io) {
            try {
                val file = File(files.newUploadDirectory(), "$VOICE_NOTE.$extension")
                if (!file.createNewFile()) throw IOException("Cannot create a voice note file")
                Outcome.Success(file.path)
            } catch (_: IOException) {
                Outcome.Failure(DomainError.FileUnavailable)
            }
        }

    override fun discardVoiceNote(path: String) {
        scope.launch(io) { files.deleteUploads(listOf(path)) }
    }

    override suspend fun trimVoiceNote(
        path: String,
        startMillis: Long,
        endMillis: Long,
    ): Outcome<String> =
        withContext(io) {
            val target =
                try {
                    File(files.newUploadDirectory(), "$VOICE_NOTE.${File(path).extension}")
                } catch (_: IOException) {
                    return@withContext Outcome.Failure(DomainError.FileUnavailable)
                }
            if (cutter.cut(path, target.path, startMillis * MICROS_PER_MILLI, endMillis * MICROS_PER_MILLI)) {
                files.deleteUploads(listOf(path))
                Outcome.Success(target.path)
            } else {
                files.deleteUploads(listOf(target.path))
                Outcome.Failure(DomainError.FileUnavailable)
            }
        }

    /** `sendMessage` of the voice note; a refused one's file is deleted. */
    override suspend fun sendVoiceNote(
        chatId: Long,
        voiceNote: RecordedVoiceNote,
        options: SendOptions,
        replyTo: ReplyTarget?,
    ): Outcome<Unit> {
        val changed = withContext(io) { applyChosenEffect(voiceNote) }
        val content = changed.toInputMessageVoiceNote()
        val resolved = sendDefaults?.resolve(options) ?: options
        val result = client.sendMessage(chatId, content, resolved, replyTo?.toInputMessageReplyTo())
        if (result is Outcome.Failure) discardVoiceNote(changed.path)
        return result
    }

    /**
     * [voiceNote] as the voice changer's chosen effect leaves it: a new, processed file of a new duration, the
     * recording deleted — or [voiceNote] untouched, exactly as recorded, when no effect is chosen or the device
     * cannot process it, so sending never fails because of the changer.
     */
    private suspend fun applyChosenEffect(voiceNote: RecordedVoiceNote): RecordedVoiceNote {
        val effect = voiceChanger?.effect?.first() ?: VoiceEffect.Original
        val target =
            if (effect == VoiceEffect.Original) {
                null
            } else {
                try {
                    File(files.newUploadDirectory(), "$VOICE_NOTE.m4a")
                } catch (_: IOException) {
                    null
                }
            }
        return when {
            target == null -> {
                voiceNote
            }

            !effectProcessor.apply(voiceNote.path, target.path, effect) -> {
                effectProcessor.deleteQuietly(target.path)
                voiceNote
            }

            else -> {
                files.deleteUploads(listOf(voiceNote.path))
                voiceNote.copy(path = target.path, duration = effect.adjustedDuration(voiceNote.duration))
            }
        }
    }

    private companion object {
        /** The name of a voice note's file, before its format's extension. */
        const val VOICE_NOTE = "voice"

        const val MICROS_PER_MILLI = 1_000L
    }
}
