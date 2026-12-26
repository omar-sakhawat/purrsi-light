package dev.purrsi.gram.feature.chat.ui.composer

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import dev.purrsi.gram.core.domain.model.Sticker
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.feature.chat.R
import dev.purrsi.gram.feature.chat.ui.COMPACT
import dev.purrsi.gram.feature.chat.ui.ComponentActivityRegistration
import dev.purrsi.gram.feature.chat.ui.attach.AttachOption
import dev.purrsi.gram.feature.chat.ui.panel.EMOJI_GRID_TEST_TAG
import dev.purrsi.gram.feature.chat.ui.panel.EmojiPanelEvent
import dev.purrsi.gram.feature.chat.ui.panel.EmojiPanelUiState
import dev.purrsi.gram.feature.chat.ui.preview.PanelPreviewData
import dev.purrsi.gram.feature.chat.ui.voice.VoiceRecordingUiState
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The emoji and sticker panel from the composer: the button opens it and tells the panel's view model, emoji go into
 * the text and become recent, the backspace deletes, stickers are sent, back and the keyboard button close it, and
 * editing a message shows emoji only. The GIF tab's search keeps the panel open while it has the focus.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class ComposerPanelTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<EmojiPanelEvent>()
    private val stickers = mutableListOf<Sticker>()
    private lateinit var panel: ComposerPanelState

    private fun setComposer(
        text: ComposerText = ComposerText(),
        composer: ComposerUiState.Available =
            ComposerUiState.Available(canSchedule = true, attachOptions = persistentListOf(AttachOption.Gallery)),
        recording: VoiceRecordingUiState? = null,
        panelContent: EmojiPanelUiState = PanelPreviewData.content,
    ): ComposerText {
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                panel = remember { ComposerPanelState() }
                ChatBottomBar(
                    composer = composer,
                    text = text,
                    onSend = {},
                    onFocusChanged = {},
                    recording = recording,
                    panel = panelContent,
                    onPanelEvent = { events += it },
                    onSendSticker = { stickers += it },
                    panelState = panel,
                )
            }
        }
        return text
    }

    /** The panel's events but the field's text, which the composer hands over for sticker suggestions. */
    private val panelEvents get() = events.filterNot { it is EmojiPanelEvent.TextChanged }

    private fun openPanel() {
        composeRule.onNodeWithContentDescription(string(R.string.panel_open)).performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `the emoji button opens the panel, which starts loading`() {
        setComposer()

        openPanel()

        assertTrue(panel.isOpen)
        assertEquals(listOf(EmojiPanelEvent.Opened), panelEvents)
        composeRule.onNodeWithContentDescription(string(R.string.panel_keyboard)).assertExists()
    }

    @Test
    fun `an emoji goes into the text and becomes recent, and the backspace deletes it`() {
        val text = setComposer()
        openPanel()

        composeRule.onNodeWithTag(EMOJI_GRID_TEST_TAG).performScrollToIndex(FIRST_SMILEY_INDEX + 1)
        composeRule.onNodeWithText("😃").performClick()
        val typed = text.content.text
        composeRule.onNodeWithContentDescription(string(R.string.panel_backspace)).performClick()

        assertEquals("😃", typed)
        assertTrue(
            "the pick reaches the panel: $panelEvents",
            panelEvents.any { it == EmojiPanelEvent.EmojiPicked("😃") },
        )
        assertEquals("", text.content.text)
        // The emoji alone in the field reaches the panel for its sticker suggestions, the cursor after it.
        assertTrue(events.any { it is EmojiPanelEvent.TextChanged && it.text == "😃" && it.cursor == "😃".length })
    }

    @Test
    fun `a sticker tapped on the stickers tab is sent`() {
        setComposer()
        openPanel()

        composeRule.onNodeWithContentDescription(string(R.string.panel_tab_stickers)).performClick()
        composeRule.onNodeWithContentDescription(string(UiR.string.preview_sticker_emoji, "🐱")).performClick()

        assertEquals(listOf("🐱"), stickers.map { it.emoji })
    }

    @Test
    fun `while editing, only emoji show`() {
        setComposer(composer = ComposerUiState.Available(canSchedule = true))
        openPanel()

        composeRule.onNodeWithContentDescription(string(R.string.panel_tab_stickers)).assertDoesNotExist()
        // The «Premium emoji, free» row shows above the lazy grid, so explicitly reach its first smiley.
        composeRule.onNodeWithText(string(R.string.premium_emoji_row_title)).assertExists()
        composeRule.onNodeWithTag(EMOJI_GRID_TEST_TAG).performScrollToIndex(FIRST_SMILEY_INDEX)
        composeRule.onNodeWithText("😀").assertExists()
    }

    @Test
    fun `back closes the panel`() {
        setComposer()
        openPanel()

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        assertFalse(panel.isOpen)
        composeRule.onNodeWithContentDescription(string(R.string.panel_open)).assertExists()
    }

    @Test
    fun `the keyboard button closes the panel when no keyboard comes`() {
        setComposer()
        openPanel()

        composeRule.onNodeWithContentDescription(string(R.string.panel_keyboard)).performClick()
        composeRule.mainClock.advanceTimeBy(KEYBOARD_WAIT_MILLIS)
        composeRule.waitForIdle()

        assertFalse(panel.isOpen)
    }

    @Test
    fun `the GIF search keeps the panel while it has the focus`() {
        setComposer(panelContent = PanelPreviewData.gifsSaved)
        openPanel()

        composeRule.onNodeWithContentDescription(string(R.string.panel_tab_gifs)).performClick()
        composeRule.onNodeWithText(string(R.string.panel_gifs_search)).performClick()
        composeRule.waitForIdle()

        assertTrue(panel.isOpen)
        assertTrue(panel.searching)

        composeRule.runOnUiThread { panel.close() }
        composeRule.waitForIdle()

        assertFalse(panel.searching)
    }

    private fun string(
        @StringRes id: Int,
        vararg args: Any,
    ): String = RuntimeEnvironment.getApplication().getString(id, *args)

    private companion object {
        // Recent header and five recent emoji, then the smileys header.
        const val FIRST_SMILEY_INDEX = 7

        // More than ComposerPanelEffects waits for a keyboard.
        const val KEYBOARD_WAIT_MILLIS = 1_000L
    }
}
