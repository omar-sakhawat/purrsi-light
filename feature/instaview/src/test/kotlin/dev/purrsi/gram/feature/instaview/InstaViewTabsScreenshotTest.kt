package dev.purrsi.gram.feature.instaview

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.feature.instaview.dm.InstaDmTab
import dev.purrsi.gram.feature.instaview.feed.InstaFeedTab
import dev.purrsi.gram.feature.instaview.profile.InstaProfileTab
import dev.purrsi.gram.feature.instaview.reels.InstaReelsTab
import dev.purrsi.gram.feature.instaview.search.InstaSearchTab
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Each screen of the InstaView shell on the demo chats (`docs/INSTAVIEW.md`), in both palettes and in right-to-left
 * where the story tray mirrors (E3b, «داستان شما» rightmost). The goldens that keep every tab honest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT_QUALIFIERS)
class InstaViewTabsScreenshotTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun feedLight() =
        capture("feedLight", ThemeMode.Light) {
            InstaFeedTab(onOpenStory = {}, viewModel = instaFeedVm(), actionsViewModel = instaActionsVm())
        }

    @Test
    fun feedDark() =
        capture("feedDark", ThemeMode.Dark) {
            InstaFeedTab(onOpenStory = {}, viewModel = instaFeedVm(), actionsViewModel = instaActionsVm())
        }

    @Test
    fun feedRtl() =
        capture("feedRtl", ThemeMode.Light, LayoutDirection.Rtl) {
            InstaFeedTab(onOpenStory = {}, viewModel = instaFeedVm(), actionsViewModel = instaActionsVm())
        }

    @Test
    fun dmLight() = capture("dmLight", ThemeMode.Light) { InstaDmTab(onOpenChat = {}, viewModel = instaDmVm()) }

    @Test
    fun dmDark() = capture("dmDark", ThemeMode.Dark) { InstaDmTab(onOpenChat = {}, viewModel = instaDmVm()) }

    @Test
    fun reelsLight() =
        capture("reelsLight", ThemeMode.Light) {
            InstaReelsTab(onOpenMedia = { _, _ -> }, viewModel = instaReelsVm(), actionsViewModel = instaActionsVm())
        }

    @Test
    fun profileLight() = capture("profileLight", ThemeMode.Light) { InstaProfileTab(viewModel = instaProfileVm()) }

    @Test
    fun searchLight() = capture("searchLight", ThemeMode.Light) { InstaSearchTab(viewModel = instaDmVm()) }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(
        name: String,
        themeMode: ThemeMode,
        direction: LayoutDirection = LayoutDirection.Ltr,
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            InstaScreenshotTheme(themeMode, direction) { content() }
        }
        composeRule.waitForIdle()
        captureScreenRoboImage(instaGoldenPath(javaClass, name))
    }
}
