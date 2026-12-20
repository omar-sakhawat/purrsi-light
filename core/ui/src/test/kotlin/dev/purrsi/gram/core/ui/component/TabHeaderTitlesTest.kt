package dev.purrsi.gram.core.ui.component

import androidx.activity.ComponentActivity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * [TabHeader]'s titles ([TwoRowTitles], `docs/PERFORMANCE.md`, "Overdraw"): only the rows that can show compose
 * their title, the expanded one at rest, both while the bar collapses, the collapsed one once it is collapsed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@RunWith(RobolectricTestRunner::class)
class TabHeaderTitlesTest {
    @get:Rule(order = 0)
    val activityRegistration = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val composed = mutableSetOf<String>()

    /** The rows whose subtitle is composed: true for the expanded one. */
    private val subtitles = mutableSetOf<Boolean>()
    private lateinit var scrollBehavior: TopAppBarScrollBehavior

    @Test
    fun `the title wears the bar's one style at every point of the collapse`() {
        setHeader()
        assertEquals(setOf(COLLAPSED), composed)

        collapse(fraction = 0.5f)
        assertEquals(setOf(COLLAPSED), composed)

        collapse(fraction = 1f)
        assertEquals(setOf(COLLAPSED), composed)
    }

    @Test
    fun `the subtitle shows the pills while the bar is up, nothing once it collapses`() {
        setHeader()
        assertEquals(setOf(true), subtitles)

        collapse(fraction = 1f)

        assertEquals(emptySet<Boolean>(), subtitles)
    }

    private fun setHeader() {
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
                val expandedSize = pageTitleStyle(expanded = true).fontSize
                TabHeader(
                    scrollBehavior = scrollBehavior,
                    title = { style ->
                        val row = if (style.fontSize == expandedSize) EXPANDED else COLLAPSED
                        DisposableEffect(row) {
                            composed += row
                            onDispose { composed -= row }
                        }
                        Text("Chats", style = style)
                    },
                    subtitle = { expanded ->
                        DisposableEffect(expanded) {
                            subtitles += expanded
                            onDispose { subtitles -= expanded }
                        }
                        Text("3 unread")
                    },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun collapse(fraction: Float) {
        composeRule.runOnIdle {
            val state = scrollBehavior.state
            state.heightOffset = state.heightOffsetLimit * fraction
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val EXPANDED = "expanded"
        const val COLLAPSED = "collapsed"
    }
}
