package dev.purrsi.gram.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.LeftToRightLayout
import dev.purrsi.gram.core.ui.component.floatingNavigationBarHeight
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.core.ui.trace.CloseChatTrace
import dev.purrsi.gram.navigation.TopLevelDestination
import kotlinx.coroutines.launch
import java.text.NumberFormat

/**
 * [PurrsiNavigationBar] while [visible] (`docs/DESIGN_SYSTEM.md` §6.1): it slides in from below by its own height on
 * the motion scheme's default spatial spring while it fades in on the default effects spring, and slides away and fades
 * out on the fast ones. The slide and the fade are read in the draw phase, so they never recompose or relayout.
 *
 * Hidden, it stays composed, but is neither placed (drawn, touched) nor in the semantics tree. Screens pushed above a
 * tab hide it; keeping the full-width bar composed ensures the first returning frame only places it and does not
 * rebuild the tab contents.
 *
 * [selected] is the tab the user is on, also while a screen pushed above it hides the bar, so the bar slides away and
 * back as it was instead of deselecting its tab on the way out and selecting it again on the way in. [accountMenu] is
 * the Settings tab's ([PurrsiNavigationBar]).
 */
@Composable
internal fun FloatingNavigationBar(
    visible: Boolean,
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
    accountMenu: AccountMenuActions? = null,
    newChat: (@Composable () -> Unit)? = null,
) {
    val motionScheme = MaterialTheme.motionScheme
    // 1 while shown, 0 while hidden: how far the bar is in its place, and its alpha.
    val position = remember { Animatable(if (visible) 1f else 0f) }
    val alpha = remember { Animatable(if (visible) 1f else 0f) }
    val placed = remember { derivedStateOf { alpha.value > 0f } }
    // The same modifier whether shown or not, reading [visible] where it places the bar: coming back only places it
    // again, and measures nothing, in the frame that shows it (Back's second frame, which draws the list for the first
    // time).
    val shown = rememberUpdatedState(visible)
    val placement = remember { Modifier.placedWhile { shown.value || placed.value } }
    // Read as the composition applies, so the mark lands in the frame that shows the bar again, not in a later one.
    val wasVisible = remember { booleanArrayOf(visible) }
    SideEffect {
        if (visible && !wasVisible[0]) CloseChatTrace.mark(CloseChatTrace.NAV_BAR_SHOW)
        wasVisible[0] = visible
    }
    LaunchedEffect(visible) {
        val target = if (visible) 1f else 0f
        launch {
            position.animateTo(
                target,
                if (visible) motionScheme.defaultSpatialSpec() else motionScheme.fastSpatialSpec(),
            )
        }
        alpha.animateTo(target, if (visible) motionScheme.defaultEffectsSpec() else motionScheme.fastEffectsSpec())
    }
    PurrsiNavigationBar(
        selected = selected,
        onSelect = onSelect,
        accountMenu = accountMenu,
        newChat = newChat,
        modifier =
            modifier
                .then(placement)
                .then(if (visible) Modifier else Modifier.clearAndSetSemantics {})
                .graphicsLayer {
                    translationY = (1f - position.value) * size.height
                    this.alpha = alpha.value.coerceIn(0f, 1f)
                },
    )
}

/** Places this content only while [placed]; otherwise it is measured but neither drawn nor reached by touches. */
private fun Modifier.placedWhile(placed: () -> Boolean): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { if (placed()) placeable.place(0, 0) }
    }

/**
 * The compact-window bottom navigation bar (`docs/DESIGN_SYSTEM.md` §6.1): Material's full-width 80 dp
 * [NavigationBar] with persistent icons and labels for every [TopLevelDestination]. The Chats header continues to own
 * search. The Settings tab keeps its long-press account menu ([AccountMenuAnchor]); [newChat] is the contextual action
 * floated above the trailing edge, not a fifth destination. The bar's content insets and hidden/show animation are
 * coordinated by the shell.
 */
@Composable
internal fun PurrsiNavigationBar(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
    accountMenu: AccountMenuActions? = null,
    newChat: (@Composable () -> Unit)? = null,
) {
    Box(modifier.fillMaxWidth()) {
        // Telegram 12.4's floating glass bar: inset from the window's edges on the shape scale's largest corners, the
        // sheet's tonal step a breath translucent so the list shows through, floating on the folder bar's elevation
        // (docs/DESIGN_SYSTEM.md §13.3, the two floating bars match).
        // The tabs run left to right in both layouts, Chats leftmost, as the folder tab strip's order and the
        // reference client's bar (owner decision 2026-12-20, like the lists of `docs/DESIGN_SYSTEM.md` §5.1). The
        // wrap belongs on the bar itself: a provider inside the content cannot turn the NavigationBar's own row
        // around, which mirrored the tabs' order and the unread badge's corner on RTL.
        LeftToRightLayout {
            Surface(
                modifier =
                    Modifier
                        .padding(horizontal = MaterialTheme.spacing.medium)
                        .fillMaxWidth()
                        .height(floatingNavigationBarHeight())
                        .testTag("navigation_bar"),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                shadowElevation = FloatingToolbarDefaults.ContainerExpandedElevationWithFab,
            ) {
                NavigationBar(
                    modifier = Modifier.fillMaxWidth().height(floatingNavigationBarHeight()),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    NavigationTabs(selected, onSelect, accountMenu)
                }
            }
        }
        // Keep all four destinations evenly distributed across the entire bar. The contextual Add contact action
        // floats above its trailing edge, just like New chat on the Chats tab, instead of consuming a fifth nav slot.
        newChat?.let {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(y = -(floatingNavigationBarHeight() + MaterialTheme.spacing.medium)),
            ) { it() }
        }
    }
}

/** The bar's evenly weighted destinations, with the Settings account menu where present. */
@Composable
private fun androidx.compose.foundation.layout.RowScope.NavigationTabs(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    accountMenu: AccountMenuActions?,
) {
    TopLevelDestination.entries.forEach { destination ->
        val isSelected = destination == selected
        val icon = if (isSelected) destination.selectedIcon else destination.unselectedIcon
        val label = stringResource(destination.label)
        AccountMenuAnchor(
            menu = accountMenu?.state?.takeIf { destination == TopLevelDestination.Settings },
            onSwitch = { accountMenu?.onSwitch?.invoke(it) },
            onAdd = { accountMenu?.onAdd?.invoke() },
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) { trigger ->
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(destination) },
                icon = {
                    val me = accountMenu?.state?.accounts?.firstOrNull { it.isActive }
                    // Telegram's look (owner decision 2026-12-19): the Profile tab carries the signed-in avatar.
                    if (destination == TopLevelDestination.Profile && me != null) {
                        Avatar(photo = me.photo, name = me.name, id = me.userId, size = 24.dp)
                    } else if (destination == TopLevelDestination.Chats && me != null && me.unreadChats > 0) {
                        // The Chats tab's unread chats as a badge on its icon (owner decision 2026-12-20).
                        BadgedBox(badge = { ChatsTabBadge(me.unreadChats) }) {
                            Icon(painter = painterResource(icon), contentDescription = null)
                        }
                    } else {
                        Icon(painter = painterResource(icon), contentDescription = null)
                    }
                },
                label = { Text(label, maxLines = 1) },
                alwaysShowLabel = true,
                modifier = trigger.testTag("nav_${destination.name.lowercase()}"),
            )
        }
    }
}

/**
 * The Chats tab's unread badge ([TopLevelDestination]): the account's unread chats, capped at "999+", in the device's
 * digits (the reference client's tab badge; owner decision 2026-12-20).
 */
@Composable
private fun ChatsTabBadge(unreadChats: Int) {
    val number = NumberFormat.getIntegerInstance()
    Badge(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Text(
            text =
                if (unreadChats >
                    MAX_UNREAD_SHOWN
                ) {
                    "${number.format(MAX_UNREAD_SHOWN)}+"
                } else {
                    number.format(unreadChats)
                },
            maxLines = 1,
        )
    }
}

private const val MAX_UNREAD_SHOWN = 999

@PurrsiPreviews
@Composable
private fun PurrsiNavigationBarPreview() {
    PurrsiPreview {
        PurrsiNavigationBar(selected = TopLevelDestination.Chats, onSelect = {})
    }
}
