package dev.purrsi.gram.feature.chat.ui.effects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.MessageEffectsSettings
import dev.purrsi.gram.core.domain.repository.MessageEffectsRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The arrival animation of a conversation (the owner's 2026-12-24 order): it follows the conversation's domain
 * history, counts messages that arrive from the other side ([plays]), and reads the user's switch and style from the
 * [MessageEffectsRepository]. Local only — nothing of it reaches Telegram or the other side.
 */
@HiltViewModel
internal class MessageEffectViewModel
    @Inject
    constructor(
        private val repository: MessageRepository,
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
        private var historyInitialized = false
        private val seenMessageIds = mutableSetOf<Long>()

        /** Starts following arrivals in [chatId]; once per chat. The first history snapshot is not an arrival. */
        fun listen(chatId: Long) {
            if (listenedChatId == chatId) return
            listenedChatId = chatId
            historyInitialized = false
            seenMessageIds.clear()
            viewModelScope.launch {
                repository.history(chatId).collect { history ->
                    val messages = history.messages
                    if (!historyInitialized) {
                        seenMessageIds += messages.map { it.id }
                        historyInitialized = true
                    } else {
                        val arrivals =
                            messages.filter { message ->
                                !message.isOutgoing &&
                                    seenMessageIds.add(message.id)
                            }
                        seenMessageIds += messages.map { it.id }
                        if (arrivals.isNotEmpty()) playCount.value = playCount.value + arrivals.size
                    }
                }
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
