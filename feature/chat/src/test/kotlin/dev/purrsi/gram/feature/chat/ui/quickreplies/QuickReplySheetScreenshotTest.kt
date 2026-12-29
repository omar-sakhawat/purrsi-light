package dev.purrsi.gram.feature.chat.ui.quickreplies

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.feature.chat.ui.COMPACT
import dev.purrsi.gram.feature.chat.ui.ComponentActivityRegistration
import dev.purrsi.gram.feature.chat.ui.MEDIUM
import dev.purrsi.gram.feature.chat.ui.ScreenshotTheme
import dev.purrsi.gram.feature.chat.ui.ScreenshotVariant
import dev.purrsi.gram.feature.chat.ui.goldenPath
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Intentional goldens of exact local replies, the empty explanation, dark theme, RTL and large text. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class QuickReplySheetScreenshotTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun light() = capture("light", ScreenshotVariant.Light)

    @Test
    fun empty() = capture("empty", ScreenshotVariant.Light, emptyList = true)

    @Test
    fun dark() = capture("dark", ScreenshotVariant.Dark)

    @Test
    fun rtl() = capture("rtl", ScreenshotVariant.Rtl)

    @Test
    @Config(qualifiers = MEDIUM)
    fun medium() = capture("medium", ScreenshotVariant.Light)

    @Test
    @Config(qualifiers = "w411dp-h1400dp-xxhdpi", fontScale = FONT_SCALE_200)
    fun fontScale200() = capture("fontScale200", ScreenshotVariant.Light)

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(
        name: String,
        variant: ScreenshotVariant,
        emptyList: Boolean = false,
    ) {
        composeRule.setContent {
            ScreenshotTheme(variant) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    QuickReplySheetContent(
                        replies =
                            if (emptyList) {
                                persistentListOf()
                            } else {
                                persistentListOf(
                                    QuickReply(1, "Thanks — I’ll check and get back to you."),
                                    QuickReply(2, "I’m on my way.\nSee you soon!"),
                                    QuickReply(3, "  Exact spacing stays here.  "),
                                )
                            },
                        onInsert = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        captureScreenRoboImage(goldenPath(javaClass, name))
    }

    private companion object {
        const val FONT_SCALE_200 = 2f
    }
}
