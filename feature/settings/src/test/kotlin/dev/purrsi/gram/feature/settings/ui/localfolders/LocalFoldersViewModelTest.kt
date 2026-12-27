package dev.purrsi.gram.feature.settings.ui.localfolders

import androidx.lifecycle.SavedStateHandle
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.data.repository.OpenChats
import dev.purrsi.gram.core.data.repository.TdlibChatRepository
import dev.purrsi.gram.core.domain.model.LocalFolder
import dev.purrsi.gram.core.domain.repository.LocalFolderRepository
import dev.purrsi.gram.core.testing.FakeChatLockRepository
import dev.purrsi.gram.core.testing.FakeTdlibClient
import dev.purrsi.gram.core.testing.TdApiFixtures
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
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
import org.drinkless.tdlib.TdApi
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** Local-folder settings never reveal secret or hidden locked chats and keep failed edits open. */
@OptIn(ExperimentalCoroutinesApi::class)
class LocalFoldersViewModelTest {
    private val client = FakeTdlibClient()
    private val folders = FakeLocalFolderRepository()
    private val locks = FakeChatLockRepository(locked = setOf(HIDDEN))

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        folders.failure = null
        locks.lock(setOf(HIDDEN))
        locks.setUnlocked(false)
        folders.saved.value =
            persistentListOf(LocalFolder(1, "Private set", persistentListOf(VISIBLE, HIDDEN, SECRET)))
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun TestScope.viewModel(
        handle: SavedStateHandle = SavedStateHandle(),
        chatLocks: FakeChatLockRepository = locks,
    ): LocalFoldersViewModel {
        val chats = TdlibChatRepository(client, backgroundScope, StandardTestDispatcher(testScheduler), OpenChats())
        val viewModel = LocalFoldersViewModel(handle, folders, chats, chatLocks)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        runCurrent()
        client.emit(TdApiFixtures.updateNewChat(TdApiFixtures.chat(id = VISIBLE, title = "Visible")))
        client.emit(TdApiFixtures.updateNewChat(TdApiFixtures.chat(id = HIDDEN, title = "Locked secret title")))
        client.emit(
            TdApiFixtures.updateNewChat(
                TdApiFixtures.chat(id = SECRET, type = TdApi.ChatTypeSecret(7, 42), title = "Secret title"),
            ),
        )
        runCurrent()
        return viewModel
    }

    private fun LocalFoldersViewModel.content() = uiState.value as LocalFoldersUiState.Content

    private fun TestScope.send(
        viewModel: LocalFoldersViewModel,
        vararg events: LocalFoldersEvent,
    ) {
        events.forEach {
            viewModel.onEvent(it)
            runCurrent()
        }
    }

    @Test
    fun `hidden locked and secret chats are absent from rows picker and visible count`() =
        runTest {
            val viewModel = viewModel()
            val state = viewModel.content()

            assertEquals(listOf(VISIBLE), state.availableChats.map { it.id })
            assertEquals(
                listOf(VISIBLE),
                state.folders
                    .single()
                    .visibleChats
                    .map { it.id },
            )
            assertEquals(
                1,
                state.folders
                    .single()
                    .visibleChats.size,
            )
            assertTrue(state.toString().contains("availableChatCount=1"))
            assertTrue("Locked secret title" !in state.toString())
            assertTrue("Secret title" !in state.toString())
        }

    @Test
    fun `unlocking reveals the locked chat but never the secret chat`() =
        runTest {
            val viewModel = viewModel()

            locks.setUnlocked(true)
            runCurrent()

            assertEquals(
                setOf(VISIBLE, HIDDEN),
                viewModel
                    .content()
                    .availableChats
                    .map { it.id }
                    .toSet(),
            )
            assertEquals(
                listOf(VISIBLE, HIDDEN),
                viewModel
                    .content()
                    .folders
                    .single()
                    .visibleChats
                    .map { it.id },
            )
        }

    @Test
    fun `content waits until hidden chat ids are known`() =
        runTest {
            val unknownLocks = FakeChatLockRepository(known = false)
            val viewModel = viewModel(chatLocks = unknownLocks)

            assertEquals(LocalFoldersUiState.Loading, viewModel.uiState.value)
            unknownLocks.lock(emptySet())
            runCurrent()

            assertTrue(viewModel.uiState.value is LocalFoldersUiState.Content)
        }

    @Test
    fun `a failed create keeps its exact draft and reports the typed error`() =
        runTest {
            val viewModel = viewModel()
            val effects = mutableListOf<LocalFoldersEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.toList(effects) }
            folders.failure = DomainError.Unknown(0, "Disk full")

            send(
                viewModel,
                LocalFoldersEvent.StartAdd,
                LocalFoldersEvent.EditTitle("  Keep this  "),
                LocalFoldersEvent.SaveTitle,
            )

            assertEquals(LocalFoldersDialog.Add("  Keep this  "), viewModel.content().dialog)
            assertEquals(listOf(LocalFoldersEffect.ShowError(DomainError.Unknown(0, "Disk full"))), effects)
        }

    @Test
    fun `a hidden chat id cannot be toggled through a forged event`() =
        runTest {
            val viewModel = viewModel()

            send(viewModel, LocalFoldersEvent.ToggleChat(folderId = 1, chatId = HIDDEN))

            assertEquals(
                persistentListOf(VISIBLE, HIDDEN, SECRET),
                folders.saved.value
                    .single()
                    .chatIds,
            )
        }

    private class FakeLocalFolderRepository : LocalFolderRepository {
        val saved = MutableStateFlow<ImmutableList<LocalFolder>>(persistentListOf())
        var failure: DomainError? = null
        override val folders = saved

        override suspend fun create(title: String): Outcome<Long> {
            failure?.let { return Outcome.Failure(it) }
            val id = (saved.value.maxOfOrNull { it.id } ?: 0) + 1
            saved.value = (saved.value + LocalFolder(id, title)).toImmutableList()
            return Outcome.Success(id)
        }

        override suspend fun rename(
            id: Long,
            title: String,
        ): Outcome<Unit> = change(id) { it.copy(title = title) }

        override suspend fun delete(id: Long): Outcome<Unit> {
            failure?.let { return Outcome.Failure(it) }
            saved.value = saved.value.filterNot { it.id == id }.toImmutableList()
            return Outcome.Success(Unit)
        }

        override suspend fun addChat(
            id: Long,
            chatId: Long,
        ): Outcome<Unit> = change(id) { it.copy(chatIds = (it.chatIds + chatId).toImmutableList()) }

        override suspend fun removeChat(
            id: Long,
            chatId: Long,
        ): Outcome<Unit> =
            change(id) {
                it.copy(
                    chatIds =
                        it.chatIds
                            .filterNot { savedId ->
                                savedId == chatId
                            }.toImmutableList(),
                )
            }

        private fun change(
            id: Long,
            transform: (LocalFolder) -> LocalFolder,
        ): Outcome<Unit> {
            failure?.let { return Outcome.Failure(it) }
            saved.value = saved.value.map { if (it.id == id) transform(it) else it }.toImmutableList()
            return Outcome.Success(Unit)
        }
    }

    private companion object {
        const val VISIBLE = 1L
        const val HIDDEN = 2L
        const val SECRET = 3L
    }
}
