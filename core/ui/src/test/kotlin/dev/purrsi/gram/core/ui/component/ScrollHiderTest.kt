package dev.purrsi.gram.core.ui.component

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The bars hide on a scroll down past the threshold and return on a scroll up the same (owner decision 2026-12-21):
 * small back-and-forths never flip them, and each flip sums its distance from zero again.
 */
class ScrollHiderTest {
    @Test
    fun `scrolling down past the threshold hides`() {
        val hider = ScrollHider(thresholdPx = 100f)
        hider.onScroll(-60f)
        assertFalse(hider.hidden)
        hider.onScroll(-40f)
        assertTrue(hider.hidden)
    }

    @Test
    fun `scrolling up past the threshold shows again`() {
        val hider = ScrollHider(thresholdPx = 100f)
        hider.onScroll(-200f)
        assertTrue(hider.hidden)
        hider.onScroll(+60f)
        assertTrue(hider.hidden)
        hider.onScroll(+40f)
        assertFalse(hider.hidden)
    }

    @Test
    fun `a small back and forth never flips`() {
        val hider = ScrollHider(thresholdPx = 100f)
        repeat(10) {
            hider.onScroll(-30f)
            hider.onScroll(+25f)
        }
        assertFalse(hider.hidden)
    }

    @Test
    fun `each direction sums from zero`() {
        val hider = ScrollHider(thresholdPx = 100f)
        hider.onScroll(-90f)
        hider.onScroll(+30f)
        assertFalse(hider.hidden)
        hider.onScroll(-90f)
        assertTrue(hider.hidden)
    }

    @Test
    fun `scrolling further the way things are leaves them as they are`() {
        val hider = ScrollHider(thresholdPx = 100f)
        hider.onScroll(-200f)
        assertTrue(hider.hidden)
        hider.onScroll(-200f)
        assertTrue(hider.hidden)
        hider.onScroll(+200f)
        assertFalse(hider.hidden)
        hider.onScroll(+200f)
        assertFalse(hider.hidden)
    }

    @Test
    fun `zero never flips`() {
        val hider = ScrollHider(thresholdPx = 100f)
        repeat(20) { hider.onScroll(0f) }
        assertFalse(hider.hidden)
    }

    @Test
    fun `show puts them back whatever the scroll hid`() {
        val hider = ScrollHider(thresholdPx = 100f)
        hider.onScroll(-200f)
        assertTrue(hider.hidden)
        hider.show()
        assertFalse(hider.hidden)
        hider.onScroll(-200f)
        assertTrue(hider.hidden)
    }
}
