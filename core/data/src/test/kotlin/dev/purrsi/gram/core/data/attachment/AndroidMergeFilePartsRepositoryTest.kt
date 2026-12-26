package dev.purrsi.gram.core.data.attachment

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayInputStream
import java.io.File

/** The streaming merge of picked parts, including ordering, validation, and cleanup after a failed read. */
class AndroidMergeFilePartsRepositoryTest {
    @TempDir
    lateinit var root: File

    private val content = FakeContentSource()

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun repository(scheduler: TestCoroutineScheduler) =
        AndroidMergeFilePartsRepository(content, root, UnconfinedTestDispatcher(scheduler))

    private fun add(
        uri: String,
        name: String,
        vararg bytes: Byte,
    ) {
        content.add(uri, name, "application/octet-stream", bytes = byteArrayOf(*bytes))
    }

    @Test
    fun `parts are joined in number order under their original name`() =
        runTest {
            add("content://part2", "file.bin.part2of3", 2)
            add("content://part1", "file.bin.part1of3", 1)
            add("content://part3", "file.bin.part3of3", 3)

            val result =
                repository(testScheduler).merge(
                    listOf("content://part2", "content://part1", "content://part3"),
                )
            val path = (result as Outcome.Success).value

            assertEquals("file.bin", File(path).name)
            assertEquals(listOf<Byte>(1, 2, 3), File(path).readBytes().toList())
        }

    @Test
    fun `an incomplete or mixed set is rejected before writing`() =
        runTest {
            add("content://part1", "file.bin.part1of2", 1)
            add("content://other", "other.bin.part2of3", 2)

            assertEquals(
                Outcome.Failure(DomainError.FileUnavailable),
                repository(testScheduler).merge(listOf("content://part1")),
            )
            assertEquals(
                Outcome.Failure(DomainError.FileUnavailable),
                repository(testScheduler).merge(listOf("content://part1", "content://other")),
            )
            assertTrue(root.listFiles().orEmpty().isEmpty())
        }

    @Test
    fun `an unreadable part removes the partial merged directory`() =
        runTest {
            add("content://part1", "file.bin.part1of2", 1)
            add("content://part2", "file.bin.part2of2", 2)
            content.openOverride = { uri ->
                if (uri == "content://part2") {
                    null
                } else {
                    ByteArrayInputStream(content.files.getValue(uri).second)
                }
            }

            assertEquals(
                Outcome.Failure(DomainError.FileUnavailable),
                repository(testScheduler).merge(listOf("content://part1", "content://part2")),
            )
            assertTrue(root.listFiles().orEmpty().isEmpty())
        }
}
