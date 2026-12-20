package dev.purrsi.gram.ui

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.purrsi.gram.R
import dev.purrsi.gram.core.ui.text.bidiIsolated
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.navigation.TopLevelDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import dev.purrsi.gram.feature.chats.R as ChatsR
import dev.purrsi.gram.feature.contacts.R as ContactsR

/**
 * [PurrsiNavigationBar]: full-width Material tabs with persistent labels, a separate compact action slot and the
 * Settings account menu; [FloatingNavigationBar] hiding and showing it. A plain [Application] keeps app start-up work
 * out of UI tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, qualifiers = "w411dp-h891dp-xxhdpi")
class PurrsiNavigationBarTest {
    @get:Rule(order = 0)
    val activityRegistration = ActivityRegistration(ComponentActivity::class.java)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val selections = mutableListOf<TopLevelDestination>()

    @Test
    fun `every tab shows its label on a phone, the selected one with its icon`() {
        setBar(selected = TopLevelDestination.Chats)

        composeRule.onNode(hasText(string(R.string.nav_chats)) and isSelectable()).assertIsSelected()
        composeRule.onNode(hasText(string(R.string.nav_contacts)) and isSelectable()).assertIsNotSelected()
        composeRule.onNode(hasText(string(R.string.nav_settings)) and isSelectable()).assertIsNotSelected()
        // The labels name the tabs: no icon of the tabs not selected is heard on its own.
        composeRule.onAllNodes(hasContentDescription(string(R.string.nav_contacts))).assertCountEquals(0)
    }

    @Test
    fun `New chat remains a 56 dp circular action alongside the 64 dp bottom bar`() {
        setBar(selected = TopLevelDestination.Chats, newChat = { BarNewChatButton(shown = true, onClick = {}) })

        val newChat =
            composeRule
                .onNode(hasContentDescription(string(ChatsR.string.new_chat)) and hasClickAction())
                .fetchSemanticsNode()
                .boundsInRoot
        val actionSize = with(composeRule.density) { ACTION_SIZE.toPx() }
        assertEquals(actionSize, newChat.height, 1f)
        assertEquals(newChat.width, newChat.height, 1f)
        assertEquals(with(composeRule.density) { BAR_HEIGHT.toPx() }, navigationBarBounds().height, 1f)
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun `on a narrow phone at a large font scale all destinations keep visible labels`() {
        RuntimeEnvironment.setFontScale(LARGE_FONT_SCALE)
        setBar(selected = TopLevelDestination.Settings)

        composeRule.onNode(hasText(string(R.string.nav_settings)) and isSelectable()).assertIsSelected()
        composeRule.onNode(hasText(string(R.string.nav_chats)) and isSelectable()).assertIsNotSelected()
        composeRule.onNode(hasText(string(R.string.nav_contacts)) and isSelectable()).assertIsNotSelected()
        composeRule.onNode(hasText(string(R.string.nav_profile)) and isSelectable()).assertIsNotSelected()
    }

    @Test
    @Config(qualifiers = "w500dp-h900dp-xxhdpi")
    fun `the bottom bar floats inset from the window and keeps its four tabs evenly distributed`() {
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                Box(Modifier.fillMaxSize()) {
                    PurrsiNavigationBar(
                        selected = TopLevelDestination.Chats,
                        onSelect = {},
                        modifier = Modifier.align(Alignment.BottomCenter),
                        newChat = { BarAddContactButton(shown = true, onClick = {}) },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        val bar = navigationBarBounds()
        val root = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        // Telegram 12.4's bar floats: inset from both window edges rather than spanning them.
        assertTrue("The bar should float inset: ${bar.width} vs ${root.width}", bar.width < root.width)
        val tabWidths =
            TopLevelDestination.entries.map { destination ->
                composeRule
                    .onNodeWithTag("nav_${destination.name.lowercase()}")
                    .fetchSemanticsNode()
                    .boundsInRoot.width
            }
        assertTrue("Uneven tab widths: $tabWidths", tabWidths.max() - tabWidths.min() < 1f)
    }

    @Test
    fun `the Add contact button opens Add contact while shown, and is gone otherwise`() {
        var shown by mutableStateOf(true)
        var clicks = 0
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                BarAddContactButton(shown = shown, onClick = { clicks++ })
            }
        }
        val addContact = string(ContactsR.string.contacts_add)

        composeRule.onNode(hasContentDescription(addContact) and hasClickAction()).performClick()
        assertEquals(1, clicks)

        shown = false
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasContentDescription(addContact)).assertCountEquals(0)
    }

    @Test
    fun `the bottom bar stays full width when the trailing action changes`() {
        var withAction by mutableStateOf(true)
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                PurrsiNavigationBar(
                    selected = TopLevelDestination.Chats,
                    onSelect = {},
                    newChat = if (withAction) ({ BarAddContactButton(shown = false, onClick = {}) }) else null,
                    modifier = Modifier,
                )
            }
        }
        composeRule.waitForIdle()
        val before = navigationBarBounds().width

        withAction = false
        composeRule.waitForIdle()

        assertEquals(before, navigationBarBounds().width, 1f)
    }

    @Test
    fun `selecting a tab reports its destination`() {
        setBar(selected = TopLevelDestination.Chats)

        labeledTab(R.string.nav_settings).performClick()

        assertEquals(listOf(TopLevelDestination.Settings), selections)
    }

    @Test
    fun `switching tabs keeps the bar in place`() {
        var selected by mutableStateOf(TopLevelDestination.Chats)
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                // Centred at the bottom, as in the app.
                Box(Modifier.fillMaxSize()) {
                    PurrsiNavigationBar(
                        selected = selected,
                        onSelect = {},
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
        composeRule.waitForIdle()
        val before = barLeft()
        composeRule.mainClock.autoAdvance = false

        selected = TopLevelDestination.Contacts
        val during =
            List(SWITCH_FRAMES) {
                composeRule.mainClock.advanceTimeByFrame()
                composeRule.waitForIdle()
                barLeft()
            }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        val after = barLeft()

        // The labels' widths differ a little, so the bar may settle a few pixels away; on the way it stays between,
        // give or take the spring's overshoot.
        val tolerance = with(composeRule.density) { OVERSHOOT_TOLERANCE.toPx() }
        val range = (minOf(before, after) - tolerance)..(maxOf(before, after) + tolerance)
        assertTrue("$before → $during → $after", during.all { it in range })
    }

    @Test
    fun `switching tabs recomposes each changed tab once, not with each frame of its animation`() {
        var selected by mutableStateOf(TopLevelDestination.Chats)
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                PurrsiNavigationBar(selected = selected, onSelect = {})
            }
        }
        composeRule.waitForIdle()
        val counter = RecompositionCounter()
        counter.start()
        composeRule.mainClock.autoAdvance = false

        selected = TopLevelDestination.Contacts
        repeat(SWITCH_FRAMES) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
        }

        // The tab left and the tab chosen, once each; their color, indicator and room follow in the draw and layout
        // phases.
        val tabs = counter.recomposedOwnFunctions.count { it.endsWith(".NavigationTab") }
        assertTrue("${counter.recomposedOwnFunctions}", tabs <= CHANGED_TABS)
    }

    // The Settings tab's account menu (docs/adr/0031-multiple-accounts.md)

    @Test
    fun `a long press on the Settings tab opens the account menu, without selecting the tab`() {
        setBar(selected = TopLevelDestination.Chats, accountMenu = accountMenu())

        labeledTab(R.string.nav_settings).performTouchInput { longClick() }

        composeRule.onNode(hasText("Grace Hopper")).assertExists()
        composeRule.onNode(hasText(string(R.string.account_menu_add))).assertExists()
        assertEquals(emptyList<TopLevelDestination>(), selections)
    }

    @Test
    fun `another account in the menu switches to it, and Add account adds one`() {
        setBar(selected = TopLevelDestination.Chats, accountMenu = accountMenu())

        labeledTab(R.string.nav_settings).performTouchInput { longClick() }
        composeRule.onNode(hasText("Grace Hopper")).performClick()
        labeledTab(R.string.nav_settings).performTouchInput { longClick() }
        composeRule.onNode(hasText(string(R.string.account_menu_add))).performClick()

        assertEquals(listOf(1), switches)
        assertEquals(1, adds)
        composeRule.onNode(hasText("Grace Hopper")).assertDoesNotExist()
    }

    @Test
    fun `the shown account in the menu only closes it`() {
        setBar(selected = TopLevelDestination.Chats, accountMenu = accountMenu())

        labeledTab(R.string.nav_settings).performTouchInput { longClick() }
        composeRule.onNode(hasText("Ada Lovelace")).performClick()

        assertEquals(emptyList<Int>(), switches)
        composeRule.onNode(hasText("Ada Lovelace")).assertDoesNotExist()
    }

    @Test
    fun `with an account menu, a tap on the Settings tab still selects it`() {
        setBar(selected = TopLevelDestination.Chats, accountMenu = accountMenu())

        labeledTab(R.string.nav_settings).performClick()

        assertEquals(listOf(TopLevelDestination.Settings), selections)
        composeRule.onNode(hasText("Grace Hopper")).assertDoesNotExist()
    }

    @Test
    fun `screen readers switch accounts and add one through the Settings tab's actions`() {
        setBar(selected = TopLevelDestination.Chats, accountMenu = accountMenu())
        val tab = labeledTab(R.string.nav_settings)

        tab.performCustomAction(string(R.string.account_menu_switch, "Alan Turing".bidiIsolated()))
        tab.performCustomAction(string(R.string.account_menu_add))

        assertEquals(listOf(2), switches)
        assertEquals(1, adds)
        // The shown account is no action, and the other tabs have none.
        labeledTab(R.string.nav_chats).assert(hasNoCustomActions())
    }

    @Test
    fun `without an account menu, a long press on the Settings tab opens nothing`() {
        setBar(selected = TopLevelDestination.Chats)

        labeledTab(R.string.nav_settings).performTouchInput { longClick() }

        composeRule.onNode(hasText(string(R.string.account_menu_add))).assertDoesNotExist()
        labeledTab(R.string.nav_settings).assert(hasNoCustomActions())
    }

    // The floating bar showing and hiding (FloatingNavigationBar)

    @Test
    fun `hidden, the floating bar is neither seen, heard nor touched`() {
        var visible by mutableStateOf(true)
        setFloatingBar { visible }
        val chats = labeledTab(R.string.nav_chats).fetchSemanticsNode().boundsInRoot.center

        visible = false
        composeRule.waitForIdle()

        composeRule.onAllNodes(isSelectable()).assertCountEquals(0)
        composeRule.onRoot().performTouchInput { click(chats) }
        assertEquals(emptyList<TopLevelDestination>(), selections)
    }

    @Test
    fun `the floating bar comes back as it left, without composing it anew`() {
        var visible by mutableStateOf(true)
        setFloatingBar { visible }
        val tab = labeledTab(R.string.nav_chats).fetchSemanticsNode().id

        visible = false
        composeRule.waitForIdle()
        visible = true
        composeRule.waitForIdle()

        // The same node: the bar stayed composed while hidden.
        assertEquals(tab, labeledTab(R.string.nav_chats).assertIsSelected().fetchSemanticsNode().id)
        labeledTab(R.string.nav_settings).performClick()
        assertEquals(listOf(TopLevelDestination.Settings), selections)
    }

    @Test
    fun `coming back, the floating bar is placed in the frame that shows it, and measured no more`() {
        var visible by mutableStateOf(true)
        var measures = 0
        val counted =
            Modifier.layout { measurable, constraints ->
                measures++
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
        setFloatingBar(counted) { visible }
        visible = false
        composeRule.waitForIdle()
        val measuredBefore = measures
        composeRule.mainClock.autoAdvance = false

        visible = true
        // The write reaches the next frame, as a recomposition's would, not after it.
        Snapshot.sendApplyNotifications()
        composeRule.mainClock.advanceTimeByFrame()

        labeledTab(R.string.nav_chats).assertIsSelected()
        assertEquals("Measured again as it came back", measuredBefore, measures)
    }

    @Test
    fun `the floating bar slides down as it hides, by less than twice its height`() {
        var visible by mutableStateOf(true)
        setFloatingBar { visible }
        val barHeight =
            composeRule
                .onNodeWithTag(FLOATING_BAR_TAG)
                .fetchSemanticsNode()
                .size.height
        // Kept while the bar's semantics are gone: the tab's coordinates include the bar's graphics layer.
        val tab = labeledTab(R.string.nav_chats).fetchSemanticsNode().layoutInfo.coordinates
        val restingTop = tab.boundsInRoot().top
        composeRule.mainClock.autoAdvance = false

        visible = false
        val tops =
            List(HIDING_FRAMES) {
                composeRule.mainClock.advanceTimeByFrame()
                composeRule.waitForIdle()
                tab.boundsInRoot().top
            }

        val lowest = tops.max()
        assertTrue("$restingTop → $tops", lowest > restingTop && lowest < restingTop + 2 * barHeight)
        composeRule.onAllNodes(isSelectable()).assertCountEquals(0)
    }

    private fun setFloatingBar(
        probe: Modifier = Modifier,
        visible: () -> Boolean,
    ) {
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                Box(Modifier.fillMaxSize()) {
                    FloatingNavigationBar(
                        visible = visible(),
                        selected = TopLevelDestination.Chats,
                        onSelect = { selections += it },
                        modifier = Modifier.align(Alignment.BottomCenter).testTag(FLOATING_BAR_TAG).then(probe),
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    /** The navigation container's bounds, used to assert the full-width compact bar. */
    private fun navigationBarBounds() = composeRule.onNodeWithTag("navigation_bar").fetchSemanticsNode().boundsInRoot

    private fun barLeft(): Float = labeledTab(R.string.nav_chats).fetchSemanticsNode().boundsInRoot.left

    private fun setBar(
        selected: TopLevelDestination,
        accountMenu: AccountMenuActions? = null,
        newChat: (@Composable () -> Unit)? = null,
    ) {
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                PurrsiNavigationBar(
                    selected = selected,
                    onSelect = { selections += it },
                    accountMenu = accountMenu,
                    newChat = newChat,
                )
            }
        }
    }

    private val switches = mutableListOf<Int>()
    private var adds = 0

    private fun accountMenu() = AccountMenuActions(PreviewMenu, onSwitch = { switches += it }, onAdd = { adds++ })

    private fun labeledTab(
        @StringRes label: Int,
    ) = composeRule.onNode((hasText(string(label)) or hasContentDescription(string(label))) and isSelectable())

    private fun string(
        @StringRes id: Int,
        vararg args: Any,
    ): String = RuntimeEnvironment.getApplication().getString(id, *args)

    /** Runs the node's custom accessibility action labelled [label], as a screen reader does. */
    private fun SemanticsNodeInteraction.performCustomAction(label: String) {
        val actions = fetchSemanticsNode().config[SemanticsActions.CustomActions]
        composeRule.runOnUiThread { actions.single { it.label == label }.action() }
        composeRule.waitForIdle()
    }

    private fun hasNoCustomActions() =
        SemanticsMatcher("has no custom actions") { SemanticsActions.CustomActions !in it.config }

    private companion object {
        const val CHANGED_TABS = 2
        const val LARGE_FONT_SCALE = 2f

        /** Material NavigationBar's container height. */
        val BAR_HEIGHT = 64.dp

        /** The compact action buttons keep their independent 56 dp token. */
        val ACTION_SIZE = 56.dp

        /** Enough frames for the tabs' springs to play out. */
        const val SWITCH_FRAMES = 40

        /** Enough frames for the floating bar to slide and fade away. */
        const val HIDING_FRAMES = 30

        const val FLOATING_BAR_TAG = "floating_bar"

        /** Rounding of animated item bounds between frames. */
        val OVERSHOOT_TOLERANCE = 3.dp
    }
}
