package dev.purrsi.gram.ui

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.android.testing.UninstallModules
import dev.purrsi.gram.MainActivityUiState
import dev.purrsi.gram.R
import dev.purrsi.gram.core.tdlib.AuthState
import dev.purrsi.gram.core.tdlib.ConnectionState
import dev.purrsi.gram.core.tdlib.TdlibClient
import dev.purrsi.gram.core.tdlib.di.TdlibModule
import dev.purrsi.gram.core.testing.FakeTdlibClient
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.feature.chat.ui.nowplaying.NowPlayingTabsPillSample
import dev.purrsi.gram.ui.ChatsScript.ADA_TITLE
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The player pill on the tabs (NA-01) in the app shell, with a sample voice message playing: above the floating
 * navigation bar on a phone; at the bottom of the Chats tab's list pane beside the navigation rail (expanded windows,
 * phones in landscape), gone while a conversation shows beside the list, which has its own; at the bottom of the other
 * tabs there. The chats of [ChatsScript] run on a [FakeTdlibClient] bound with Hilt.
 */
@HiltAndroidTest
@UninstallModules(TdlibModule::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class, qualifiers = EXPANDED)
class TabsPillTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val activityRegistration = ActivityRegistration(HiltTestActivity::class.java)

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @BindValue
    @JvmField
    val tdlibClient: TdlibClient =
        FakeTdlibClient(authState = AuthState.Ready, connectionState = ConnectionState.Ready).also(ChatsScript::install)

    @Test
    fun expanded() = capture()

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun landscape() = capture()

    @Test
    @Config(qualifiers = COMPACT)
    fun compact() = capture()

    @Test
    fun `one pill on the Chats tab, at its list's bottom`() {
        setApp()

        assertEquals(1, pills())
    }

    @Test
    fun `a conversation beside the list takes the pill away`() {
        setApp()

        composeRule.onAllNodes(adaRow).onFirst().performClick()

        composeRule.waitUntil(TIMEOUT_MILLIS) { pills() == 0 }
    }

    @Test
    fun `the other tabs show it at their bottom`() {
        setApp()
        val contacts = RuntimeEnvironment.getApplication().getString(R.string.nav_contacts)

        composeRule.onAllNodes(hasText(contacts) and hasClickAction()).onFirst().performClick()
        composeRule.waitForIdle()

        assertEquals(1, pills())
    }

    /** Ada's row in the list, which screen readers hear by its description (the sample pill has her name too). */
    private val adaRow = hasContentDescription(ADA_TITLE, substring = true) and hasClickAction()

    private fun pills() = composeRule.onAllNodes(hasText(SUBTITLE)).fetchSemanticsNodes().size

    private fun setApp() {
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                PurrsiApp(
                    uiState = MainActivityUiState.SignedIn,
                    nowPlayingPill = { visible, _, onHeight, previous, modifier ->
                        NowPlayingTabsPillSample(visible, onHeight, modifier, previous)
                    },
                )
            }
        }
        // The chat list gets its state from a background dispatcher.
        composeRule.waitUntil(TIMEOUT_MILLIS) {
            composeRule.onAllNodes(adaRow).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private fun capture() {
        setApp()
        composeRule.onRoot().captureRoboImage()
    }

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L

        /** The sample pill's second line, its chat. */
        const val SUBTITLE = "Analytical Engine club"
    }
}

private const val COMPACT = "w411dp-h891dp-xxhdpi"
private const val EXPANDED = "w840dp-h891dp-xxhdpi"
private const val LANDSCAPE = "w891dp-h411dp-land-xxhdpi"
