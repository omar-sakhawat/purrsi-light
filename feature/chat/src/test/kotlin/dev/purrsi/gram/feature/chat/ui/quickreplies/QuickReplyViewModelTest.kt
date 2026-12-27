package dev.purrsi.gram.feature.chat.ui.quickreplies

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.domain.repository.QuickReplyRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The composer picker follows account-private replies and only opens and closes on explicit actions. */
@OptIn(ExperimentalCoroutinesApi::class)
class QuickReplyViewModelTest {
    private val repository = FakeQuickReplyRepository()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `opens and closes explicitly`() =
        runTest {
            val viewModel = QuickReplyViewModel(repository)

            assertFalse(viewModel.showing.value)
            viewModel.open()
            assertTrue(viewModel.showing.value)
            viewModel.close()
            assertFalse(viewModel.showing.value)
        }

    @Test
    fun `exposes exact replies from this account repository`() =
        runTest {
            val viewModel = QuickReplyViewModel(repository)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.replies.collect {} }
            repository.saved.value = listOf(QuickReply(7, "  Exact\nreply  ")).toImmutableList()
            runCurrent()

            assertEquals(listOf(QuickReply(7, "  Exact\nreply  ")), viewModel.replies.value)
        }

    private class FakeQuickReplyRepository : QuickReplyRepository {
        val saved = MutableStateFlow<ImmutableList<QuickReply>>(emptyList<QuickReply>().toImmutableList())
        override val replies = saved

        override suspend fun add(text: String): Outcome<Long> = error("Not used")

        override suspend fun delete(id: Long): Outcome<Unit> = error("Not used")
    }
}
