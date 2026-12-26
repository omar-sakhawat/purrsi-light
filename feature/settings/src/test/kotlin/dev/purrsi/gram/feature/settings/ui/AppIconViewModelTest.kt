package dev.purrsi.gram.feature.settings.ui

import app.cash.turbine.test
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AppIcon
import dev.purrsi.gram.core.domain.repository.AppIconRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppIconViewModelTest {
    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `shows the stored icon and publishes a successful choice`() =
        runTest {
            val repository = FakeAppIconRepository(AppIcon.Gold)
            val viewModel = AppIconViewModel(repository)

            viewModel.current.test {
                assertEquals(AppIcon.Default, awaitItem())
                runCurrent()
                assertEquals(AppIcon.Gold, awaitItem())

                viewModel.choose(AppIcon.Purple)
                runCurrent()

                assertEquals(AppIcon.Purple, awaitItem())
            }
        }

    @Test
    fun `reports a failed choice and keeps the stored icon`() =
        runTest {
            val repository = FakeAppIconRepository(AppIcon.Green)
            val viewModel = AppIconViewModel(repository)
            val error = DomainError.Unknown(0, "Launcher icon not changed")
            repository.nextResult = Outcome.Failure(error)

            viewModel.errors.test {
                viewModel.choose(AppIcon.Night)
                runCurrent()

                assertEquals(error, awaitItem())
            }
            assertEquals(AppIcon.Green, repository.current.value)
        }

    private class FakeAppIconRepository(
        initial: AppIcon,
    ) : AppIconRepository {
        override val current: MutableStateFlow<AppIcon> = MutableStateFlow(initial)
        var nextResult: Outcome<Unit> = Outcome.Success(Unit)

        override suspend fun choose(icon: AppIcon): Outcome<Unit> {
            val result = nextResult
            if (result is Outcome.Success) {
                current.value = icon
            }
            return result
        }
    }
}
