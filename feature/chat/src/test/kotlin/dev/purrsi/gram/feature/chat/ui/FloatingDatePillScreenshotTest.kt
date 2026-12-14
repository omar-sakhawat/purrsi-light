package dev.purrsi.gram.feature.chat.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.AccountWallpapers
import dev.purrsi.gram.core.domain.model.Wallpaper
import dev.purrsi.gram.core.ui.theme.WallpaperColorsTheme
import dev.purrsi.gram.core.ui.theme.isDarkTheme
import dev.purrsi.gram.feature.chat.ui.preview.ChatPreviewData
import dev.purrsi.gram.feature.chat.ui.wallpaper.ConversationWallpaper
import dev.purrsi.gram.feature.chat.ui.wallpaper.LocalConversationWallpaper
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Goldens of a group conversation while its messages are dragged: the date pill at the top with its search button
 * after it (owner decision 2026-12-04), in light, dark, right to left, at 200% font and over a wallpaper.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class FloatingDatePillScreenshotTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun light() = capture(ScreenshotVariant.Light)

    @Test
    fun dark() = capture(ScreenshotVariant.Dark)

    @Test
    fun rtl() = capture(ScreenshotVariant.Rtl)

    @Test
    @Config(fontScale = FONT_SCALE_200)
    fun fontScale200() = capture(ScreenshotVariant.Light, "fontScale200")

    @Test
    fun wallpaper() = capture(ScreenshotVariant.Light, "wallpaper", wallpaper = true)

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(
        variant: ScreenshotVariant,
        name: String = variant.goldenName,
        wallpaper: Boolean = false,
    ) {
        composeRule.setContent {
            ScreenshotTheme(variant) {
                val fill = WARM_FILL.takeIf { wallpaper }
                val chosen = ConversationWallpaper(account = AccountWallpapers(light = fill, dark = fill))
                CompositionLocalProvider(LocalConversationWallpaper provides chosen) {
                    WallpaperColorsTheme(chosen.forTheme(isDarkTheme()).seed, Dispatchers.Unconfined) {
                        ChatScreen(state = ChatPreviewData.groupChat, onEvent = {}, onBack = {})
                    }
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(SETTLED_MILLIS)
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false
        // Held, so the list is still scrolling when the picture is taken; the pill and the button have grown in.
        composeRule.onNodeWithTag(MESSAGE_LIST_TEST_TAG).performTouchInput {
            down(center)
            moveBy(Offset(0f, DRAG_PX), delayMillis = DRAG_MILLIS)
        }
        composeRule.mainClock.advanceTimeBy(SETTLED_MILLIS)
        captureScreenRoboImage(goldenPath(javaClass, name))
    }

    private companion object {
        val WARM_FILL = Wallpaper.Fill(1, persistentListOf(0xB4744B, 0xE8C9A0), rotationDegrees = 45)
        const val SETTLED_MILLIS = 2_000L
        const val DRAG_PX = 120f
        const val DRAG_MILLIS = 200L
    }
}
