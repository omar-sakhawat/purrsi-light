package dev.purrsi.gram.feature.chat.ui.effects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.MessageEffectsSettings
import dev.purrsi.gram.core.domain.repository.MessageEffectsRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi
import javax.inject.Inject

/**
 * The arrival animation of a conversation (the owner's 2026-12-24 order): it listens for messages that arrive in
 * [chatId] from the other side, counts them ([plays]), and reads the user's switch and style from the
 * [MessageEffectsRepository]. Local only — nothing of it reaches Telegram or the other side.
 */
@HiltViewModel
internal class MessageEffectViewModel
    @Inject
    constructor(
        private val client: TdlibClient,
        settings: MessageEffectsRepository,
    ) : ViewModel() {
        /** How many arrivals played so far; each change starts one animation. */
        private val playCount = MutableStateFlow(0)
        val plays: StateFlow<Int> = playCount

        /** The user's switch and style. */
        val settings: StateFlow<MessageEffectsSettings> =
            settings.settings.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                MessageEffectsSettings(),
            )

        private var listenedChatId: Long? = null

        /** Starts listening for arrivals in [chatId]; once per chat. */
        fun listen(chatId: Long) {
            if (listenedChatId == chatId) return
            listenedChatId = chatId
            viewModelScope.launch {
                client.updates.collect { update ->
                    if (update is TdApi.UpdateNewMessage &&
                        update.message.chatId == chatId &&
                        !update.message.isOutgoing
                    ) {
                        playCount.value = playCount.value + 1
                    }
                }
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }

