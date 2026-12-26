package dev.purrsi.gram.feature.settings.ui.streaks

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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

/** The device-local streak list, its empty state, and the visual audit's themes, sizes and directions. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class StreaksScreenshotTest {
    @get:Rule(order = 0)
    val activityRegistration = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun light() = capture("light", ThemeMode.Light, content)

    @Test
    fun dark() = capture("dark", ThemeMode.Dark, content)

    @Test
    fun emptyLight() = capture("emptyLight", ThemeMode.Light, StreaksUiState(isLoading = false))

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
    @Config(qualifiers = "w411dp-h1600dp-xxhdpi", fontScale = FONT_SCALE_200)
    fun fontScale200() = capture("fontScale200", ThemeMode.Light, content)

    private fun captureAudit(variant: ScreenshotVariant) =
        composeRule.captureScreen(javaClass, variant.goldenName, variant) { Page(content) }

    private fun capture(
        name: String,
        themeMode: ThemeMode,
        state: StreaksUiState,
    ) = composeRule.captureScreen(javaClass, name, themeMode) { Page(state) }

    @Composable
    private fun Page(state: StreaksUiState) {
        StreaksScreen(state, onEvent = {}, onBack = {})
    }

    private companion object {
        val content =
            StreaksUiState(
                rows =
                    persistentListOf(
                        StreakRow(chatId = 1, title = "Ada Lovelace", days = 12, isActiveToday = true),
                        StreakRow(chatId = 2, title = "Weekend plans", days = 5, isActiveToday = false),
                        StreakRow(chatId = 3, title = "Family", days = 2, isActiveToday = true),
                    ),
                isLoading = false,
            )
    }
}
