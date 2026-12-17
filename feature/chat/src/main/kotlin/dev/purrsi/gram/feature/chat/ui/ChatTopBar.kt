package dev.purrsi.gram.feature.chat.ui

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import dev.purrsi.gram.core.domain.model.ChatHeaderStyle
import dev.purrsi.gram.core.domain.model.ConnectionStatus
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.LeftToRightLayout
import dev.purrsi.gram.core.ui.component.LocalCallStarter
import dev.purrsi.gram.core.ui.component.StateCrossfade
import dev.purrsi.gram.core.ui.text.resolve
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.chatStyle
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.core.ui.transition.AvatarTransformKey
import dev.purrsi.gram.core.ui.transition.avatarTransform
import dev.purrsi.gram.feature.chat.R
import dev.purrsi.gram.feature.chat.ui.secret.SecretChatHeader
import dev.purrsi.gram.feature.chat.ui.secret.selfDestructShortText
import dev.purrsi.gram.feature.chat.ui.secret.selfDestructText
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The conversation's top bar (`docs/DESIGN_SYSTEM.md` §13.5) on the screen's `surfaceContainer`, above the sheet the
 * messages scroll in, in the [style] Settings → Appearance chose (owner decision 2026-12-04). [ChatHeaderStyle.Compact]
 * is Material's standard [TopAppBar]: back, then the chat's avatar and [ChatTitle] at its start, and "More options" at
 * its end with every other action ([compactBarActions]). [ChatHeaderStyle.Detailed] is the [TopAppBar] whose title
 * sits in a rounded pill filling the middle (the chat's avatar beside its name, a group's last writers in place of
 * one avatar) with the chat's actions as buttons ([DetailedActions]):
 * a private chat's call ([ChatHeader.callUserId], through [LocalCallStarter]), a channel's notifications
 * ([onSetMuted]), a secret chat's timer ([onSecretChatEvent], FR-E1) or a forum's [topicAction] ("New topic",
 * "Manage topic"), then "More options". Search ([onSearch], `REQUIREMENTS.md` §5.9) is in "More options" in both, with
 * a private or secret chat's "Chat wallpaper" ([onOpenWallpaper]), the info page and a channel's "Listen to unread
 * posts".
 *
 * The title opens the other user's profile through [onOpenProfile] (`REQUIREMENTS.md` FR-P2) or a group's or channel's
 * info page through [onOpenChatInfo] (FR-P3). While TDLib is not connected ([connection]), "Waiting for network",
 * "Connecting…" or "Updating…" takes the status's place, as Telegram's apps do. Without [onBack] there is no back
 * button: in the detail pane beside the chat list, which has nothing to go back to. It grows with the font scale
 * instead of clipping its title ([titleHeight]).
 *
 * In selection mode ([selectedCount] not null, §6 "Selection mode") a [TopAppBar] of the same height shows
 * "3 selected" in `titleLarge` with a close button that leaves it ([onClearSelection]) in place of back; screen readers
 * hear the count change. The two bars crossfade on the effects springs ([StateCrossfade]).
 */
@Composable
internal fun ChatTopBar(
    header: ChatHeader?,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    selectedCount: Int? = null,
    onClearSelection: () -> Unit = {},
    onOpenProfile: ((userId: Long) -> Unit)? = null,
    onSecretChatEvent: (SecretChatEvent) -> Unit = {},
    onOpenChatInfo: ((chatId: Long) -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
    topicAction: BarAction? = null,
    connection: ConnectionStatus = ConnectionStatus.Ready,
    onSetMuted: (Boolean) -> Unit = {},
    onOpenWallpaper: (() -> Unit)? = LocalOpenChatWallpaper.current,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    style: ChatHeaderStyle = MaterialTheme.chatStyle.headerStyle,
) {
    val barColors =
        TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = containerColor,
        )
    // Keep back at the physical left and chat actions at the physical right in RTL too.
    val edgePadding = PaddingValues(start = MaterialTheme.spacing.small, end = MaterialTheme.spacing.small)
    val compact = style == ChatHeaderStyle.Compact
    val height = titleHeight(style)
    // The two bars crossfade in place, the same height; a new count changes the selection bar's title, not the bar.
    LeftToRightLayout {
        StateCrossfade(
            targetState = selectedCount,
            modifier = modifier,
            contentKey = { it != null },
            label = "ChatTopBar",
        ) { count ->
            if (count == null && header != null) {
                val openInfo = onOpenChatInfo.takeIf { header.opensChatInfo }?.let { { it(header.chatId) } }
                val barActions =
                    if (compact) {
                        compactBarActions(header, onSetMuted, onSecretChatEvent, topicAction)
                    } else {
                        detailedBarActions(header, onSetMuted)
                    }
                val more = moreItems(header, onSearch, openInfo, barActions, onOpenWallpaper)
                val title = @Composable {
                    ChatTitle(header, connection.labelRes(), onOpenProfile, onOpenChatInfo, compact)
                }
                val navigation = @Composable { ChatNavigationIcon(selectedCount = null, onClearSelection = {}, onBack) }
                ConversationBar(
                    header = header,
                    compact = compact,
                    more = more,
                    title = title,
                    navigation = navigation,
                    onSecretChatEvent = onSecretChatEvent,
                    onSetMuted = onSetMuted,
                    topicAction = topicAction,
                    expandedHeight = height,
                    colors = barColors,
                    contentPadding = edgePadding,
                )
            } else {
                TopAppBar(
                    title = { count?.let { SelectionTitle(it) } },
                    navigationIcon = { ChatNavigationIcon(count, onClearSelection, onBack) },
                    // The same height in selection mode, so entering it moves nothing.
                    expandedHeight = height,
                    colors = barColors,
                    contentPadding = edgePadding,
                )
            }
        }
    }
}

/**
 * The conversation's own bar under [ChatTopBar]'s crossfade: Material's [TopAppBar] in [ChatHeaderStyle.Compact]
 * (back, avatar and name, the overflow at its end) or, in Detailed, the pill title Telegram12.4 puts between the
 * buttons with the chat's actions ([DetailedActions]) and the overflow before them.
 */
@Suppress("LongParameterList") // The bar's parts, as one bar.
@Composable
private fun ConversationBar(
    header: ChatHeader,
    compact: Boolean,
    more: List<BarAction>,
    title: @Composable () -> Unit,
    navigation: @Composable () -> Unit,
    onSecretChatEvent: (SecretChatEvent) -> Unit,
    onSetMuted: (Boolean) -> Unit,
    topicAction: BarAction?,
    expandedHeight: Dp,
    colors: TopAppBarColors,
    contentPadding: PaddingValues,
) {
    if (compact) {
        TopAppBar(
            title = title,
            navigationIcon = navigation,
            actions = { MoreMenu(more) },
            expandedHeight = expandedHeight,
            colors = colors,
            contentPadding = contentPadding,
        )
    } else {
        // Telegram 12.4: the avatar and the name in a pill filling the middle, the chat's buttons beside it.
        TopAppBar(
            title = {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier =
                            Modifier.padding(
                                horizontal = MaterialTheme.spacing.medium,
                                vertical = MaterialTheme.spacing.small,
                            ),
                    ) {
                        title()
                    }
                }
            },
            navigationIcon = navigation,
            actions = {
                DetailedActions(header, onSecretChatEvent, onSetMuted, topicAction)
                MoreMenu(more)
            },
            expandedHeight = expandedHeight,
            colors = colors,
            contentPadding = contentPadding,
        )
    }
}

/** "3 selected", a heading whose changes screen readers announce. */
@Composable
private fun SelectionTitle(count: Int) {
    Text(
        text = LocalResources.current.getQuantityString(R.plurals.selection_count, count, count),
        modifier =
            Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        maxLines = 1,
        style = MaterialTheme.typography.titleLarge,
    )
}

/** What the subtitle says while not connected, as the chat list's pill does; null once connected. */
internal fun ConnectionStatus.labelRes(): Int? =
    when (this) {
        ConnectionStatus.WaitingForNetwork -> R.string.chat_waiting_for_network
        ConnectionStatus.ConnectingToProxy -> R.string.chat_connecting_to_proxy
        ConnectionStatus.Connecting -> R.string.chat_connecting
        ConnectionStatus.Updating -> R.string.chat_updating
        ConnectionStatus.Ready -> null
    }
