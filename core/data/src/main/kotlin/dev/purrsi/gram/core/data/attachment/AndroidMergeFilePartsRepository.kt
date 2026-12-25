package dev.purrsi.gram.core.data.attachment

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.purrsi.gram.core.common.Dispatcher
import dev.purrsi.gram.core.common.PurrsiDispatchers.IO
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.MergeFilePartsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [MergeFilePartsRepository] on Android's document picker. It reads every selected part through [ContentSource],
 * checks that the names describe one complete `name.ext.partNofM` set, and streams the parts into a new file under
 * `filesDir/merged-files`. Nothing is held in memory whole and no upload-size limit is imposed; a failed or cancelled
 * merge deletes its partial directory.
 */
@Singleton
class AndroidMergeFilePartsRepository
    @Inject
    constructor(
        @ApplicationContext context: Context,
        @param:Dispatcher(IO) private val io: CoroutineDispatcher,
    ) : MergeFilePartsRepository {
        private val content = AndroidContentSource(context.contentResolver)
        private val root = File(context.filesDir, DIRECTORY)

        override suspend fun merge(partUris: List<String>): Outcome<String> =
            withContext(io) {
                val parts = partUris.mapNotNull(::readPart)
                if (parts.size != partUris.size || !parts.isComplete()) {
                    Outcome.Failure(DomainError.FileUnavailable)
                } else {
                    write(parts.sortedBy { it.number })
                }
            }

        /** Writes [parts] into a new directory and returns its merged file, or deletes the partial directory. */
        private suspend fun write(parts: List<Part>): Outcome<String> {
            val directory = File(root, UUID.randomUUID().toString())
            if (!directory.mkdirs()) return Outcome.Failure(DomainError.FileUnavailable)
            val output = File(directory, safeFileName(parts.first().baseName))
            var complete = false
            return try {
                writeParts(parts, output)
                complete = output.isFile && output.length() > 0L
                if (complete) Outcome.Success(output.path) else Outcome.Failure(DomainError.FileUnavailable)
            } catch (_: IOException) {
                Outcome.Failure(DomainError.FileUnavailable)
            } catch (_: SecurityException) {
                Outcome.Failure(DomainError.FileUnavailable)
            } finally {
                if (!complete) directory.deleteRecursively()
            }
        }

        /** Streams every [part] into [output], checking cancellation between buffers. */
        private suspend fun writeParts(
            parts: List<Part>,
            output: File,
        ) {
            output.outputStream().use { sink ->
                val buffer = ByteArray(BUFFER_SIZE)
                for (part in parts) {
                    currentCoroutineContext().ensureActive()
                    val input = content.open(part.uri) ?: throw IOException("Cannot open a file part")
                    input.use { source -> copy(source, sink, buffer) }
                }
            }
        }

        /** Copies [source] to [sink] through [buffer] without loading the part into memory. */
        private suspend fun copy(
            source: InputStream,
            sink: OutputStream,
            buffer: ByteArray,
        ) {
            while (true) {
                currentCoroutineContext().ensureActive()
                val read = source.read(buffer)
                if (read < 0) return
                if (read > 0) sink.write(buffer, 0, read)
            }
        }

        /** The part described by the display name of [uri], or null when its name is not `name.ext.partNofM`. */
        private fun readPart(uri: String): Part? =
            content
                .describe(uri)
                .displayName
                ?.let { PART_NAME.matchEntire(it) }
                ?.let { match ->
                    val number = match.groupValues[NUMBER_GROUP].toIntOrNull()
                    val total = match.groupValues[TOTAL_GROUP].toIntOrNull()
                    if (number != null && total != null && number in 1..total) {
                        Part(uri = uri, baseName = match.groupValues[BASE_NAME_GROUP], number = number, total = total)
                    } else {
                        null
                    }
                }

        /** Whether these are exactly parts 1 through [Part.total] of one base name and total. */
        private fun List<Part>.isComplete(): Boolean {
            val first = firstOrNull() ?: return false
            return size == first.total &&
                all { it.baseName == first.baseName && it.total == first.total } &&
                sortedBy { it.number }.withIndex().all { (index, part) -> part.number == index + FIRST_PART }
        }

        private data class Part(
            val uri: String,
            val baseName: String,
            val number: Int,
            val total: Int,
        )

        private companion object {
            const val DIRECTORY = "merged-files"
            const val BUFFER_SIZE = 64 * 1024
            const val FIRST_PART = 1
            const val BASE_NAME_GROUP = 1
            const val NUMBER_GROUP = 2
            const val TOTAL_GROUP = 3
            val PART_NAME = Regex("""^(.*)\.part([1-9][0-9]*)of([1-9][0-9]*)$""")
        }
    }
