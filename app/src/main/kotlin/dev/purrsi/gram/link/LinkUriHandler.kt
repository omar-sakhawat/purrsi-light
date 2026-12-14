package dev.purrsi.gram.link

import androidx.compose.ui.platform.UriHandler
import dev.purrsi.gram.core.domain.link.LinkCleaner
import dev.purrsi.gram.core.domain.model.isTelegramLink
import dev.purrsi.gram.core.ui.link.UnchangedUriHandler

/**
 * The app's [UriHandler] (`LocalAppUriHandler`, provided by `MainActivity`): the one hook every link tapped in the app
 * goes through, in messages, bios, descriptions, link previews and sponsored messages. Telegram links
 * ([isTelegramLink]) go to [openTelegramLink], which opens them in Purrsi; every other link to [platform], the
 * system's handler, which opens it in the app the user chose for it (a browser) and throws [IllegalArgumentException]
 * if there is none. While [cleansLinks] says so (Privacy and security, `REQUIREMENTS.md` FR-X8), a link loses its
 * tracking parameters first ([LinkCleaner]); a sponsored message's opens unchanged ([openUriUnchanged]).
 */
internal class LinkUriHandler(
    private val platform: UriHandler,
    private val cleansLinks: () -> Boolean = { false },
    private val openTelegramLink: (String) -> Unit,
) : UnchangedUriHandler {
    override fun openUri(uri: String) = openUriUnchanged(if (cleansLinks()) LinkCleaner.cleanUrl(uri) else uri)

    override fun openUriUnchanged(uri: String) {
        if (isTelegramLink(uri)) openTelegramLink(uri) else platform.openUri(uri)
    }
}
