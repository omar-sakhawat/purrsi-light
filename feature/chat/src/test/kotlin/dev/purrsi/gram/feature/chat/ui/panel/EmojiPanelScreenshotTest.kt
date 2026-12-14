package dev.purrsi.gram.feature.chat.ui.panel

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.feature.chat.ui.COMPACT
import dev.purrsi.gram.feature.chat.ui.ComponentActivityRegistration
import dev.purrsi.gram.feature.chat.ui.attach.AttachOption
import dev.purrsi.gram.feature.chat.ui.composer.ChatBottomBar
import dev.purrsi.gram.feature.chat.ui.composer.ComposerPanelState
import dev.purrsi.gram.feature.chat.ui.composer.ComposerText
import dev.purrsi.gram.feature.chat.ui.composer.ComposerUiState
import dev.purrsi.gram.feature.chat.ui.goldenPath
import dev.purrsi.gram.feature.chat.ui.preview.PanelPreviewData
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Goldens of the emoji and sticker panel on a compact phone, light and dark (`docs/TESTING.md`): open below the
 * composer on its emoji tab (the composer's button shows the keyboard icon), and the stickers tab with sections, while
 * it cannot load, and without stickers; the GIF tab with saved GIFs (and with the composer's text as a caption, its
 * bar above them), a search, none found, none saved and an error.
 * Sticker files are not on the device, so stickers show their emoji, GIFs their placeholder. Brand
 * colors.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class EmojiPanelScreenshotTest(
    private val stateName: String,
) {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun light() = capture("light", ThemeMode.Light)

    @Test
    fun dark() = capture("dark", ThemeMode.Dark)

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(
        variant: String,
        themeMode: ThemeMode,
    ) {
        composeRule.setContent {
            PurrsiTheme(themeMode = themeMode, dynamicColor = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        if (stateName == "emoji") {
                            ChatBottomBar(
                                composer =
                                    ComposerUiState.Available(
                                        canSchedule = true,
                                        attachOptions = persistentListOf(AttachOption.Gallery),
                                    ),
                                text = remember { ComposerText() },
                                onSend = {},
                                onFocusChanged = {},
                                panel = PanelPreviewData.content,
                                panelState = remember { ComposerPanelState(open = true) },
                            )
                        } else {
                            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                                EmojiPanel(
                                    state = STATES.getValue(stateName).first,
                                    onEmoji = {},
                                    onBackspace = {},
                                    onSticker = {},
                                    onEvent = {},
                                    modifier = Modifier.fillMaxWidth().height(MaterialTheme.sizes.inputPanelHeight),
                                    initialTab = STATES.getValue(stateName).second,
                                    gifCaption =
                                        if (stateName ==
                                            "gifsCaption"
                                        ) {
                                            GifCaption(GifCaptionChoice()) { true }
                                        } else {
                                            null
                                        },
                                )
                            }
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        captureScreenRoboImage(goldenPath(javaClass, "$stateName.$variant"))
    }

    companion object {
        private val STATES =
            mapOf(
                "emojiPacks" to (PanelPreviewData.emojiPacks to PanelTab.Emoji),
                "stickers" to (PanelPreviewData.content to PanelTab.Stickers),
                "stickersError" to (PanelPreviewData.stickersError to PanelTab.Stickers),
                "stickersEmpty" to (PanelPreviewData.stickersEmpty to PanelTab.Stickers),
                "gifs" to (PanelPreviewData.gifsSaved to PanelTab.Gifs),
                "gifsCaption" to (PanelPreviewData.gifsSaved to PanelTab.Gifs),
                "gifsEmpty" to (PanelPreviewData.gifsEmpty to PanelTab.Gifs),
                "gifsSearch" to (PanelPreviewData.gifsSearch to PanelTab.Gifs),
                "gifsNoResults" to (PanelPreviewData.gifsNoResults to PanelTab.Gifs),
                "gifsError" to (PanelPreviewData.gifsError to PanelTab.Gifs),
            )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun states(): List<String> = listOf("emoji") + STATES.keys
    }
}
