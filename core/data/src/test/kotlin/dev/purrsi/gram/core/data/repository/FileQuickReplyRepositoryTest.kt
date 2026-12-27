package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.testing.FakeTdlibClient
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.drinkless.tdlib.TdApi
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** Account-local quick replies: validation, persistence, corruption, failures, demo mode and logout cleanup. */
@OptIn(ExperimentalCoroutinesApi::class)
class FileQuickReplyRepositoryTest {
    @TempDir
    lateinit var directory: File

    private val client = FakeTdlibClient()
    private val file get() = File(directory, FileQuickReplyRepository.FILE_NAME)

    private fun TestScope.repository(file: File? = this@FileQuickReplyRepositoryTest.file) =
        FileQuickReplyRepository(
            client,
            backgroundScope,
            file,
            StandardTestDispatcher(testScheduler),
        ).also { runCurrent() }

    @Test
    fun `add preserves exact text and survives a restart`() =
        runTest {
            val repository = repository()

            assertEquals(1L, (repository.add("  hello\tworld\\next\nline  ") as Outcome.Success).value)

            val expected = listOf(QuickReply(id = 1, text = "  hello\tworld\\next\nline  "))
            assertEquals(expected, repository.replies.first())
            assertEquals(expected, repository().replies.first())
            assertEquals(
                "V\t1\nQ\t1\t  hello\\tworld\\\\next\\nline  \n",
                file.readText(),
            )
        }

    @Test
    fun `blank text is rejected without creating a file`() =
        runTest {
            val repository = repository()

            assertInstanceOf(Outcome.Failure::class.java, repository.add(" \n\t "))
            assertTrue(repository.replies.first().isEmpty())
            assertFalse(file.exists())
        }

    @Test
    fun `replies keep insertion order and deleting an unknown id is harmless`() =
        runTest {
            val repository = repository()
            repository.add("one")
            repository.add("two")
            repository.add("three")

            assertInstanceOf(Outcome.Success::class.java, repository.delete(99))
            repository.delete(2)

            assertEquals(listOf(1L, 3L), repository.replies.first().map { it.id })
            assertEquals(listOf("one", "three"), repository().replies.first().map { it.text })
        }

    @Test
    fun `malformed records are ignored and duplicate ids keep the first record`() =
        runTest {
            file.writeText(
                "V\t1\n" +
                    "Q\tbad\tignored\n" +
                    "Q\t1\tfirst\n" +
                    "Q\t1\tsecond\n" +
                    "Q\t2\t\\n\n" +
                    "other\n",
            )

            assertEquals(listOf(QuickReply(1, "first")), repository().replies.first())
        }

    @Test
    fun `an unsupported future version is rejected safely`() =
        runTest {
            file.writeText("V\t2\nQ\t1\tfuture\n")

            assertTrue(repository().replies.first().isEmpty())
        }

    @Test
    fun `a failed delete keeps the in-memory reply and reports a typed failure`() =
        runTest {
            val repository = repository()
            repository.add("kept")
            assertTrue(file.delete())
            assertTrue(file.mkdir())
            File(file, "cannot-delete").writeText("x")

            val result = repository.delete(1)

            assertInstanceOf(Outcome.Failure::class.java, result)
            assertEquals(listOf(QuickReply(1, "kept")), repository.replies.first())
        }

    @Test
    fun `logging out deletes the file and clears the live replies`() =
        runTest {
            val repository = repository()
            repository.add("temporary")
            assertTrue(file.isFile)

            client.emitAuthorizationState(TdApi.AuthorizationStateLoggingOut())
            runCurrent()

            assertFalse(file.exists())
            assertTrue(repository.replies.first().isEmpty())
        }

    @Test
    fun `the demo keeps replies in memory only`() =
        runTest {
            val repository = repository(file = null)
            repository.add("demo")

            assertEquals(listOf(QuickReply(1, "demo")), repository.replies.first())
            assertFalse(file.exists())
        }
}
