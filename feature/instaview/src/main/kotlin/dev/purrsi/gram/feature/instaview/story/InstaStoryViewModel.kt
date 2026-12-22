package dev.purrsi.gram.feature.instaview.story

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.ProfilePhoto
import dev.purrsi.gram.core.domain.model.ReactionType
import dev.purrsi.gram.core.domain.model.SendOptions
import dev.purrsi.gram.core.domain.model.Story
import dev.purrsi.gram.core.domain.model.StoryContent
import dev.purrsi.gram.core.domain.model.StoryInfo
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import dev.purrsi.gram.core.domain.repository.StoryRepository
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The heart of the story viewer is a reaction the messenger keeps (never a local-only like). */
private const val STORY_HEART = "❤"

/** How long one segment stays on screen, like Telegram's own viewer ([StoryContent.PHOTO_DURATION_MILLIS]). */
private const val SEGMENT_MILLIS = 5_000L

/** How often the current segment's bar ticks. */
private const val TICK_MILLIS = 50L

/** What the story viewer draws: the poster's name, the segments and the current story (owner Track-6). */
internal data class InstaStoryUi(
    val title: String,
    val photo: ProfilePhoto?,
    val count: Int,
    val index: Int,
    val progress: Float,
    val story: Story?,
    val reply: String,
)

/**
 * The story viewer's worker (owner Track-6, mock `ui-previews/instaview-story.svg`): the chat's real stories, marked
 * viewed as each opens, with a real heart ([StoryRepository.setReaction]) and a real reply ([StoryRepository.reply],
 * falling back to a plain message of the chat). Nothing here is display-only.
 */
@Suppress("TooManyFunctions") // The page's whole interaction surface lives here.
@HiltViewModel
internal class InstaStoryViewModel
    @Inject
    constructor(
        private val storyRepository: StoryRepository,
        private val messages: MessageRepository,
        private val chats: ChatRepository,
        /** How a video story's bytes reach the player while they arrive. */
        val streams: dev.purrsi.gram.core.domain.repository.FileStreamRepository,
    ) : ViewModel() {
        private val _ui = MutableStateFlow<InstaStoryUi?>(null)

        /** The viewer's state; null until [open]. */
        val ui: StateFlow<InstaStoryUi?> = _ui.asStateFlow()

        /** Whether the segments advance on their own; the screenshot tests turn this off to hold the frame. */
        var autoAdvance: Boolean = true

        private var openJob: Job? = null
        private var storyJob: Job? = null
        private var progressJob: Job? = null
        private var chatId: Long = 0L
        private var title: String = ""
        private var photo: ProfilePhoto? = null
        private var infos: List<StoryInfo> = emptyList()
        private var index: Int = 0
        private var progress: Float = 0f

        /** Opens the stories of chat [chatId]; safe to call again for the same chat. */
        fun open(chatId: Long) {
            if (this.chatId == chatId && _ui.value != null) return
            this.chatId = chatId
            openJob?.cancel()
            openJob =
                viewModelScope.launch {
                    val chat = chats.chat(chatId).first()
                    title = chat?.title ?: ""
                    photo = chat?.photo
                    storyRepository.activeStoriesOf(chatId).collect { outcome ->
                        infos = (outcome as? Outcome.Success)?.value?.stories.orEmpty()
                        if (infos.isNotEmpty()) {
                            index = index.coerceIn(0, infos.size - 1)
                            showCurrent()
                        }
                    }
                }
        }

        /** Marks the current story left the screen and forgets the page's state. */
        fun close() {
            val info = infos.getOrNull(index)
            val chat = chatId
            openJob?.cancel()
            storyJob?.cancel()
            progressJob?.cancel()
            _ui.value = null
            progress = 0f
            if (info != null) {
                viewModelScope.launch { storyRepository.closeStory(chat, info.id) }
            }
        }

        /** Moves to the next story (leftward, as the stories run right-to-left); calls [onEnd] past the last one. */
        fun next(onEnd: () -> Unit = {}) {
            if (index >= infos.size - 1) {
                close()
                onEnd()
                return
            }
            index += 1
            viewModelScope.launch { showCurrent() }
        }

        /** Moves back to the previous story (rightward); stays on the first. */
        fun previous() {
            if (index <= 0) return
            index -= 1
            viewModelScope.launch { showCurrent() }
        }

        /** Puts the heart on the story or takes it off — a real reaction of the messenger. */
        fun toggleHeart() {
            val story = _ui.value?.story ?: return
            val liked = story.chosenReaction != null
            val wanted = if (liked) null else ReactionType.Emoji(STORY_HEART)
            publish(story = story.copy(chosenReaction = wanted))
            viewModelScope.launch {
                val outcome = storyRepository.setReaction(chatId, story.id, wanted)
                if (outcome is Outcome.Failure) {
                    publish(story = _ui.value?.story?.copy(chosenReaction = story.chosenReaction))
                }
            }
        }

        /** What the reply pill holds. */
        fun updateReply(text: String) {
            publish(story = _ui.value?.story, reply = text)
        }

        /** Sends the reply for real: a story reply where the story takes one, else a plain message of the chat. */
        fun sendReply() {
            val story = _ui.value?.story ?: return
            val text =
                _ui.value
                    ?.reply
                    ?.trim()
                    .orEmpty()
            if (text.isEmpty()) return
            viewModelScope.launch {
                val formatted = FormattedText(text, persistentListOf())
                val replied = storyRepository.reply(chatId, story.id, formatted)
                if (replied is Outcome.Failure) {
                    messages.sendText(chatId, formatted, SendOptions(), null)
                }
                publish(story = _ui.value?.story, reply = "")
            }
        }

        private suspend fun showCurrent() {
            val info = infos.getOrNull(index) ?: return
            storyRepository.openStory(chatId, info.id)
            storyJob?.cancel()
            storyJob =
                viewModelScope.launch {
                    storyRepository.story(chatId, info.id).collect { outcome ->
                        publish(story = (outcome as? Outcome.Success)?.value)
                    }
                }
            startProgress()
        }

        private fun startProgress() {
            progressJob?.cancel()
            progress = 0f
            val segment = (_ui.value?.story?.content as? StoryContent.Video)?.durationMillis ?: SEGMENT_MILLIS
            progressJob =
                viewModelScope.launch {
                    while (progress < 1f) {
                        delay(TICK_MILLIS)
                        if (_ui.value?.reply.isNullOrBlank()) {
                            progress = (progress + TICK_MILLIS.toFloat() / segment).coerceAtMost(1f)
                        }
                        publish(story = _ui.value?.story)
                    }
                    if (autoAdvance) next()
                }
        }

        /** The segment ran out (a video played to its end); advances like the bar does, whichever lands first. */
        fun endSegment() {
            if (progress >= 1f) return
            progress = 1f
            publish(story = _ui.value?.story)
            if (autoAdvance) next()
        }

        private fun publish(
            story: Story?,
            reply: String = _ui.value?.reply ?: "",
        ) {
            _ui.value = InstaStoryUi(title, photo, infos.size, index, progress, story, reply)
        }
    }
