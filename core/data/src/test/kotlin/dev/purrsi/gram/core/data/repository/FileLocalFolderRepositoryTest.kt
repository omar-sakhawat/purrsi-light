package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.LocalFolder
import dev.purrsi.gram.core.testing.FakeTdlibClient
import kotlinx.collections.immutable.persistentListOf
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

/** Account-local folders: edits, persistence, corruption, failures, demo mode and logout cleanup. */
@OptIn(ExperimentalCoroutinesApi::class)
class FileLocalFolderRepositoryTest {
    @TempDir
    lateinit var directory: File

    private val client = FakeTdlibClient()
    private val file get() = File(directory, FileLocalFolderRepository.FILE_NAME)

    private fun TestScope.repository(file: File? = this@FileLocalFolderRepositoryTest.file) =
        FileLocalFolderRepository(
            client,
            backgroundScope,
            file,
            StandardTestDispatcher(testScheduler),
        ).also { runCurrent() }

    @Test
    fun `folder edits preserve order and survive a restart`() =
        runTest {
            val repository = repository()
            assertEquals(1L, (repository.create("  Work\tand\\travel\n  ") as Outcome.Success).value)
            assertEquals(2L, (repository.create("Friends") as Outcome.Success).value)
            repository.addChat(id = 1, chatId = 30)
            repository.addChat(id = 1, chatId = 20)
            repository.addChat(id = 1, chatId = 30)
            repository.rename(id = 2, title = "  Family  ")

            val expected =
                listOf(
                    LocalFolder(1, "Work\tand\\travel", persistentListOf(30, 20)),
                    LocalFolder(2, "Family"),
                )
            assertEquals(expected, repository.folders.first())
            assertEquals(expected, repository().folders.first())
            assertEquals(
                "V\t1\n" +
                    "F\t1\tWork\\tand\\\\travel\n" +
                    "C\t1\t30\n" +
                    "C\t1\t20\n" +
                    "F\t2\tFamily\n",
                file.readText(),
            )
        }

    @Test
    fun `blank titles are rejected without changing state`() =
        runTest {
            val repository = repository()
            repository.create("Kept")

            assertInstanceOf(Outcome.Failure::class.java, repository.create(" \n\t "))
            assertInstanceOf(Outcome.Failure::class.java, repository.rename(1, "  "))
            assertEquals(listOf(LocalFolder(1, "Kept")), repository.folders.first())
        }

    @Test
    fun `removing and deleting unknown values are harmless`() =
        runTest {
            val repository = repository()
            repository.create("One")
            repository.addChat(1, 10)

            assertInstanceOf(Outcome.Success::class.java, repository.removeChat(1, 99))
            assertInstanceOf(Outcome.Success::class.java, repository.addChat(99, 10))
            assertInstanceOf(Outcome.Success::class.java, repository.delete(99))
            repository.removeChat(1, 10)

            assertEquals(listOf(LocalFolder(1, "One")), repository.folders.first())
        }

    @Test
    fun `malformed records are ignored and duplicate ids and chats keep their first place`() =
        runTest {
            file.writeText(
                "V\t1\n" +
                    "F\tbad\tignored\n" +
                    "F\t1\tWork\n" +
                    "F\t1\tDuplicate\n" +
                    "C\t1\t20\n" +
                    "C\t1\t20\n" +
                    "C\t9\t90\n" +
                    "broken\n",
            )

            assertEquals(
                listOf(LocalFolder(1, "Work", persistentListOf(20))),
                repository().folders.first(),
            )
        }

    @Test
    fun `an unsupported future version is rejected safely`() =
        runTest {
            file.writeText("V\t2\nF\t1\tFuture\n")

            assertTrue(repository().folders.first().isEmpty())
        }

    @Test
    fun `a failed delete keeps the in-memory folder and reports a typed failure`() =
        runTest {
            val repository = repository()
            repository.create("Kept")
            assertTrue(file.delete())
            assertTrue(file.mkdir())
            File(file, "cannot-delete").writeText("x")

            val result = repository.delete(1)

            assertInstanceOf(Outcome.Failure::class.java, result)
            assertEquals(listOf(LocalFolder(1, "Kept")), repository.folders.first())
        }

    @Test
    fun `logging out deletes the file and clears the live folders`() =
        runTest {
            val repository = repository()
            repository.create("Temporary")
            assertTrue(file.isFile)

            client.emitAuthorizationState(TdApi.AuthorizationStateLoggingOut())
            runCurrent()

            assertFalse(file.exists())
            assertTrue(repository.folders.first().isEmpty())
        }

    @Test
    fun `the demo keeps folders in memory only`() =
        runTest {
            val repository = repository(file = null)
            repository.create("Demo")

            assertEquals(listOf(LocalFolder(1, "Demo")), repository.folders.first())
            assertFalse(file.exists())
        }
}
