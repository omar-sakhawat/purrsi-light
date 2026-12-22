package dev.purrsi.gram.feature.instaview

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.feature.instaview.post.InstaPostDetailScreen
import dev.purrsi.gram.feature.instaview.share.InstaShareSheet
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The pushed pages of the InstaView shell (owner Track-6): the post with its comment thread and the share sheet, in
 * both palettes, on the demo post of [InstaFixtures]. The goldens that keep the pages honest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT_QUALIFIERS)
class InstaSubScreensScreenshotTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun postLight() =
        capture("postLight", ThemeMode.Light) {
            InstaPostDetailScreen(post = demoPost(), onBack = {}, viewModel = instaPostDetailVm())
        }

    @Test
    fun postDark() =
        capture("postDark", ThemeMode.Dark) {
            InstaPostDetailScreen(post = demoPost(), onBack = {}, viewModel = instaPostDetailVm())
        }

    @Test
    fun shareLight() =
        capture("shareLight", ThemeMode.Light) {
            InstaShareSheet(post = demoPost(), onDismiss = {}, viewModel = instaShareVm())
        }

    @Test
    fun shareDark() =
        capture("shareDark", ThemeMode.Dark) {
            InstaShareSheet(post = demoPost(), onDismiss = {}, viewModel = instaShareVm())
        }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(
        name: String,
        themeMode: ThemeMode,
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            InstaScreenshotTheme(themeMode) { content() }
        }
        composeRule.waitForIdle()
        captureScreenRoboImage(instaGoldenPath(javaClass, name))
    }
}
