package dev.purrsi.gram.feature.instaview

import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.feature.instaview.InstaActionsViewModel
import dev.purrsi.gram.feature.instaview.InstaClock
import dev.purrsi.gram.feature.instaview.InstaPostInteractions
import dev.purrsi.gram.feature.instaview.dm.InstaDmViewModel
import dev.purrsi.gram.feature.instaview.feed.InstaFeedViewModel
import dev.purrsi.gram.feature.instaview.post.InstaPostDetailViewModel
import dev.purrsi.gram.feature.instaview.profile.InstaProfileViewModel
import dev.purrsi.gram.feature.instaview.reels.InstaReelsViewModel
import dev.purrsi.gram.feature.instaview.share.InstaShareViewModel
import org.junit.rules.ExternalResource
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/** A compact phone in portrait (`docs/TESTING.md`). */
const val COMPACT_QUALIFIERS = "w411dp-h891dp-xxhdpi"

/**
 * Declares [ComponentActivity] to Robolectric so the compose rule can launch it, without the platform action bar,
 * as the chat list's screenshot support does (`:feature:chats`).
 */
class ComponentActivityRegistration : ExternalResource() {
    override fun before() {
        val application = RuntimeEnvironment.getApplication()
        val packageManager = shadowOf(application.packageManager)
        val activity = packageManager.addActivityIfNotPresent(ComponentName(application, ComponentActivity::class.java))
        activity.theme = android.R.style.Theme_Material_Light_NoActionBar
        packageManager.addOrUpdateActivity(activity)
    }
}

/** Where a golden of the shell's screenshot tests is recorded and verified, as Roborazzi names them. */
fun instaGoldenPath(
    testClass: Class<*>,
    name: String,
): String = "src/test/snapshots/${testClass.name}.$name.png"

/** The shell's view-models on the fakes of [InstaFixtures], for tests that compose the shell or a single tab. */
internal fun instaFeedVm() = InstaFeedViewModel(FakeChatRepository(), FakeGroupRepository())

/** The button worker on the fakes, for every test that draws a working heart, save, repost or share. */
internal fun instaActionsVm() = InstaActionsViewModel(instaInteractions())

/** The post detail's worker on the demo thread of [InstaFixtures]. */
internal fun instaPostDetailVm() =
    InstaPostDetailViewModel(
        FakeMessageRepository(demoThread()),
        FakeUserRepository(demoCommentUsers()),
        instaInteractions(),
    )

/** The share sheet's worker on the demo chats. */
internal fun instaShareVm() = InstaShareViewModel(FakeChatRepository(), FakeMessageActionRepository())

private fun instaInteractions() =
    InstaPostInteractions(
        FakeMessageActionRepository(),
        FakeBookmarkRepository(),
        FakeMessageRepository(),
        FakeUserRepository(),
        FakeChatJoinRepository(),
    )

internal fun instaDmVm() = InstaDmViewModel(FakeChatRepository(), FakeUserRepository())

internal fun instaReelsVm() = InstaReelsViewModel(FakeChatRepository())

internal fun instaProfileVm() =
    InstaProfileViewModel(
        FakeUserRepository(),
        FakeUserProfileRepository(),
        FakeChatRepository(),
        FakeProfileRepository(),
    )

/** Shows [content] in the app's theme wearing the shell's palette, at [direction] (`InstaTheme`). */
@Composable
fun InstaScreenshotTheme(
    themeMode: ThemeMode,
    direction: LayoutDirection = LayoutDirection.Ltr,
    content: @Composable () -> Unit,
) {
    InstaClock.nowSeconds = { MESSAGE_DATE + CLOCK_OFFSET }
    PurrsiTheme(themeMode = themeMode, dynamicColor = false) {
        InstaTheme {
            CompositionLocalProvider(LocalLayoutDirection provides direction, content = content)
        }
    }
}
