package dev.purrsi.gram.feature.instaview

import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatType

/** The row's name: [selfName] where [this] chat is with the account itself, its own title otherwise. */
internal fun Chat.instaRowTitle(
    myUserId: Long?,
    selfName: String,
): String {
    val userId =
        when (val t = type) {
            is ChatType.Private -> t.userId
            is ChatType.Secret -> t.userId
            else -> null
        }
    return if (userId != null && userId == myUserId && selfName.isNotBlank()) selfName else title
}

/** A whole first line shaped like «Sakhavat_com 17:43»: a username-shaped word, a space and a clock time. */
private val AUTO_SIGNED_LINE = Regex("""[@\w.]*[_.@][@\w.]*\s+\d{1,2}:\d{2}""")

/**
 * Drops the account's auto-signed "name time" first line («جملهٔ اولیه تکراری») where the text opens with one,
 * keeping the rest; a text that is only the signature becomes empty.
 */
internal fun String.stripAutoSignature(): String {
    val newline = indexOf('\n')
    val first = (if (newline >= 0) substring(0, newline) else this).trim()
    if (!AUTO_SIGNED_LINE.matches(first)) return this
    return if (newline >= 0) substring(newline + 1).trimStart('\n', '\r') else ""
}
