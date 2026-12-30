package dev.purrsi.gram.feature.chats.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.domain.model.FileRef
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.ui.R
import dev.purrsi.gram.core.ui.component.AvatarShape
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

// What kind of chat and of message a row shows, marked with symbols (docs/DESIGN_SYSTEM.md §13.3).

/**
 * A row's title: [ChatTitle] with the kind of chat before the name (unless Appearance → Chat list → "Chat type icons"
 * is off, [ChatSwipes.chatTypeIcons]) and the mute icon only while nothing is unread.
 */
@Composable
internal fun ChatRowTitle(
    item: ChatListItemModel,
    title: String,
) {
    ChatTitle(
        title = title,
        isSecret = item.isSecret,
        badge = item.badge,
        isMuted = item.isMuted && !item.isUnread,
        isUnread = item.isUnread,
        kindIcon = item.avatarShape.kindIcon().takeIf { LocalChatSwipes.current.chatTypeIcons },
    )
}

/**
 * The symbol of what a chat is, before its name (`docs/DESIGN_SYSTEM.md` §13): people for a group
 * or a forum, a megaphone for a channel; null for people, bots and Saved Messages.
 */
@DrawableRes
internal fun AvatarShape.kindIcon(): Int? =
    when (this) {
        AvatarShape.Group, AvatarShape.RoundedSquare -> R.drawable.ic_group
        AvatarShape.Channel -> R.drawable.ic_campaign
        AvatarShape.Circle, AvatarShape.SavedMessages, AvatarShape.Community -> null
    }

/**
 * What kind of message [content] is, as an outlined symbol shown before the preview
 * (`docs/DESIGN_SYSTEM.md` §13); null for plain texts, service messages and what has no symbol of its own.
 */
@DrawableRes
internal fun contentIcon(content: MessageContent): Int? =
    when (content) {
        is MessageContent.Photo -> R.drawable.ic_image
        is MessageContent.Video, is MessageContent.VideoNote -> R.drawable.ic_videocam
        is MessageContent.Animation -> R.drawable.ic_gif_box
        is MessageContent.VoiceNote -> R.drawable.ic_mic
        is MessageContent.Audio -> R.drawable.ic_music_note
        is MessageContent.Document -> R.drawable.ic_description
        is MessageContent.Location, is MessageContent.Venue -> R.drawable.ic_location_on
        is MessageContent.Poll -> R.drawable.ic_poll_filled
        is MessageContent.PaidMedia -> R.drawable.ic_image
        is MessageContent.Giveaway, is MessageContent.GiveawayWinners -> R.drawable.ic_redeem
        is MessageContent.Checklist -> R.drawable.ic_checklist
        is MessageContent.Text -> if (content.linkPreview != null) R.drawable.ic_link else null
        else -> null
    }

/**
 * The media a message carries, as its preview line's thumbnails (look parity A6–A8, the reference client): a photo's
 * first sizes, a video's, GIF's or video note's own thumbnail; nothing for the kinds that show no picture.
 */
internal fun previewThumbs(content: MessageContent): ImmutableList<FileRef> =
    when (content) {
        is MessageContent.Photo -> {
            content.photo.sizes
                .take(PREVIEW_THUMB_COUNT)
                .map { it.file }
        }

        is MessageContent.Video -> {
            listOfNotNull(content.video.thumbnail?.file)
        }

        is MessageContent.Animation -> {
            listOfNotNull(content.animation.thumbnail?.file)
        }

        is MessageContent.VideoNote -> {
            listOfNotNull(content.videoNote.thumbnail?.file)
        }

        else -> {
            emptyList()
        }
    }.toImmutableList()

/** How many thumbnails a preview line shows at most ([previewThumbs]). */
private const val PREVIEW_THUMB_COUNT = 2
