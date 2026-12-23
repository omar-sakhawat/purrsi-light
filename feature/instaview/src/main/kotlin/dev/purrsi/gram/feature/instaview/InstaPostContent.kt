package dev.purrsi.gram.feature.instaview

import dev.purrsi.gram.core.domain.model.MessageContent

/** The post-shaped parts of a message: caption, size ratio and thumbnail (docs/INSTAVIEW.md §4/§5). */

internal fun MessageContent.captionText(): String =
    when (this) {
        is MessageContent.Text -> text.text
        is MessageContent.Photo -> caption.text
        is MessageContent.Video -> caption.text
        else -> ""
    }

internal fun MessageContent.photoRatio(): Float? =
    when (this) {
        is MessageContent.Photo -> photo.sizes.lastOrNull()?.let { it.width.toFloat() / it.height }
        is MessageContent.Video -> video.thumbnail?.let { it.width.toFloat() / it.height }
        else -> null
    }

internal fun MessageContent.thumbFileId(wantedWidth: Int = 1_280): Int? =
    when (this) {
        is MessageContent.Photo -> {
            photo.sizes
                .pickFor(wantedWidth)
                ?.file
                ?.id
        }

        is MessageContent.Video -> {
            video.thumbnail?.file?.id
        }

        is MessageContent.Animation -> {
            animation.thumbnail?.file?.id
        }

        else -> {
            null
        }
    }

/** The photo's tiny inline bytes for the blur-up while its file arrives; null where the photo has none. */
internal fun MessageContent.thumbMinithumbnail(): dev.purrsi.gram.core.domain.model.Minithumbnail? =
    when (this) {
        is MessageContent.Photo -> photo.minithumbnail
        is MessageContent.Video -> video.minithumbnail
        is MessageContent.Animation -> animation.minithumbnail
        else -> null
    }

/**
 * The size closest to [wantedWidth]: the smallest one at least as wide, else the widest there is. The feed shows a
 * card-sized file instead of the camera's original (the owner's speed ask 2026-12-23) — Instagram does the same.
 */
internal fun List<dev.purrsi.gram.core.domain.model.PhotoSize>.pickFor(
    wantedWidth: Int,
): dev.purrsi.gram.core.domain.model.PhotoSize? =
    filter { it.width >= wantedWidth }
        .minByOrNull { it.width }
        ?: maxByOrNull { it.width }
