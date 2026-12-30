package dev.purrsi.gram.core.ui.component

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Whether a list's scroll hides the floating bars over it (the story rings' row and the floating navigation bar,
 * `docs/DESIGN_SYSTEM.md` §6.1): scrolling down past [thresholdPx] hides them, and scrolling back up the same distance
 * brings them back (owner decision 2026-12-21, the messaging client's list behaviour).
 *
 * A direction's distance is summed until it reaches the threshold, so a finger's small back-and-forth never flips the
 * bars, and scrolling further the way things already are leaves them as they are.
 */
@Stable
class ScrollHider(
    private val thresholdPx: Float,
) {
    /** Whether the bars hide. Flips only at the threshold, so a scrolled pixel recomposes nothing. */
    var hidden by mutableStateOf(false)
        private set

    /** The distance travelled towards the next flip, in pixels; not observed. */
    private var travelled = 0f

    /** The bars' flip distance, `docs/DESIGN_SYSTEM.md` §6.1. */
    companion object {
        /** The scrolled distance that flips the bars back and forth. */
        val DefaultThreshold: Dp = 32.dp
    }

    /** Applies a scroll of [dyPx] pixels: negative scrolls the list down (towards its later rows), positive up. */
    fun onScroll(dyPx: Float) {
        if (dyPx == 0f) return
        // A signed net towards the threshold: a finger's small back-and-forth never reaches it, a direction's
        // distance does, and each flip sums its distance from zero again.
        travelled += dyPx
        if (travelled <= -thresholdPx) {
            hidden = true
            travelled = 0f
        } else if (travelled >= thresholdPx) {
            hidden = false
            travelled = 0f
        }
    }

    /** Shows the bars again, whatever the scroll hid (a jump to the top leaves no scroll to catch). */
    fun show() {
        hidden = false
        travelled = 0f
    }
}
