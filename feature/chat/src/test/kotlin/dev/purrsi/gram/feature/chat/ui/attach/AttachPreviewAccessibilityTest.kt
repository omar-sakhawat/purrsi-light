package dev.purrsi.gram.feature.chat.ui.attach

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import dev.purrsi.gram.core.testing.assertAccessible
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.feature.chat.ui.COMPACT
import dev.purrsi.gram.feature.chat.ui.ComponentActivityRegistration
import dev.purrsi.gram.feature.chat.ui.composer.ComposerText
import dev.purrsi.gram.feature.chat.ui.content.PreviewImages
import dev.purrsi.gram.feature.chat.ui.preview.AttachPreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The attach preview for screen readers and touch (audit A15): every photo's and video's remove button, drawn small
 * at the thumbnail's corner, is named and takes a 48 dp touch target, as every other control of the sheet does.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class AttachPreviewAccessibilityTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `every control of the media preview has a name and a touch target`() {
        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                PurrsiTheme(dynamicColor = false) {
                    PreviewImages {
                        AttachPreviewSheet(
                            preview = AttachPreviewData.media,
                            caption = ComposerText(),
                            onEvent = {},
                            onSend = {},
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription("Remove Photo 1 of 4", substring = true).assertExists()
        composeRule.assertAccessible()
    }
}
