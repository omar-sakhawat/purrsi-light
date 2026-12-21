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

internal fun MessageContent.thumbFileId(): Int? =
    when (this) {
        is MessageContent.Photo -> {
            photo.sizes
                .lastOrNull()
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
