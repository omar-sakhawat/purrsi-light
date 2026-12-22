package dev.purrsi.gram.feature.instaview

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The whole InstaView shell with its five-tab bar (`docs/INSTAVIEW.md` §2), on the demo chats of [InstaFixtures],
 * in both palettes. The goldens that keep the shell honest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT_QUALIFIERS)
class InstaViewShellScreenshotTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun shellLight() = capture("shellLight", ThemeMode.Light)

    @Test
    fun shellDark() = capture("shellDark", ThemeMode.Dark)

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(
        name: String,
        themeMode: ThemeMode,
    ) {
        composeRule.setContent {
            InstaScreenshotTheme(themeMode) {
                InstaViewShell(
                    onOpenChat = {},
                    onOpenStory = {},
                    onOpenMedia = { _, _ -> },
                    feedViewModel = instaFeedVm(),
                    dmViewModel = instaDmVm(),
                    reelsViewModel = instaReelsVm(),
                    profileViewModel = instaProfileVm(),
                    actionsViewModel = instaActionsVm(),
                    postDetailViewModel = instaPostDetailVm(),
                    shareViewModel = instaShareVm(),
                )
            }
        }
        composeRule.waitForIdle()
        captureScreenRoboImage(instaGoldenPath(javaClass, name))
    }
}
