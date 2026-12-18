package dev.purrsi.gram.feature.chat.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import dev.purrsi.gram.core.ui.link.openUnchanged
import dev.purrsi.gram.core.ui.link.rememberAppUriHandler

/**
 * Opens a link of a message with the platform's handler. A link no app opens (a `tg://` link on a device without an
 * app for it) does nothing; Purrsi resolves Telegram's own links itself later (M4).
 */
@Composable
internal fun rememberLinkOpener(): LinkInteractionListener {
    val openUri = rememberUriOpener()
    return remember(openUri) {
        LinkInteractionListener { link ->
            val url = (link as? LinkAnnotation.Url)?.url ?: return@LinkInteractionListener
            val _ = openUri(url)
        }
    }
}

/**
 * Opens a URI with the app's handler ([rememberAppUriHandler]), [unchanged] exactly as given (a sponsored message's
 * link, [openUnchanged]); false if no app on the device opens it.
 */
@Composable
internal fun rememberUriOpener(unchanged: Boolean = false): (String) -> Boolean {
    val uriHandler = rememberAppUriHandler()
    return remember(uriHandler, unchanged) {
        { uri ->
            try {
                if (unchanged) uriHandler.openUnchanged(uri) else uriHandler.openUri(uri)
                true
            } catch (_: IllegalArgumentException) {
                // No app on the device opens it.
                false
            }
        }
    }
}
