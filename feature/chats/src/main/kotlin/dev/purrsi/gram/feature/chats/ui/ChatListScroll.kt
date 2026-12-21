package dev.purrsi.gram.feature.chats.ui

import androidx.compose.foundation.layout.ScaffoldDefaults
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import dev.purrsi.gram.core.ui.component.ScrollHider
import dev.purrsi.gram.core.ui.component.floatingToolbarInsets
import dev.purrsi.gram.core.ui.component.screenContentWindowInsets

// The chat list's window insets and its scroll hook (ChatListScreen), kept apart so the screen stays one screen's
// worth of code.

/**
 * The bottom the list keeps clear of: on the Chats tab the floating navigation bar's, in selection mode the selection
 * toolbar's in its place; the archive, pushed on top of the tab where the bar hides, only the system bars'.
 */
@Composable
internal fun contentWindowInsets(
    kind: ChatListKind,
    selectionMode: Boolean,
): WindowInsets {
    val insets =
        when (kind) {
            ChatListKind.Chats -> screenContentWindowInsets()
            ChatListKind.Archive -> ScaffoldDefaults.contentWindowInsets
        }
    return if (selectionMode) insets.union(floatingToolbarInsets()) else insets
}

/**
 * Feeds the list's scrolled pixels to [hider] (owner decision 2026-12-21), so the stories row and the floating
 * navigation bar follow the scroll; the scroll itself is never consumed.
 */
internal fun scrollHides(hider: ScrollHider): NestedScrollConnection =
    object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            hider.onScroll(consumed.y)
            return Offset.Zero
        }
    }
