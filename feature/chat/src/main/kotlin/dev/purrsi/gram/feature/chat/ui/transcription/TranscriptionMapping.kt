package dev.purrsi.gram.feature.chat.ui.transcription

import dev.purrsi.gram.feature.chat.ui.ChatContent
import dev.purrsi.gram.feature.chat.ui.ChatItem
import dev.purrsi.gram.feature.chat.ui.ChatUiState
import dev.purrsi.gram.feature.chat.ui.OverlayCopies
import kotlinx.collections.immutable.ImmutableMap

/**
 * The state with each bubble of [transcripts] showing its transcript, and whether the device can transcribe
 * ([canTranscribe], the Transcribe button); the items of every other bubble stay as they are, so only the bubbles that
 * change compose again.
 */
internal fun ChatUiState.withTranscripts(
    transcripts: ImmutableMap<Long, BubbleTranscript>,
    canTranscribe: Boolean,
    copies: OverlayCopies = OverlayCopies(),
): ChatUiState {
    val state = if (canTranscribe != this.canTranscribe) copy(canTranscribe = canTranscribe) else this
    val content = state.content as? ChatContent.Content
    if (transcripts.isEmpty() || content == null) return state
    var changed = false
    val items =
        content.items.map { item ->
            val transcript = (item as? ChatItem.Bubble)?.let { transcripts[it.id] }
            if (item !is ChatItem.Bubble || transcript == null) {
                item
            } else {
                changed = true
                copies.entry(item.key, item, transcript) { item.copy(transcript = transcript) }
            }
        }
    return if (changed) state.copy(content = content.copy(items = copies.list(items))) else state
}
