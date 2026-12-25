package dev.purrsi.gram.feature.settings.ui

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.MergeFilePartsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MergeFilePartsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `a merge publishes its saved path`() =
        runTest(dispatcher) {
            val repository = FakeMergeRepository { Outcome.Success("/merged/file.bin") }
            val viewModel = MergeFilePartsViewModel(repository)
            val parts = listOf("content://part1", "content://part2")

            viewModel.onEvent(MergeFilePartsEvent.PartsPicked(parts))
            viewModel.onEvent(MergeFilePartsEvent.Merge)
            assertTrue(viewModel.state.value.merging)
            runCurrent()

            assertEquals(parts, repository.requests.single())
            assertEquals(parts, viewModel.state.value.partUris)
            assertEquals("/merged/file.bin", viewModel.state.value.mergedPath)
            assertEquals(false, viewModel.state.value.merging)
        }

    @Test
    fun `a failed merge leaves the selected parts and shows the error`() =
        runTest(dispatcher) {
            val repository = FakeMergeRepository { Outcome.Failure(DomainError.FileUnavailable) }
            val viewModel = MergeFilePartsViewModel(repository)
            val parts = listOf("content://part1")

            viewModel.onEvent(MergeFilePartsEvent.PartsPicked(parts))
            viewModel.onEvent(MergeFilePartsEvent.Merge)
            runCurrent()

            assertEquals(parts, viewModel.state.value.partUris)
            assertEquals(DomainError.FileUnavailable, viewModel.state.value.error)
            assertEquals(false, viewModel.state.value.merging)
        }

    @Test
    fun `a late picker result cannot replace an active merge`() =
        runTest(dispatcher) {
            val pending = CompletableDeferred<Outcome<String>>()
            val repository = FakeMergeRepository { pending.await() }
            val viewModel = MergeFilePartsViewModel(repository)
            val original = listOf("content://original1", "content://original2")

            viewModel.onEvent(MergeFilePartsEvent.PartsPicked(original))
            viewModel.onEvent(MergeFilePartsEvent.Merge)
            runCurrent()
            viewModel.onEvent(MergeFilePartsEvent.PartsPicked(listOf("content://new")))

            assertEquals(original, viewModel.state.value.partUris)
            assertTrue(viewModel.state.value.merging)

            pending.complete(Outcome.Success("/merged/original.bin"))
            runCurrent()

            assertEquals(original, viewModel.state.value.partUris)
            assertEquals("/merged/original.bin", viewModel.state.value.mergedPath)
        }

    private class FakeMergeRepository(
        private val onMerge: suspend (List<String>) -> Outcome<String>,
    ) : MergeFilePartsRepository {
        val requests = mutableListOf<List<String>>()

        override suspend fun merge(partUris: List<String>): Outcome<String> {
            requests += partUris
            return onMerge(partUris)
        }
    }
}
