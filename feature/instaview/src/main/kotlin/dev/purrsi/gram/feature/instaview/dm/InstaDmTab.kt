package dev.purrsi.gram.feature.instaview.dm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaCameraIcon
import dev.purrsi.gram.feature.instaview.icon.InstaChevronIcon
import dev.purrsi.gram.feature.instaview.icon.InstaPencilIcon
import dev.purrsi.gram.feature.instaview.icon.InstaSearchIcon
import dev.purrsi.gram.feature.instaview.instaRowTitle
import dev.purrsi.gram.feature.instaview.stripAutoSignature
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The InstaView messages tab (`docs/INSTAVIEW.md` §3, from the owner's screenshots): the photo-sharing client's
 * inbox over the real chat list — the search pill, the Primary/General/Requests tabs, the message-requests row, the
 * rows (avatar, name, preview, time, the blue unread dot) and the suggestions. A row opens the real conversation.
 */
@Composable
internal fun InstaDmTab(
    onOpenChat: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InstaDmViewModel = hiltViewModel(),
) {
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val myUserId by viewModel.myUserId.collectAsStateWithLifecycle()
    val selfName by viewModel.selfName.collectAsStateWithLifecycle()
    val username by viewModel.username.collectAsStateWithLifecycle()
    val colors = LocalInstaColors.current
    LazyColumn(modifier = modifier.fillMaxSize().background(colors.page)) {
        item(key = "header") { InstaInboxHeader(username = username) }
        item(key = "search") { InstaSearchPill() }
        item(key = "tabs") { InstaInboxTabs() }
        item(key = "requests") { InstaRequestsRow() }
        items(chats, key = { it.id }) { chat ->
            InstaChatRow(chat = chat, myUserId = myUserId, selfName = selfName, onClick = { onOpenChat(chat.id) })
        }
    }
}

/**
 * The inbox's header: the account's username and its chevron at the start (right), the camera and the new-message
 * marks at the end (left), as the owner's screenshots have them (docs/INSTAVIEW.md §3).
 */
@Composable
private fun InstaInboxHeader(username: String) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InstaChevronIcon(color = colors.text)
        Spacer(Modifier.width(dim.small))
        Text(
            username.ifBlank { "PurrsiGram" },
            color = colors.text,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.weight(1f))
        InstaCameraIcon(color = colors.text)
        Spacer(Modifier.width(dim.large))
        InstaPencilIcon(color = colors.text)
    }
}

/** The search pill: the magnifier at its start (the right, in RTL), like the reference client. */
@Composable
private fun InstaSearchPill() {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier =
            Modifier
                .padding(horizontal = dim.large, vertical = dim.smallPlus)
                .fillMaxWidth()
                .height(dim.searchPill)
                .clip(MaterialTheme.shapes.large)
                .background(colors.chip)
                .padding(horizontal = dim.large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dim.smallPlus),
    ) {
        InstaSearchIcon(color = colors.secondary, modifier = Modifier.size(dim.largePlus))
        Text(
            stringResource(R.string.insta_search),
            color = colors.secondary,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/** The Primary/General/Requests tabs, first at the start (the right, in RTL), Primary picked. */
@Composable
private fun InstaInboxTabs() {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.xSmall),
        horizontalArrangement = Arrangement.spacedBy(dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.insta_primary),
            color = colors.page,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(colors.text)
                    .padding(horizontal = dim.badge, vertical = dim.smallPlus),
        )
        Text(
            stringResource(R.string.insta_general),
            color = colors.secondary,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            stringResource(R.string.insta_requests),
            color = colors.secondary,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

/** The message-requests row above the chats, like the reference client's inbox. */
@Composable
private fun InstaRequestsRow() {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.mediumPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(dim.badge).clip(CircleShape).background(colors.secondary.copy(alpha = ALPHA_HALF)))
        Spacer(Modifier.width(dim.mediumPlus))
        Column {
            Text(
                stringResource(R.string.insta_requests),
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(R.string.insta_requests_count),
                color = colors.secondary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * One chat row: the avatar and texts at the start (the right in RTL), the time and the unread dot at its end, as the
 * owner's screenshots have them.
 */
@Composable
private fun InstaChatRow(
    chat: Chat,
    myUserId: Long?,
    selfName: String,
    onClick: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(photo = chat.photo, name = chat.instaRowTitle(myUserId, selfName), id = chat.id, size = dim.rowAvatar)
        Spacer(Modifier.width(dim.mediumPlus))
        Column(Modifier.weight(1f)) {
            Text(
                chat.instaRowTitle(myUserId, selfName),
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                previewOf(chat),
                color = if (chat.unreadCount > 0) colors.text else colors.secondary,
                fontWeight = if (chat.unreadCount > 0) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(dim.smallPlus))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                chat.lastMessage?.let { "\u2066" + InstaTime.format(it.date) + "\u2069" } ?: "",
                color = colors.secondary,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(dim.xSmall))
            if (chat.unreadCount > 0) {
                Box(Modifier.size(dim.medium).clip(CircleShape).background(colors.blue))
            }
        }
    }
}

/** The row's preview line: the message's text, or what it carries (docs/INSTAVIEW.md §3). */
@Composable
private fun previewOf(chat: Chat): String {
    val content = chat.lastMessage?.content ?: return ""
    val signed = chat.lastMessage?.isOutgoing == true
    val own = if (signed) stringResource(R.string.insta_you_prefix).trim() else ""
    val body =
        when (content) {
            is MessageContent.Text -> if (signed) content.text.text.stripAutoSignature() else content.text.text
            is MessageContent.Photo -> stringResource(R.string.insta_photo)
            is MessageContent.Video -> stringResource(R.string.insta_video)
            is MessageContent.Animation -> stringResource(R.string.insta_animation)
            is MessageContent.Sticker -> stringResource(R.string.insta_sticker)
            is MessageContent.VoiceNote -> stringResource(R.string.insta_voice)
            is MessageContent.VideoNote -> stringResource(R.string.insta_video_note)
            is MessageContent.Audio -> stringResource(R.string.insta_audio)
            else -> stringResource(R.string.insta_document)
        }
    return listOf(own, body).filter { it.isNotBlank() }.joinToString(" ")
}

/** The rows' times in English, "2:04 PM" (owner decision 2026-12-19), day and month where the day is not today. */
internal object InstaTime {
    private val clock =
        DateTimeFormatter
            .ofPattern("h:mm a", Locale.ENGLISH)
            .withZone(ZoneId.systemDefault())

    fun format(epochSeconds: Long): String = clock.format(Instant.ofEpochSecond(epochSeconds))
}

/** Half a placeholder fill ([InstaRequestsRow]). */
private const val ALPHA_HALF = 0.5f
