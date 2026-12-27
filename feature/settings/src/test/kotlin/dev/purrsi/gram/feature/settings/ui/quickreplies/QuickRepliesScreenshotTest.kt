package dev.purrsi.gram.feature.settings.ui.quickreplies

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.feature.settings.ui.COMPACT
import dev.purrsi.gram.feature.settings.ui.ComponentActivityRegistration
import dev.purrsi.gram.feature.settings.ui.FONT_SCALE_200
import dev.purrsi.gram.feature.settings.ui.MEDIUM
import dev.purrsi.gram.feature.settings.ui.ScreenshotVariant
import dev.purrsi.gram.feature.settings.ui.captureScreen
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Quick replies in required theme, contrast, direction, width and font-scale variants, plus dialogs and empty state. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class QuickRepliesScreenshotTest {
    @get:Rule(order = 0)
    val activityRegistration = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun light() = capture("light", ThemeMode.Light)

    @Test
    fun dark() = capture("dark", ThemeMode.Dark)

    @Test
    fun emptyLight() = capture("emptyLight", ThemeMode.Light, CONTENT.copy(replies = persistentListOf()))

    @Test
    fun addingLight() = capture("addingLight", ThemeMode.Light, CONTENT.copy(draft = "سلام! How can I help?"))

    @Test
    fun deletingDark() = capture("deletingDark", ThemeMode.Dark, CONTENT.copy(deleting = CONTENT.replies.first()))

    @Test
    fun amoled() = captureAudit(ScreenshotVariant.Amoled)

    @Test
    fun highContrast() = captureAudit(ScreenshotVariant.HighContrast)

    @Test
    fun rtl() = captureAudit(ScreenshotVariant.Rtl)

    @Test
    @Config(qualifiers = MEDIUM)
    fun medium() = captureAudit(ScreenshotVariant.Medium)

    @Test
    @Config(qualifiers = "w411dp-h1200dp-xxhdpi", fontScale = FONT_SCALE_200)
    fun fontScale200() = capture("fontScale200", ThemeMode.Light)

    private fun capture(
        name: String,
        themeMode: ThemeMode,
        state: QuickRepliesUiState = CONTENT,
    ) = composeRule.captureScreen(javaClass, name, themeMode) { Page(state) }

    private fun captureAudit(variant: ScreenshotVariant) =
        composeRule.captureScreen(javaClass, variant.goldenName, variant) { Page(CONTENT) }

    @Composable
    private fun Page(state: QuickRepliesUiState) {
        QuickRepliesScreen(state, onEvent = {}, onBack = {})
    }

    private companion object {
        val CONTENT =
            QuickRepliesUiState.Content(
                replies =
                    persistentListOf(
                        QuickReply(1, "Thank you — I’ll check and get back to you."),
                        QuickReply(2, "درود! پیام‌تان رسید."),
                        QuickReply(3, "Could we move this to tomorrow at 10:30?"),
                    ),
            )
    }
}
