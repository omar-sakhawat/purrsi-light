package dev.purrsi.gram.feature.settings.ui.quickreplies

import androidx.lifecycle.SavedStateHandle
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.domain.repository.QuickReplyRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** Quick-reply settings preserve exact drafts, ask before deletion and keep failed operations open. */
@OptIn(ExperimentalCoroutinesApi::class)
class QuickRepliesViewModelTest {
    private val repository = FakeQuickReplyRepository()
    private val savedState = SavedStateHandle()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        repository.saved.value = listOf(QuickReply(1, "First")).toImmutableList()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(handle: SavedStateHandle = savedState): QuickRepliesViewModel =
        QuickRepliesViewModel(handle, repository).also {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { it.uiState.collect {} }
            runCurrent()
        }

    private fun QuickRepliesViewModel.content() = uiState.value as QuickRepliesUiState.Content

    private fun TestScope.send(
        viewModel: QuickRepliesViewModel,
        vararg events: QuickRepliesEvent,
    ) {
        events.forEach {
            viewModel.onEvent(it)
            runCurrent()
        }
    }

    @Test
    fun `saving preserves exact reply text and closes the dialog`() =
        runTest {
            val viewModel = viewModel()
            val text = "  Line one\nLine two  "

            send(
                viewModel,
                QuickRepliesEvent.StartAdd,
                QuickRepliesEvent.EditDraft(text),
                QuickRepliesEvent.SaveDraft,
            )

            assertEquals(
                text,
                repository.saved.value
                    .last()
                    .text,
            )
            assertNull(viewModel.content().draft)
        }

    @Test
    fun `a draft survives process death`() =
        runTest {
            val first = viewModel()
            send(first, QuickRepliesEvent.StartAdd, QuickRepliesEvent.EditDraft("Still writing"))

            val again = viewModel(SavedStateHandle(savedState.keys().associateWith { savedState.get<Any>(it) }))

            assertEquals("Still writing", again.content().draft)
        }

    @Test
    fun `deleting asks first and cancel keeps the reply`() =
        runTest {
            val viewModel = viewModel()

            send(viewModel, QuickRepliesEvent.AskDelete(1))
            assertEquals(QuickReply(1, "First"), viewModel.content().deleting)
            send(viewModel, QuickRepliesEvent.CancelDelete)

            assertEquals(listOf(QuickReply(1, "First")), repository.saved.value)
            assertNull(viewModel.content().deleting)
        }

    @Test
    fun `confirming deletion removes the reply`() =
        runTest {
            val viewModel = viewModel()

            send(viewModel, QuickRepliesEvent.AskDelete(1), QuickRepliesEvent.ConfirmDelete)

            assertEquals(emptyList<QuickReply>(), repository.saved.value)
            assertNull(viewModel.content().deleting)
        }

    @Test
    fun `a failed save keeps exact draft and reports the typed error`() =
        runTest {
            val viewModel = viewModel()
            val effects = mutableListOf<QuickRepliesEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
            repository.failure = DomainError.Unknown(0, "Disk full")

            send(
                viewModel,
                QuickRepliesEvent.StartAdd,
                QuickRepliesEvent.EditDraft("  Keep me  "),
                QuickRepliesEvent.SaveDraft,
            )

            assertEquals("  Keep me  ", viewModel.content().draft)
            assertEquals(listOf(QuickRepliesEffect.ShowError(DomainError.Unknown(0, "Disk full"))), effects)
        }

    private class FakeQuickReplyRepository : QuickReplyRepository {
        val saved = MutableStateFlow<ImmutableList<QuickReply>>(emptyList<QuickReply>().toImmutableList())
        var failure: DomainError? = null
        override val replies = saved

        override suspend fun add(text: String): Outcome<Long> {
            failure?.let { return Outcome.Failure(it) }
            val id = (saved.value.maxOfOrNull { it.id } ?: 0) + 1
            saved.value = (saved.value + QuickReply(id, text)).toImmutableList()
            return Outcome.Success(id)
        }

        override suspend fun delete(id: Long): Outcome<Unit> {
            failure?.let { return Outcome.Failure(it) }
            saved.value = saved.value.filterNot { it.id == id }.toImmutableList()
            return Outcome.Success(Unit)
        }
    }
}
