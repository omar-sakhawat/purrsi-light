package dev.purrsi.gram.feature.instaview

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.feature.instaview.activity.InstaActivityScreen
import dev.purrsi.gram.feature.instaview.editprofile.InstaEditProfileScreen
import dev.purrsi.gram.feature.instaview.follows.InstaFollowsScreen
import dev.purrsi.gram.feature.instaview.likes.InstaLikesScreen
import dev.purrsi.gram.feature.instaview.settings.InstaSavedScreen
import dev.purrsi.gram.feature.instaview.settings.InstaSettingsScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The people pages of the InstaView shell (owner Track-6): likes, follows, edit profile, settings, activity and
 * saved, in both palettes, over the demo people of [InstaPeople]. The goldens that keep the pages honest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT_QUALIFIERS)
class InstaPeopleScreensScreenshotTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun likesLight() =
        capture("likesLight", ThemeMode.Light) {
            InstaLikesScreen(chatId = DEMO_CHAT_ID, messageId = DEMO_POST_ID, onBack = {
            }, onOpenChat = {}, viewModel = instaLikesVm())
        }

    @Test
    fun likesDark() =
        capture("likesDark", ThemeMode.Dark) {
            InstaLikesScreen(chatId = DEMO_CHAT_ID, messageId = DEMO_POST_ID, onBack = {
            }, onOpenChat = {}, viewModel = instaLikesVm())
        }

    @Test
    fun followsLight() =
        capture("followsLight", ThemeMode.Light) {
            InstaFollowsScreen(onBack = {}, onOpenChat = {}, viewModel = instaFollowsVm())
        }

    @Test
    fun followsDark() =
        capture("followsDark", ThemeMode.Dark) {
            InstaFollowsScreen(onBack = {}, onOpenChat = {}, viewModel = instaFollowsVm())
        }

    @Test
    fun editProfileLight() =
        capture("editProfileLight", ThemeMode.Light) {
            InstaEditProfileScreen(onBack = {}, viewModel = instaEditProfileVm())
        }

    @Test
    fun editProfileDark() =
        capture("editProfileDark", ThemeMode.Dark) {
            InstaEditProfileScreen(onBack = {}, viewModel = instaEditProfileVm())
        }

    @Test
    fun settingsLight() =
        capture("settingsLight", ThemeMode.Light) {
            InstaSettingsScreen(
                onBack = {},
                onActivity = {},
                onSaved = {},
                onOpenSettings = {},
                viewModel = instaSettingsVm(),
            )
        }

    @Test
    fun settingsDark() =
        capture("settingsDark", ThemeMode.Dark) {
            InstaSettingsScreen(
                onBack = {},
                onActivity = {},
                onSaved = {},
                onOpenSettings = {},
                viewModel = instaSettingsVm(),
            )
        }

    @Test
    fun activityLight() =
        capture("activityLight", ThemeMode.Light) {
            InstaActivityScreen(onBack = {}, onOpenChat = {}, viewModel = instaActivityVm())
        }

    @Test
    fun activityDark() =
        capture("activityDark", ThemeMode.Dark) {
            InstaActivityScreen(onBack = {}, onOpenChat = {}, viewModel = instaActivityVm())
        }

    @Test
    fun savedLight() =
        capture("savedLight", ThemeMode.Light) {
            InstaSavedScreen(onBack = {}, onOpenChat = {}, viewModel = instaSavedVm())
        }

    @Test
    fun savedDark() =
        capture("savedDark", ThemeMode.Dark) {
            InstaSavedScreen(onBack = {}, onOpenChat = {}, viewModel = instaSavedVm())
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
