package dev.purrsi.gram.feature.settings.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.core.ui.text.LocalPhoneNumbersHidden
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.core.ui.theme.SolidIconHue
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.navigation.route
import dev.purrsi.gram.feature.settings.ui.COMPACT
import dev.purrsi.gram.feature.settings.ui.ComponentActivityRegistration
import dev.purrsi.gram.feature.settings.ui.SettingsEvent
import dev.purrsi.gram.feature.settings.ui.SettingsPage
import dev.purrsi.gram.feature.settings.ui.SettingsScreen
import dev.purrsi.gram.feature.settings.ui.SettingsSubPage
import dev.purrsi.gram.feature.settings.ui.SettingsUiState
import dev.purrsi.gram.feature.settings.ui.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import dev.purrsi.gram.core.ui.R as UiR

/**
 * Settings home (`docs/DESIGN_SYSTEM.md` §13.9): settings search finds pages by their titles
 * and summaries and opens them, the account card's buttons open their pages and its menu switches accounts, the phone
 * number shows on request unless "Hide phone numbers" is on, and every page of the standard home stays reachable.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class SettingsHomeTest {
    @get:Rule(order = 0)
    val activityRegistration = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val opened = mutableListOf<SettingsPage>()
    private val openedSubPages = mutableListOf<SettingsSubPage>()
    private val events = mutableListOf<SettingsEvent>()

    private fun string(id: Int): String = RuntimeEnvironment.getApplication().getString(id)

    private fun show(
        state: SettingsUiState = SettingsPreviewData.content,
        phoneNumbersHidden: Boolean = false,
        themeMode: ThemeMode = ThemeMode.Light,
        summaries: SettingsHomeSummaries = SettingsPreviewData.homeSummaries,
    ) {
        composeRule.setContent {
            PurrsiTheme(themeMode = themeMode, dynamicColor = false) {
                CompositionLocalProvider(LocalPhoneNumbersHidden provides phoneNumbersHidden) {
                    SettingsScreen(
                        state = state,
                        onEvent = { events += it },
                        onOpenPage = { opened += it },
                        onOpenSubPage = { openedSubPages += it },
                        summaries = summaries,
                    )
                }
            }
        }
    }

    private fun search(query: String) {
        composeRule
            .onNode(hasContentDescription(string(R.string.settings_home_search)) and hasClickAction())
            .performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput(query)
        composeRule.waitForIdle()
    }

    @Test
    fun `search finds a page by a word of its summary and opens it`() {
        show()
        search("sticker")

        // The page comes first; the pages above it, which name it as their summary, follow.
        composeRule
            .onAllNodes(hasText(string(R.string.settings_home_stickers_emoji)) and hasClickAction())[0]
            .performClick()

        assertEquals(listOf(SettingsPage.Stickers), opened)
    }

    @Test
    fun `search finds pages beyond the groups, such as the QR code`() {
        show()
        search("qr")

        composeRule.onNode(hasText(string(R.string.settings_my_qr_title)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.MyQrCode), opened)
    }

    @Test
    fun `search finds a page above a page and opens it there`() {
        show()
        search("blocked")

        composeRule.onNode(hasText(string(R.string.settings_blocked_users)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsSubPage.BlockedUsers), openedSubPages)
        assertEquals(emptyList<SettingsPage>(), opened)
    }

    @Test
    fun `search finds a single setting by its name and opens its page`() {
        show()
        search("incognito")

        composeRule.onNode(hasText(string(R.string.settings_incognito_keyboard)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.PrivacySecurity), opened)
    }

    @Test
    fun `search finds the typing status switch by a word of its name`() {
        show()
        search("typing")

        composeRule.onNode(hasText(string(R.string.settings_send_typing_status)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.PrivacySecurity), opened)
    }

    @Test
    fun `search finds the link cleaning switch by a word of its name`() {
        show()
        search("tracking")

        composeRule.onNode(hasText(string(R.string.settings_clean_links)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.PrivacySecurity), opened)
    }

    @Test
    fun `search finds the phone number sharing switch by its name`() {
        show()
        search("new contacts")

        composeRule.onNode(hasText(string(R.string.settings_share_phone_number)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.PrivacySecurity), opened)
    }

    @Test
    fun `search finds the Birthdays switch by its name`() {
        show()
        search("birthdays")

        composeRule.onNode(hasText(string(R.string.settings_birthdays_row)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.PrivacySecurity), opened)
    }

    @Test
    fun `search finds the folder tabs' unread counters switch by its name`() {
        show()
        search("unread counters")

        composeRule.onNode(hasText(string(R.string.settings_folder_tab_counters)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.ChatFolders), opened)
    }

    @Test
    fun `search finds the send silently switch by its name`() {
        show()
        search("silently")

        composeRule.onNode(hasText(string(R.string.settings_send_silently)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.Chats), opened)
    }

    @Test
    fun `search finds the confirm bot commands switch by its name`() {
        show()
        search("bot commands")

        composeRule.onNode(hasText(string(R.string.settings_confirm_bot_commands)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.Chats), opened)
    }

    @Test
    fun `search finds the undo and redo switch by its name`() {
        show()
        search("undo")

        composeRule.onNode(hasText(string(R.string.settings_undo_redo)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.Chats), opened)
    }

    @Test
    fun `search finds the drafts button switch by its name`() {
        show()
        search("drafts button")

        composeRule.onNode(hasText(string(R.string.settings_drafts_button)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.Chats), opened)
    }

    @Test
    fun `search finds the catch-up switch by its name`() {
        show()
        search("catch up")

        composeRule.onNode(hasText(string(R.string.settings_catch_up)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.Chats), opened)
    }

    @Test
    fun `search finds the shouts switch by its name`() {
        show()
        search("shouts")

        composeRule.onNode(hasText(string(R.string.settings_shouts)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.Appearance), opened)
    }

    @Test
    fun `search finds the compact chat list switch by its name`() {
        show()
        search("compact")

        composeRule.onNode(hasText(string(R.string.settings_compact_chat_list)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.Chats), opened)
    }

    @Test
    fun `search finds the notes and names switch by its name`() {
        show()
        search("notes")

        composeRule.onNode(hasText(string(R.string.settings_notes_and_names)) and hasClickAction()).performClick()

        assertEquals(listOf(SettingsPage.Chats), opened)
    }

    @Test
    fun `every page above a page has its own entry and route`() {
        val entries = SubPageEntries.map { (it.destination as HomeDestination.SubPage).subPage }
        assertEquals(SettingsSubPage.entries.toList(), entries)
        assertEquals(
            SettingsSubPage.entries.size,
            SettingsSubPage.entries
                .map { it.route }
                .toSet()
                .size,
        )
        assertEquals(SettingsSubPage.entries.size, SubPageEntries.map { it.title }.toSet().size)
    }

    @Test
    fun `search finds the wallpaper page by its own name`() {
        val resources = RuntimeEnvironment.getApplication().resources
        val found = searchEntries(SearchEntries, "wallpaper", resources, Locale.US).map { it.destination }

        assertTrue(HomeDestination.SubPage(SettingsSubPage.ChatWallpaper) in found)
    }

    @Test
    fun `search that finds nothing says so`() {
        show()
        search("zebra")

        composeRule.onAllNodes(hasText(string(R.string.settings_home_no_results))).assertCountEquals(1)
    }

    @Test
    fun `closing search shows the home again`() {
        show()
        search("data")

        composeRule.onNode(hasContentDescription(string(R.string.settings_home_search_close))).performClick()

        composeRule.onAllNodes(hasText(string(R.string.settings_appearance))).assertCountEquals(1)
    }

    @Test
    fun `the Account row opens Edit profile and the card's QR icon the QR code`() {
        show()

        composeRule.onNode(hasText(string(R.string.settings_home_account)) and hasClickAction()).performClick()
        composeRule
            .onNode(hasContentDescription(string(R.string.settings_home_qr_code)) and hasClickAction())
            .performClick()

        assertEquals(listOf(SettingsPage.EditProfile, SettingsPage.MyQrCode), opened)
    }

    @Test
    fun `the phone number shows on request`() {
        show()
        val number = SettingsPreviewData.content.account!!.phoneNumber
        composeRule.onAllNodes(hasText(number, substring = true)).assertCountEquals(0)

        composeRule.onNode(hasContentDescription(string(R.string.settings_home_show_phone))).performClick()

        // The number and the username share one line: "+44 7911 123456 • @ada".
        composeRule.onAllNodes(hasText(number, substring = true)).assertCountEquals(1)
    }

    @Test
    fun `while phone numbers are hidden the number stays masked, without the button`() {
        show(phoneNumbersHidden = true)

        composeRule.onAllNodes(hasContentDescription(string(R.string.settings_home_show_phone))).assertCountEquals(0)
    }

    @Test
    fun `a row of the Accounts card switches to that account`() {
        show(SettingsPreviewData.withOtherAccounts)
        val other = SettingsPreviewData.otherAccounts.first()

        composeRule.onNode(hasText(other.name) and hasClickAction()).performScrollTo().performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.SwitchAccount(other.slot)), events)
    }

    @Test
    fun `the Accounts card names the other accounts and offers Add account while one can be added`() {
        show(
            SettingsPreviewData.withOtherAccounts.copy(
                otherAccounts = SettingsPreviewData.otherAccounts,
                canAddAccount = true,
            ),
        )

        composeRule.onNodeWithText(string(R.string.settings_accounts)).assertExists()
        for (other in SettingsPreviewData.otherAccounts) {
            composeRule.onNodeWithText(other.name).performScrollTo().assertExists()
        }
        composeRule.onNodeWithText(string(R.string.settings_add_account)).performScrollTo().performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.AddAccount), events)
    }

    @Test
    fun `without other accounts the Accounts card is not shown`() {
        show()

        composeRule.onAllNodes(hasText(string(R.string.settings_accounts))).assertCountEquals(0)
    }

    @Test
    fun `a group without a row is not shown`() {
        val groups = listOf(HomeGroup(R.string.settings_reminders, emptyList(), SolidIconHue.Orange))
        composeRule.setContent {
            PurrsiTheme(themeMode = ThemeMode.Light, dynamicColor = false) {
                Column {
                    SettingsHomeGroups(
                        summaries = SettingsPreviewData.homeSummaries,
                        onOpen = {},
                        selection = null,
                        groups = groups,
                    )
                }
            }
        }

        composeRule.onAllNodes(hasText(string(R.string.settings_reminders))).assertCountEquals(0)
        composeRule.onAllNodes(hasText(string(R.string.reminders_on_this_phone))).assertCountEquals(0)
    }

    @Test
    fun `on this phone lists reminders with how many are to come, and opens them`() {
        show(summaries = SettingsPreviewData.homeSummaries.copy(upcomingReminders = 3))

        composeRule.onNodeWithText("3 upcoming").assertExists()
        composeRule.onNodeWithText(string(R.string.settings_reminders)).performScrollTo().performClick()

        assertEquals(listOf(SettingsPage.Reminders), opened)
    }

    @Test
    fun `keyword alerts are on the home`() {
        show()

        composeRule
            .onNode(hasText(string(R.string.settings_keyword_alerts)) and hasClickAction())
            .performScrollTo()
            .performClick()

        assertEquals(listOf(SettingsPage.KeywordAlerts), opened)
    }

    @Test
    fun `focus is on this phone`() {
        show()

        composeRule.onNodeWithText(string(R.string.settings_focus)).performScrollTo().performClick()

        assertEquals(listOf(SettingsPage.Focus), opened)
    }

    @Test
    fun `on this phone shows a tool's row with the group's footer`() {
        val tool =
            page(
                SettingsPage.Appearance,
                R.string.settings_appearance,
                R.string.settings_appearance_summary,
                UiR.drawable.ic_shield_filled,
            )
        val groups =
            listOf(
                HomeGroup(
                    R.string.settings_reminders,
                    listOf(tool),
                    SolidIconHue.Orange,
                    R.string.reminders_on_this_phone,
                ),
            )
        composeRule.setContent {
            PurrsiTheme(themeMode = ThemeMode.Light, dynamicColor = false) {
                Column {
                    SettingsHomeGroups(
                        summaries = SettingsPreviewData.homeSummaries,
                        onOpen = { opened += (it as HomeDestination.Page).page },
                        selection = null,
                        groups = groups,
                    )
                }
            }
        }

        composeRule.onNode(hasText(string(R.string.settings_reminders))).assertExists()
        composeRule.onNode(hasText(string(R.string.reminders_on_this_phone))).assertExists()
        composeRule.onNode(hasText(string(R.string.settings_appearance)) and hasClickAction()).performClick()
        assertEquals(listOf(SettingsPage.Appearance), opened)
    }

    @Test
    fun `the first card holds Telegram's Settings rows in Telegram's order`() {
        val pages = HomeGroups.first().entries.mapNotNull { (it.destination as? HomeDestination.Page)?.page }
        assertEquals(
            listOf(
                SettingsPage.EditProfile,
                SettingsPage.Appearance,
                SettingsPage.PrivacySecurity,
                SettingsPage.Notifications,
                SettingsPage.DataStorage,
                SettingsPage.ChatFolders,
                SettingsPage.ActiveSessions,
                SettingsPage.PowerSaving,
                SettingsPage.Language,
            ),
            pages,
        )
    }

    @Test
    fun `every page of the standard home stays reachable`() {
        val reachable =
            HomeGroups.flatMap { it.entries }.mapNotNull { (it.destination as? HomeDestination.Page)?.page }.toSet()
        val standard =
            listOf(
                SettingsPage.EditProfile,
                SettingsPage.Appearance,
                SettingsPage.Chats,
                SettingsPage.ChatFolders,
                SettingsPage.Stickers,
                SettingsPage.Notifications,
                SettingsPage.DataStorage,
                SettingsPage.PowerSaving,
                SettingsPage.Language,
                SettingsPage.PrivacySecurity,
                SettingsPage.About,
            )
        assertEquals(emptyList<SettingsPage>(), standard - reachable)
    }

    @Test
    fun `search ignores case and accents and needs every word`() {
        val resources = RuntimeEnvironment.getApplication().resources
        val found = searchEntries(SearchEntries, "PRÍVACY security", resources, Locale.US)
        assertEquals(HomeDestination.Page(SettingsPage.PrivacySecurity), found.first().destination)
        // The pages above Privacy and security and its settings found by name, whose summary names it, follow it.
        val above =
            found
                .drop(1)
                .map { entry ->
                    when (val destination = entry.destination) {
                        is HomeDestination.SubPage -> destination.subPage.parent
                        is HomeDestination.Page -> destination.page
                        else -> null
                    }
                }.toSet()
        assertEquals(setOf(SettingsPage.PrivacySecurity), above)
        assertEquals(emptyList<HomeEntry>(), searchEntries(SearchEntries, "  ", resources, Locale.US))
    }

    @Test
    fun `the home's cards hold their pages in Telegram's order, with no More group`() {
        val pages =
            HomeGroups.map { group ->
                group.entries.mapNotNull { (it.destination as? HomeDestination.Page)?.page }
            }
        assertEquals(
            listOf(
                listOf(
                    SettingsPage.EditProfile,
                    SettingsPage.Appearance,
                    SettingsPage.PrivacySecurity,
                    SettingsPage.Notifications,
                    SettingsPage.DataStorage,
                    SettingsPage.ChatFolders,
                    SettingsPage.ActiveSessions,
                    SettingsPage.PowerSaving,
                    SettingsPage.Language,
                ),
                listOf(
                    SettingsPage.Chats,
                    SettingsPage.Stickers,
                    SettingsPage.Reminders,
                    SettingsPage.Focus,
                    SettingsPage.KeywordAlerts,
                    SettingsPage.Backup,
                    SettingsPage.About,
                ),
            ),
            pages,
        )
    }

    @Test
    fun `search no longer finds Recent calls, which the Contacts tab opens`() {
        val resources = RuntimeEnvironment.getApplication().resources
        assertEquals(emptyList<HomeEntry>(), searchEntries(SearchEntries, "recent calls", resources, Locale.US))
    }

    @Test
    fun `Appearance's row is Telegram's Chat Settings, in the first card`() {
        val first = HomeGroups.first().entries
        val appearance = first.single { (it.destination as? HomeDestination.Page)?.page == SettingsPage.Appearance }
        assertEquals(R.string.settings_appearance, appearance.title)
        assertEquals(R.string.settings_home_account, first.first().title)
        assertEquals(SettingsPage.EditProfile, (first.first().destination as HomeDestination.Page).page)
    }

    @Test
    fun `search finds the pages that moved to Chats under it, and those that stayed under Appearance`() {
        val resources = RuntimeEnvironment.getApplication().resources
        val chats = string(R.string.settings_chats)
        val appearance = string(R.string.settings_appearance)
        for ((subPage, parent) in listOf(
            SettingsSubPage.DoubleTapReaction to chats,
            SettingsSubPage.SwipeActions to chats,
            SettingsSubPage.ChatsShownFirst to chats,
            SettingsSubPage.ChatWallpaper to appearance,
            SettingsSubPage.ColorTheme to appearance,
        )) {
            val entry = SearchEntries.single { it.destination == HomeDestination.SubPage(subPage) }
            assertEquals(parent, resources.getString(entry.summary))
        }
        val found = searchEntries(SearchEntries, "swipe", resources, Locale.US).map { it.destination }
        // The Chats row, whose summary names swipes, then the page above it.
        assertEquals(
            listOf(HomeDestination.Page(SettingsPage.Chats), HomeDestination.SubPage(SettingsSubPage.SwipeActions)),
            found,
        )
    }

    @Test
    fun `search finds snippets, transcription, the login email, passkeys, the personal channel and the color`() {
        val resources = RuntimeEnvironment.getApplication().resources
        val expected =
            mapOf(
                SettingsSubPage.Snippets to R.string.settings_chats,
                SettingsSubPage.Transcription to R.string.settings_chats,
                SettingsSubPage.LoginEmail to R.string.settings_privacy_security,
                SettingsSubPage.Passkeys to R.string.settings_privacy_security,
                SettingsSubPage.PersonalChannel to R.string.settings_home_account,
                SettingsSubPage.ProfileColor to R.string.settings_home_account,
            )
        for ((subPage, parent) in expected) {
            val entry = SearchEntries.single { it.destination == HomeDestination.SubPage(subPage) }
            assertEquals(string(parent), resources.getString(entry.summary))
            val found = searchEntries(SearchEntries, resources.getString(entry.title), resources, Locale.US)
            assertTrue("$subPage", entry in found)
        }
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun searchResults() {
        show()
        search("data")
        captureScreenRoboImage("src/test/snapshots/${javaClass.name}.searchResults.png")
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun searchResultsDark() {
        show(themeMode = ThemeMode.Dark)
        search("notif")
        captureScreenRoboImage("src/test/snapshots/${javaClass.name}.searchResultsDark.png")
    }

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun accountsCard() {
        show(SettingsPreviewData.withOtherAccounts.copy(canAddAccount = true))
        composeRule.waitForIdle()
        captureScreenRoboImage("src/test/snapshots/${javaClass.name}.accountsCard.png")
    }
}
