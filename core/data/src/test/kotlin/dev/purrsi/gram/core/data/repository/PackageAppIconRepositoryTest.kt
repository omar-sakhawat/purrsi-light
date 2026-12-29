package dev.purrsi.gram.core.data.repository

import app.cash.turbine.test
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AppIcon
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The device-wide launcher-icon choice: manifest state is authoritative and failures remain typed. */
class PackageAppIconRepositoryTest {
    @Test
    fun `the enabled manifest alias is the current icon`() =
        runTest {
            val aliases = FakeAliases(AppIcon.Purple)

            assertEquals(AppIcon.Purple, aliases.repository().current.first())
        }

    @Test
    fun `an unreadable manifest falls back to the default icon`() =
        runTest {
            val repository =
                PackageAppIconRepository(
                    isEnabled = { throw SecurityException("package hidden") },
                    setEnabled = { _, _ -> error("not called") },
                )

            assertEquals(AppIcon.Default, repository.current.first())
        }

    @Test
    fun `choosing an icon enables it before disabling every other alias`() =
        runTest {
            val aliases = FakeAliases(AppIcon.Default)
            val repository = aliases.repository()

            repository.current.test {
                assertEquals(AppIcon.Default, awaitItem())
                assertEquals(Outcome.Success(Unit), repository.choose(AppIcon.Green))
                assertEquals(AppIcon.Green, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            assertEquals(setOf(AppIcon.Green), aliases.enabled)
            assertEquals(
                listOf(
                    AppIcon.Green to true,
                    AppIcon.Default to false,
                    AppIcon.Gold to false,
                    AppIcon.Purple to false,
                    AppIcon.Night to false,
                ),
                aliases.writes,
            )
        }

    @Test
    fun `choosing the current icon changes no manifest component`() =
        runTest {
            val aliases = FakeAliases(AppIcon.Gold)
            val repository = aliases.repository()

            assertEquals(Outcome.Success(Unit), repository.choose(AppIcon.Gold))
            assertTrue(aliases.writes.isEmpty())
        }

    @Test
    fun `a rejected component change is a typed failure and keeps the observed choice`() =
        runTest {
            val repository =
                PackageAppIconRepository(
                    isEnabled = { it == AppIcon.Default },
                    setEnabled = { _, _ -> throw IllegalArgumentException("missing alias") },
                )

            val result = repository.choose(AppIcon.Night)

            val failure = assertInstanceOf(Outcome.Failure::class.java, result)
            val error = assertInstanceOf(DomainError.Unknown::class.java, failure.error)
            assertTrue(
                error.message.startsWith("Launcher icon not changed:"),
            )
            assertEquals(AppIcon.Default, repository.current.first())
        }

    private class FakeAliases(
        initial: AppIcon,
    ) {
        val enabled = mutableSetOf(initial)
        val writes = mutableListOf<Pair<AppIcon, Boolean>>()

        fun repository() =
            PackageAppIconRepository(
                isEnabled = enabled::contains,
                setEnabled = { icon, value ->
                    writes += icon to value
                    if (value) {
                        enabled += icon
                    } else {
                        enabled -= icon
                    }
                },
            )
    }
}
