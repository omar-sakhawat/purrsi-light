package dev.purrsi.gram.feature.chats.ui

import android.content.res.Resources
import android.icu.text.ListFormatter
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import dev.purrsi.gram.core.domain.model.ArchiveRowStyle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.text.spokenList
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.unreadBadgeColors
import dev.purrsi.gram.feature.chats.R
import dev.purrsi.gram.feature.chats.ui.preview.ChatListPreviewData
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The "Archived chats" row at the top of the main list (`REQUIREMENTS.md` FR-L3), which opens the archive: Material's
 * list item, the archive symbol on a 40 dp tonal circle where a chat's avatar is (so its title lines up with the
 * chats'), its unread chats as a count pill at the end, and the archived chats' names under its title in the Full
 * style ([ArchiveEntry.isCompact] drops the names line). Its title stays in the muted title colour whatever its
 * unread count: it names no chat (owner decision 2026-12-20, the reference client's row). It cannot be selected; in
 * selection mode it is disabled ([enabled]).
 *
 * - **Its style** ([onStyle]; none: the row only opens the archive): a long press (with the list item's `LongPress`
 *   haptic) opens an expressive menu ([ArchiveRowMenu]) to keep the chats' names or not, or to hide it; a swipe either
 *   way hides it ([ArchiveRowSwipe]); screen readers get the same as custom actions. While its menu is open it takes
 *   the list item's `large` selected shape in `secondaryContainer`, as a contact's row does.
 *
 * For screen readers it is one node: "Archived chats, Ada, Grace and Alan, 2 unread chats".
 */
@Composable
internal fun ArchiveRow(
    entry: ArchiveEntry,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onStyle: ((ArchiveRowStyle) -> Unit)? = null,
) {
    val title = stringResource(R.string.chat_list_archived_chats)
    val supporting = archiveSummary(entry)
    val unread =
        if (entry.unreadCount > 0) {
            val count = entry.unreadCount
            LocalResources.current.getQuantityString(R.plurals.chat_list_a11y_unread_chats, count, count)
        } else {
            null
        }
    val description = spokenList(LocalResources.current, listOf(title, supporting, unread))
    val insets = rowInsets()
    val resources = LocalResources.current
    var menuOpen by remember { mutableStateOf(false) }
    val styles = if (enabled && onStyle != null) onStyle else null
    val restingContainer = RestingContainer(ListItemDefaults.colors().containerColor, ListItemDefaults.shapes())
    ArchiveRowSwipe(onHide = styles?.let { { it(ArchiveRowStyle.Hidden) } }, modifier = modifier) { dragged ->
        Box {
            ListItem(
                onClick = onClick,
                // Inset like the chats' rows ([ChatListItem]).
                modifier =
                    Modifier
                        .padding(insets)
                        .then(if (dragged) restingContainer.modifier else Modifier)
                        .semantics {
                            contentDescription = description
                            if (styles != null) customActions = styleActions(resources, styles)
                        },
                enabled = enabled,
                onLongClick = if (styles != null) ({ menuOpen = true }) else null,
                onLongClickLabel = if (styles != null) stringResource(R.string.chat_list_archive_row_menu) else null,
                shapes = listItemShapes(rounded = menuOpen || dragged),
                colors = listItemColors(selected = menuOpen),
                contentPadding = insetContentPadding(insets),
                leadingContent = { ArchiveIcon() },
                trailingContent = { if (entry.unreadCount > 0) ArchiveUnreadCount(entry.unreadCount) },
            ) {
                Column {
                    ArchiveTitle(title)
                    if (!entry.isCompact) ArchiveNames(supporting)
                }
            }
            if (styles != null) {
                ArchiveRowMenu(
                    expanded = menuOpen,
                    onDismiss = { menuOpen = false },
                    onStyle = {
                        menuOpen = false
                        styles(it)
                    },
                )
            }
        }
    }
}

/**
 * What a row being swiped draws behind itself from its first frame: its resting container, in the list item's selected
 * shape (`large`), covering what the swipe reveals; at rest its own container is transparent, as the chats' rows'
 * ([ChatListItem]).
 */
private class RestingContainer(
    color: Color,
    shapes: ListItemShapes,
) {
    val modifier: Modifier =
        Modifier.drawBehind { drawOutline(shapes.selectedShape.createOutline(size, layoutDirection, this), color) }
}

/** The archive's unread chats as a count pill in the badge colours, as a chat row's; the description says them. */
@Composable
private fun ArchiveUnreadCount(count: Int) {
    val colors = MaterialTheme.colorScheme.unreadBadgeColors(muted = true)
    Badge(
        containerColor = colors.container,
        contentColor = colors.content,
        modifier = Modifier.clearAndSetSemantics {},
    ) {
        Text(text = unreadCountText(count), style = MaterialTheme.typography.labelMedium)
    }
}

/** "Archived chats" in the muted title colour, whatever the archive's unread count: it names no chat. */
@Composable
private fun ArchiveTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.clearAndSetSemantics {},
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.titleMedium,
    )
}

/** The archived chats' names under the title (the Full style), as a chat's preview line. */
@Composable
private fun ArchiveNames(names: String) {
    Text(
        text = names,
        modifier = Modifier.clearAndSetSemantics {},
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

/**
 * The row's leading symbol: the archive in `onSurfaceVariant` on a 40 dp `surfaceContainerHighest` circle, centred in
 * the width of a chat's avatar, so the row stays as high as a chat's and its title starts where the chats' titles do.
 */
@Composable
private fun ArchiveIcon() {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.width(MaterialTheme.sizes.avatarRow), contentAlignment = Alignment.Center) {
        val tileModifier =
            Modifier
                .size(MaterialTheme.sizes.avatarSmall)
                .background(colors.surfaceContainerHighest, CircleShape)
        Box(tileModifier, contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(UiR.drawable.ic_archive),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

/**
 * An empty list's state, below the archive row while there is one: it stays in reach when every chat is archived.
 * [after] comes below it (the locked chats' row).
 */
@Composable
internal fun ChatListEmptyWithArchive(
    archive: ArchiveEntry?,
    kind: ChatListKind,
    isFolder: Boolean,
    onEvent: (ChatListEvent) -> Unit,
    modifier: Modifier = Modifier,
    after: @Composable () -> Unit = {},
) {
    Column(modifier) {
        archive?.let {
            ArchiveRow(
                entry = it,
                enabled = true,
                onClick = { onEvent(ChatListEvent.OpenArchive) },
                onStyle = { style -> onEvent(ChatListEvent.SetArchiveRowStyle(style)) },
            )
        }
        ChatListEmpty(
            kind = kind,
            isFolder = isFolder,
            onNewChat = { onEvent(ChatListEvent.NewChat) },
            modifier = Modifier.weight(1f),
        )
        after()
    }
}

/** "Rocket Club, Old Team, and Newsletter" in the language's list style, or "14 chats" until any are loaded. */
@Composable
private fun archiveSummary(entry: ArchiveEntry): String {
    val resources = LocalResources.current
    val locale = LocalConfiguration.current.locales[0]
    return remember(entry.titles, entry.chatCount, resources, locale) {
        if (entry.titles.isEmpty()) {
            resources.getQuantityString(R.plurals.chat_list_archive_chat_count, entry.chatCount, entry.chatCount)
        } else {
            ListFormatter.getInstance(locale).format(entry.titles)
        }
    }
}

@PurrsiPreviews
@Composable
private fun ArchiveRowPreview() {
    PurrsiPreview {
        Column {
            ArchiveRow(entry = ChatListPreviewData.archive, enabled = true, onClick = {}, onStyle = {})
            ArchiveRow(entry = ChatListPreviewData.archive.copy(isCompact = true), enabled = true, onClick = {})
        }
    }
}
