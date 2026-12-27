package dev.purrsi.gram.core.data.repository

import app.cash.turbine.test
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.time.WallClock
import dev.purrsi.gram.core.domain.model.ChatStreak
import dev.purrsi.gram.core.testing.FakeTdlibClient
import dev.purrsi.gram.core.testing.TdApiFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/** Local chat streaks: updates, persistence, expiry, corruption, failures, demo mode and logout cleanup. */
@OptIn(ExperimentalCoroutinesApi::class)
class FileStreaksRepositoryTest {
    @TempDir
    lateinit var directory: File

    private val client = FakeTdlibClient()
    private val clock = TestClock(DAY.atTime(12, 0).toInstant(ZoneOffset.UTC))

    private val file get() = File(directory, FileStreaksRepository.FILE_NAME)

    private fun TestScope.repository(file: File? = this@FileStreaksRepositoryTest.file) =
        FileStreaksRepository(
            client,
            clock,
            backgroundScope,
            file,
            StandardTestDispatcher(testScheduler),
        ).also { runCurrent() }

    @Test
    fun `messages on consecutive days make a streak which survives the process`() =
        runTest {
            val repository = repository()

            emit(chatId = 7, daysFromToday = -1)
            emit(chatId = 7, daysFromToday = 0)
            emit(chatId = 7, daysFromToday = 0)
            runCurrent()

            val expected = listOf(ChatStreak(chatId = 7, days = 2, lastDay = DAY.toEpochDay()))
            assertEquals(expected, repository.streaks.first())
            assertEquals(expected, repository().streaks.first())
            assertEquals(
                "V\t1\nS\t7\t${DAY.minusDays(1).toEpochDay()},${DAY.toEpochDay()}\n",
                file.readText(),
            )
        }

    @Test
    fun `only active runs of at least two days show in stable longest-first order`() =
        runTest {
            val repository = repository()
            (-2..0).forEach { emit(chatId = 9, daysFromToday = it) }
            (-1..0).forEach { day ->
                emit(chatId = 8, daysFromToday = day)
                emit(chatId = 7, daysFromToday = day)
            }
            emit(chatId = 6, daysFromToday = 0)
            emit(chatId = 5, daysFromToday = -3)
            emit(chatId = 5, daysFromToday = -2)
            emit(chatId = 4, daysFromToday = 1)
            emit(chatId = 4, daysFromToday = 2)
            runCurrent()

            assertEquals(
                listOf(
                    ChatStreak(9, 3, DAY.toEpochDay()),
                    ChatStreak(7, 2, DAY.toEpochDay()),
                    ChatStreak(8, 2, DAY.toEpochDay()),
                ),
                repository.streaks.first(),
            )
        }

    @Test
    fun `a streak expires after midnight without another message`() =
        runTest {
            file.writeText(
                "S\t7\t${DAY.minusDays(2).toEpochDay()},${DAY.minusDays(1).toEpochDay()}\n",
            )
            val repository = repository()

            repository.streaks.test {
                assertEquals(2, awaitItem().single().days)

                clock.advanceDays(1)
                runCurrent()

                assertTrue(awaitItem().isEmpty())
            }
        }

    @Test
    fun `a new message prunes days beyond the retention bound`() =
        runTest {
            val old = DAY.toEpochDay() - FileStreaksRepository.KEEP_DAYS
            file.writeText("S\t7\t$old,${DAY.minusDays(1).toEpochDay()}\n")
            repository()

            emit(chatId = 7, daysFromToday = 0)
            runCurrent()

            assertEquals(
                "V\t1\nS\t7\t${DAY.minusDays(1).toEpochDay()},${DAY.toEpochDay()}\n",
                file.readText(),
            )
        }

    @Test
    fun `malformed lines and malformed days are skipped while valid days remain`() =
        runTest {
            file.writeText(
                "not a streak\n" +
                    "S\tnot-a-chat\t1,2\n" +
                    "S\t7\t${DAY.minusDays(1).toEpochDay()},bad,${DAY.toEpochDay()}\n",
            )

            assertEquals(
                listOf(ChatStreak(7, 2, DAY.toEpochDay())),
                repository().streaks.first(),
            )
        }

    @Test
    fun `an unsupported future file version is ignored safely`() =
        runTest {
            file.writeText(
                "V\t2\nS\t7\t${DAY.minusDays(1).toEpochDay()},${DAY.toEpochDay()}\n",
            )

            assertTrue(repository().streaks.first().isEmpty())
        }

    @Test
    fun `a failed clear keeps the in-memory streak and reports a typed failure`() =
        runTest {
            file.writeText(
                "V\t1\nS\t7\t${DAY.minusDays(1).toEpochDay()},${DAY.toEpochDay()}\n",
            )
            val repository = repository()
            assertEquals(
                2,
                repository.streaks
                    .first()
                    .single()
                    .days,
            )
            assertTrue(file.delete())
            assertTrue(file.mkdir())
            File(file, "cannot-delete").writeText("x")

            val result = repository.clear()

            assertInstanceOf(Outcome.Failure::class.java, result)
            assertEquals(
                2,
                repository.streaks
                    .first()
                    .single()
                    .days,
            )
        }

    @Test
    fun `logging out deletes the file and clears the live streaks`() =
        runTest {
            val repository = repository()
            emit(chatId = 7, daysFromToday = -1)
            emit(chatId = 7, daysFromToday = 0)
            runCurrent()
            assertTrue(file.isFile)

            client.emitAuthorizationState(TdApi.AuthorizationStateLoggingOut())
            runCurrent()

            assertFalse(file.exists())
            assertTrue(repository.streaks.first().isEmpty())
        }

    @Test
    fun `the demo keeps streaks in memory only`() =
        runTest {
            val repository = repository(file = null)
            emit(chatId = 7, daysFromToday = -1)
            emit(chatId = 7, daysFromToday = 0)
            runCurrent()

            assertEquals(
                2,
                repository.streaks
                    .first()
                    .single()
                    .days,
            )
            assertFalse(file.exists())
        }

    private suspend fun emit(
        chatId: Long,
        daysFromToday: Int,
    ) {
        val instant = DAY.plusDays(daysFromToday.toLong()).atTime(12, 0).toInstant(ZoneOffset.UTC)
        client.emit(
            TdApi.UpdateNewMessage(
                TdApiFixtures.message(chatId = chatId, date = instant.epochSecond.toInt()),
            ),
        )
    }

    private class TestClock(
        initial: Instant,
    ) : WallClock {
        private var current = initial
        override val minutes = MutableStateFlow(initial)

        override fun now(): Instant = current

        override fun zone(): ZoneId = ZoneOffset.UTC

        fun advanceDays(days: Long) {
            current = current.plusSeconds(days * SECONDS_PER_DAY)
            minutes.value = current
        }
    }

    private companion object {
        val DAY: LocalDate = LocalDate.of(2026, 12, 25)
        const val SECONDS_PER_DAY = 86_400L
    }
}
