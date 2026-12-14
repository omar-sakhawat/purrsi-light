package dev.purrsi.gram.ui

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.android.testing.UninstallModules
import dev.purrsi.gram.MainActivityUiState
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.core.tdlib.AuthState
import dev.purrsi.gram.core.tdlib.ConnectionState
import dev.purrsi.gram.core.tdlib.TdError
import dev.purrsi.gram.core.tdlib.TdResult
import dev.purrsi.gram.core.tdlib.TdlibClient
import dev.purrsi.gram.core.tdlib.di.TdlibModule
import dev.purrsi.gram.core.testing.FakeTdlibClient
import dev.purrsi.gram.core.testing.assertAccessible
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import org.drinkless.tdlib.TdApi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import dev.purrsi.gram.feature.chats.R as ChatsR

/**
 * The app shell's controls (the floating navigation bar's tabs and search, the chat list's chrome around an empty
 * list) have names and 48 dp touch targets ([assertAccessible], `docs/audit/accessibility.md`), on a compact phone
 * and at 200% font scale.
 */
@HiltAndroidTest
@UninstallModules(TdlibModule::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class, qualifiers = "w411dp-h891dp-xxhdpi")
class AppShellAccessibilityTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val activityRegistration = ActivityRegistration(HiltTestActivity::class.java)

    @get:Rule(order = 1)
    val notificationsAllowed = NotificationsAllowed()

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @BindValue
    @JvmField
    val tdlibClient: TdlibClient =
        FakeTdlibClient(authState = AuthState.Ready, connectionState = ConnectionState.Ready).apply {
            // TDLib's answer once a chat list is loaded completely: the list is empty.
            on(TdApi.LoadChats::class, TdResult.Failure(TdError(404, "Not Found")))
        }

    @Test
    fun `the navigation and the chat list's chrome are accessible`() {
        showApp()
        composeRule.assertAccessible()
    }

    @Test
    @Config(fontScale = 2f)
    fun `they are at 200 percent font scale too`() {
        showApp()
        composeRule.assertAccessible()
    }

    private fun showApp() {
        composeRule.setContent {
            PurrsiTheme(themeMode = ThemeMode.Light, dynamicColor = false) {
                PurrsiApp(uiState = MainActivityUiState.SignedIn)
            }
        }
        // The chat list gets its state from a background dispatcher.
        val empty = RuntimeEnvironment.getApplication().getString(ChatsR.string.chat_list_empty_title)
        composeRule.waitUntil(
            TIMEOUT_MILLIS,
        ) { composeRule.onAllNodes(hasText(empty)).fetchSemanticsNodes().isNotEmpty() }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
