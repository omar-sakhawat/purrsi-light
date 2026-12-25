package dev.purrsi.gram.feature.chat.ui.effects

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.ChatHistory
import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.core.domain.model.MessageEffectStyle
import dev.purrsi.gram.core.domain.model.MessageEffectsSettings
import dev.purrsi.gram.core.domain.repository.MessageEffectsRepository
import dev.purrsi.gram.feature.chat.ui.ChatFixtures
import dev.purrsi.gram.feature.chat.ui.FakeMessageRepository
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The history snapshots that start or advance the local arrival animation. */
@OptIn(ExperimentalCoroutinesApi::class)
class MessageEffectViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `the first snapshot initializes and only unseen incoming messages play`() =
        runTest(dispatcher) {
            val repository = FakeMessageRepository()
            val chatId = ChatFixtures.PRIVATE_CHAT
            repository.setHistory(chatId, history(ChatFixtures.message(1)))
            val viewModel = MessageEffectViewModel(repository, settings())

            viewModel.listen(chatId)
            runCurrent()
            assertEquals(0, viewModel.plays.value)

            repository.setHistory(
                chatId,
                history(
                    ChatFixtures.message(4),
                    ChatFixtures.message(3),
                    ChatFixtures.message(2, isOutgoing = true),
                    ChatFixtures.message(1),
                ),
            )
            runCurrent()
            assertEquals(2, viewModel.plays.value)

            repository.setHistory(
                chatId,
                history(
                    ChatFixtures.message(4),
                    ChatFixtures.message(3),
                    ChatFixtures.message(2, isOutgoing = true),
                    ChatFixtures.message(1),
                ),
            )
            runCurrent()
            assertEquals(2, viewModel.plays.value)
        }

    private fun history(vararg messages: Message) =
        ChatHistory(messages.toList().toImmutableList(), reachedStart = true)

    private fun settings() =
        object : MessageEffectsRepository {
            override val settings = flowOf(MessageEffectsSettings())

            override suspend fun setEnabled(enabled: Boolean): Outcome<Unit> = Outcome.Success(Unit)

            override suspend fun setStyle(style: MessageEffectStyle): Outcome<Unit> = Outcome.Success(Unit)
        }
}
