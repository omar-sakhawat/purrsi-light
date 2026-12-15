package dev.purrsi.gram.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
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
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import org.drinkless.tdlib.TdApi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import dev.purrsi.gram.feature.chats.R as ChatsR
import dev.purrsi.gram.feature.settings.R as SettingsR

/**
 * Key screens in Android's pseudo-locales (`docs/TRANSLATING.md`), which debug builds generate: `en-XA` sets every
 * string accented and about a third longer, as German or Finnish would, and `ar-XB` mirrors the layout and the text
 * right to left, as Arabic or Hebrew would. The chat list (empty, with its navigation) and Settings, on a compact
 * phone; texts must wrap or end in an ellipsis, never be cut or overlap, and right-to-left layouts must mirror.
 */
@HiltAndroidTest
@UninstallModules(TdlibModule::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class PseudoLocaleScreenshotTest {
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
    @Config(qualifiers = "en-rXA-$COMPACT")
    fun chatsLongText() = captureChats()

    @Test
    @Config(qualifiers = "ar-rXB-$COMPACT")
    fun chatsRightToLeft() = captureChats()

    @Test
    @Config(qualifiers = "en-rXA-$COMPACT")
    fun settingsLongText() = captureSettings()

    @Test
    @Config(qualifiers = "ar-rXB-$COMPACT")
    fun settingsRightToLeft() = captureSettings()

    private fun showApp() {
        composeRule.setContent {
            PurrsiTheme(themeMode = ThemeMode.Light, dynamicColor = false) {
                PurrsiApp(uiState = MainActivityUiState.SignedIn)
            }
        }
        // The chat list gets its state from a background dispatcher.
        waitForText(ChatsR.string.chat_list_empty_title)
    }

    private fun captureChats() {
        showApp()
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureSettings() {
        showApp()
        // Settings is the third tab of the four (Chats, Contacts, Settings, Profile), found by its place:
        // the pseudo-locale rewrites every label, so the text cannot name it.
        composeRule.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).let { tabs ->
            tabs[SETTINGS_TAB_INDEX].performClick()
        }
        waitForText(SettingsR.string.settings_appearance)
        composeRule.onRoot().captureRoboImage()
    }

    private fun waitForText(id: Int) {
        val text = RuntimeEnvironment.getApplication().getString(id)
        composeRule.waitUntil(TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        /** Chats, Contacts, Settings, Profile. */
        const val SETTINGS_TAB_INDEX = 2
        const val TIMEOUT_MILLIS = 5_000L
    }
}

private const val COMPACT = "w411dp-h891dp-xxhdpi"
