package dev.purrsi.gram.feature.chat.ui.panel

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.feature.chat.ui.COMPACT
import dev.purrsi.gram.feature.chat.ui.ComponentActivityRegistration
import dev.purrsi.gram.feature.chat.ui.FONT_SCALE_200
import dev.purrsi.gram.feature.chat.ui.attach.AttachOption
import dev.purrsi.gram.feature.chat.ui.composer.ChatBottomBar
import dev.purrsi.gram.feature.chat.ui.composer.ComposerText
import dev.purrsi.gram.feature.chat.ui.composer.ComposerUiState
import dev.purrsi.gram.feature.chat.ui.goldenPath
import dev.purrsi.gram.feature.chat.ui.preview.PanelPreviewData
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Goldens of the emoji suggested above the composer for ":cat" typed in it (`docs/TESTING.md`): on a compact phone,
 * light, dark and at 200% font (the emoji keep their cells' size). Brand colors.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class EmojiSuggestionsScreenshotTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun light() = capture("light", ThemeMode.Light)

    @Test
    fun dark() = capture("dark", ThemeMode.Dark)

    @Test
    @Config(fontScale = FONT_SCALE_200)
    fun fontScale200() = capture("fontScale200", ThemeMode.Light)

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(
        variant: String,
        themeMode: ThemeMode,
    ) {
        composeRule.setContent {
            PurrsiTheme(themeMode = themeMode, dynamicColor = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        ChatBottomBar(
                            composer =
                                ComposerUiState.Available(
                                    canSchedule = true,
                                    attachOptions = persistentListOf(AttachOption.Gallery),
                                ),
                            text = remember { ComposerText(FormattedText("Look :cat", persistentListOf())) },
                            onSend = {},
                            onFocusChanged = {},
                            panel = EmojiPanelUiState(emojiSuggestions = PanelPreviewData.emojiSuggestions),
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        captureScreenRoboImage(goldenPath(javaClass, "emojiSuggestions.$variant"))
    }
}
