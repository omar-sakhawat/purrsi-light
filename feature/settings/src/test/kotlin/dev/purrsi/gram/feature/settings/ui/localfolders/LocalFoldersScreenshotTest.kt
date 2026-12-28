package dev.purrsi.gram.feature.settings.ui.localfolders

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ChatPermissions
import dev.purrsi.gram.core.domain.model.ChatPosition
import dev.purrsi.gram.core.domain.model.ChatType
import dev.purrsi.gram.core.domain.model.LocalFolder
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

/** Local folders in required visual variants, including only the already privacy-filtered visible chat models. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class LocalFoldersScreenshotTest {
    @get:Rule(order = 0)
    val activityRegistration = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun light() = capture("light", ThemeMode.Light)

    @Test
    fun dark() = capture("dark", ThemeMode.Dark)

    @Test
    fun emptyLight() = capture("emptyLight", ThemeMode.Light, CONTENT.copy(folders = persistentListOf()))

    @Test
    fun folderLight() = capture("folderLight", ThemeMode.Light, CONTENT.copy(selectedId = 1))

    @Test
    fun pickerDark() =
        capture(
            "pickerDark",
            ThemeMode.Dark,
            CONTENT.copy(selectedId = 1, dialog = LocalFoldersDialog.PickChats(1)),
        )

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
        state: LocalFoldersUiState = CONTENT,
    ) = composeRule.captureScreen(javaClass, name, themeMode) { Page(state) }

    private fun captureAudit(variant: ScreenshotVariant) =
        composeRule.captureScreen(javaClass, variant.goldenName, variant) { Page(CONTENT) }

    @Composable
    private fun Page(state: LocalFoldersUiState) {
        LocalFoldersScreen(state, onEvent = {}, onBack = {})
    }

    private companion object {
        val ADA = chat(1, "Ada Lovelace")
        val TEAM = chat(2, "گروه طراحی")
        val NEWS = chat(3, "Android release news")
        val CONTENT =
            LocalFoldersUiState.Content(
                folders =
                    persistentListOf(
                        LocalFolderItem(LocalFolder(1, "Work", persistentListOf(1, 2)), persistentListOf(ADA, TEAM)),
                        LocalFolderItem(LocalFolder(2, "مطالعه", persistentListOf(3)), persistentListOf(NEWS)),
                    ),
                availableChats = persistentListOf(ADA, TEAM, NEWS),
            )

        fun chat(
            id: Long,
            title: String,
        ) = Chat(
            id = id,
            type = ChatType.Private(userId = id),
            title = title,
            photo = null,
            lastMessage = null,
            positions = persistentListOf(ChatPosition(ChatListType.Main, order = id, isPinned = false)),
            unreadCount = 0,
            unreadMentionCount = 0,
            unreadReactionCount = 0,
            lastReadInboxMessageId = 0,
            lastReadOutboxMessageId = 0,
            isMarkedAsUnread = false,
            isMuted = false,
            draft = null,
            hasProtectedContent = false,
            messageAutoDeleteTime = 0,
            permissions = ChatPermissions.All,
        )
    }
}
