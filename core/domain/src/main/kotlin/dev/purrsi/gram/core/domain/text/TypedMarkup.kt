package dev.purrsi.gram.core.domain.text

import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.TextEntity
import dev.purrsi.gram.core.domain.model.TextEntityType
import kotlinx.collections.immutable.toPersistentList

/** Telegram's own limit for one text message, counted in UTF-16 code units. */
private const val TELEGRAM_TEXT_LIMIT = 4096

/** Where continuation messages are cut: a little under the limit, for safety. */
private const val CONTINUATION_LIMIT = 4000

/** One typed marker: what opens and closes it, the entity it becomes, and whether it may span lines. */
private class TypedMarker(
    val open: String,
    val close: String,
    val type: TextEntityType,
    val spansLines: Boolean,
)

/** The longest markers come first, so `**` is read before `*` and a fence before a single backtick. */
private val TYPED_MARKERS =
    listOf(
        TypedMarker("```", "```", TextEntityType.Pre, spansLines = true),
        TypedMarker("**", "**", TextEntityType.Bold, spansLines = true),
        TypedMarker("__", "__", TextEntityType.Underline, spansLines = true),
        TypedMarker("~~", "~~", TextEntityType.Strikethrough, spansLines = true),
        TypedMarker("||", "||", TextEntityType.Spoiler, spansLines = true),
        TypedMarker("`", "`", TextEntityType.Code, spansLines = false),
        TypedMarker("*", "*", TextEntityType.Italic, spansLines = false),
    )

/**
 * The compose box's typed markup (the owner's 2026-12-23 order — what other clients sell as premium
 * formatting, typed free here): `||spoiler||`, `**bold**`, `__underline__`, `~~strike~~`, inline code in single
 * backticks, a fenced block in triple backticks, and `*italic*` all become real Telegram entities the moment
 * the message is sent, so every official and unofficial client shows them properly. A marker that never closes
 * stays literal; text that already carries entities is returned unchanged, so nothing is formatted twice.
 * Offsets count UTF-16 code units, exactly as TDLib and Kotlin strings do, so emoji before a marker never
 * break it.
 */
fun FormattedText.withTypedMarkup(): FormattedText {
    if (text.isEmpty() || entities.isNotEmpty()) return this
    val plain = StringBuilder()
    val found = mutableListOf<TextEntity>()
    var at = 0
    while (at < text.length) {
        val marker = TYPED_MARKERS.firstOrNull { text.startsWith(it.open, at) }
        val closeAt = marker?.let { closingIndex(text, it, at) } ?: -1
        if (marker != null && closeAt >= 0) {
            val inner = text.substring(at + marker.open.length, closeAt)
            found += TextEntity(offset = plain.length, length = inner.length, type = marker.type)
            plain.append(inner)
            at = closeAt + marker.close.length
        } else {
            plain.append(text[at])
            at++
        }
    }
    return FormattedText(text = plain.toString(), entities = found.toPersistentList())
}

/** Where [marker] closes for a text whose opening starts at [at], or -1 when it never really closes. */
private fun closingIndex(
    text: String,
    marker: TypedMarker,
    at: Int,
): Int {
    val from = at + marker.open.length
    val closeAt = text.indexOf(marker.close, from)
    if (closeAt < 0 || closeAt == from) return -1
    val inner = text.substring(from, closeAt)
    return if (!marker.spansLines && inner.contains('\n')) -1 else closeAt
}

/**
 * Cuts a text too long for one message into continuation messages — the «continuation messages» premium
 * feature, free: Telegram's own limit is 4096 characters and this app's compose box has no counter. Each part
 * takes its entities along, re-offset to its own start, so bold or a spoiler crossing a cut simply continues
 * in the next message. A text within the limit comes back as one part, unchanged. Cuts fall on the last
 * newline or space of each part, whichever comes later, so words stay whole; only a word longer than a
 * whole part is cut through. [limit] exists for tests and callers that want smaller parts.
 */
fun FormattedText.splitForSending(limit: Int = CONTINUATION_LIMIT): List<FormattedText> {
    if (text.length <= limit) return listOf(this)
    val parts = mutableListOf<FormattedText>()
    var start = 0
    while (start < text.length) {
        val hardEnd = minOf(start + limit, text.length)
        val cut = if (hardEnd == text.length) hardEnd else cutPoint(text, start, hardEnd)
        parts += partOf(start, cut)
        val separator = cut < text.length && cut > start && (text[cut] == '\n' || text[cut] == ' ')
        start = if (separator) cut + 1 else cut
    }
    return parts
}

/** Where a part that would end at [hardEnd] really ends: its last newline or space, or [hardEnd] itself. */
private fun cutPoint(
    text: String,
    start: Int,
    hardEnd: Int,
): Int {
    val window = text.substring(start, hardEnd)
    val best = maxOf(window.lastIndexOf('\n'), window.lastIndexOf(' '))
    return if (best > 0) start + best else hardEnd
}

/** The part from [start] until [cut], with the entities inside it re-offset to the part's own start. */
private fun FormattedText.partOf(
    start: Int,
    cut: Int,
): FormattedText {
    val shifted =
        entities.mapNotNull { entity ->
            val from = maxOf(entity.offset, start)
            val until = minOf(entity.offset + entity.length, cut)
            if (until > from) TextEntity(offset = from - start, length = until - from, type = entity.type) else null
        }
    return FormattedText(text = text.substring(start, cut), entities = shifted.toPersistentList())
}
