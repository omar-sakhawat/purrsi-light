package dev.purrsi.gram.feature.chats.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import dev.purrsi.gram.core.domain.model.FileRef
import dev.purrsi.gram.core.ui.component.MediaThumb
import dev.purrsi.gram.core.ui.text.resolve
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chats.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** A row's preview: [styled] for the second line, [text] for the row's description. */
internal class PreviewText(
    val styled: AnnotatedString,
    val text: String,
)

/**
 * The second line of a row: typing in `primary`; "Draft:" in `tertiary` before the draft; the sender in `onSurface`
 * before the message, which is in `error` if it failed to send ([isFailed]); the rest, a secret chat's state too, in
 * the row's `onSurfaceVariant`. On a [highlighted] (selected or open) row's `secondaryContainer` the accents take
 * `onSecondaryContainer`, as `primary`, `tertiary` and `error` fall under 3:1 there (§2.2).
 * Built again only when its texts or colors change.
 */
@Composable
internal fun previewText(
    preview: ChatPreview,
    isFailed: Boolean,
    highlighted: Boolean = false,
): PreviewText {
    val colors = MaterialTheme.colorScheme
    val accent = { color: Color -> if (highlighted) colors.onSecondaryContainer else color }
    val parts =
        when (preview) {
            is ChatPreview.Action -> {
                PreviewParts(text = preview.text.resolve(), textColor = accent(colors.primary))
            }

            is ChatPreview.Draft -> {
                PreviewParts(stringResource(R.string.chat_list_draft), accent(colors.tertiary), preview.text.resolve())
            }

            is ChatPreview.Message -> {
                PreviewParts(
                    label = preview.sender?.let { stringResource(R.string.chat_list_sender, it.resolve()) },
                    labelColor = colors.onSurface,
                    text = preview.text.resolve(),
                    textColor = if (isFailed) accent(colors.error) else Color.Unspecified,
                )
            }

            is ChatPreview.SecretChat -> {
                PreviewParts(text = preview.text.resolve())
            }

            ChatPreview.None -> {
                PreviewParts(text = "")
            }
        }
    return remember(parts) { parts.toPreviewText() }
}

/**
 * This preview after [time] ("9:41 AM · Alice: Hi"), in tabular figures, for rows that show their time on the preview's
 * line ([timeOnPreviewLine]). The description's [PreviewText.text] stays the same: it names the time elsewhere.
 */
internal fun PreviewText.after(time: String): PreviewText {
    val styled =
        buildAnnotatedString {
            withStyle(SpanStyle(fontFeatureSettings = TABULAR_FIGURES)) { append(time) }
            append(TIME_SEPARATOR)
            append(this@after.styled)
        }
    return PreviewText(styled, text)
}

private const val TABULAR_FIGURES = "tnum"
private const val TIME_SEPARATOR = " · "

/** The label ("Draft:", "Alice:") and the text of a preview, each in its color. */
private data class PreviewParts(
    val label: String? = null,
    val labelColor: Color = Color.Unspecified,
    val text: String,
    val textColor: Color = Color.Unspecified,
) {
    fun toPreviewText(): PreviewText {
        val styled =
            buildAnnotatedString {
                if (label != null) {
                    withStyle(SpanStyle(color = labelColor)) { append(label) }
                    append(' ')
                }
                withStyle(SpanStyle(color = textColor)) { append(text) }
            }
        return PreviewText(styled, if (label != null) "$label $text" else text)
    }
}

/**
 * One line, in `bodyMedium`, with the sender inline: Material's two-line list item, 72 dp rows of one height
 * (`docs/DESIGN_SYSTEM.md` §6–7), after the kind of message ([contentIcon], §13.3), and the media it carries as
 * small thumbnails at the line's end (look parity A6–A8). Screen readers get the row's description instead.
 */
@Composable
internal fun ChatPreviewText(
    preview: PreviewText,
    @DrawableRes contentIcon: Int? = null,
    thumbs: ImmutableList<FileRef> = persistentListOf(),
) {
    val text =
        @Composable { modifier: Modifier ->
            Text(
                text = preview.styled,
                modifier = modifier.clearAndSetSemantics {},
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = MaterialTheme.typography.bodyMedium.userContent,
            )
        }
    if (contentIcon == null && thumbs.isEmpty()) {
        text(Modifier)
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (contentIcon != null) {
                InlineIcon(
                    contentIcon,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    MaterialTheme.sizes.inlineIconSmall,
                )
            }
            text(Modifier.weight(1f))
            for (thumb in thumbs) {
                MediaThumb(
                    fileId = thumb.id,
                    decodeSize = MaterialTheme.sizes.previewThumb,
                    modifier = Modifier.size(MaterialTheme.sizes.previewThumb),
                )
            }
        }
    }
}

/**
 * A row's [ChatPreviewText] for [item] (audit MM-05): when the kind of preview changes (typing, a draft, a message, one
 * that failed to send), the new line crossfades into the old one's place on the fast effects spring; a new message of
 * the same kind replaces the text at once. At rest it is the line alone ([AnimatedOnChange]).
 */
@Composable
internal fun RowPreviewText(
    item: ChatListItemModel,
    preview: PreviewText,
) {
    val message = item.preview as? ChatPreview.Message
    val shown = ShownPreview(previewKind(item), preview, message?.contentIcon, message?.thumbs ?: persistentListOf())
    AnimatedOnChange(
        target = shown,
        key = { it.kind },
        animated = { transition ->
            val motion = MaterialTheme.motionScheme
            transition.AnimatedContent(
                transitionSpec = { fadeIn(motion.fastEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
                contentKey = { it.kind },
            ) { ChatPreviewText(it.preview, it.contentIcon, it.thumbs) }
        },
    ) { ChatPreviewText(it.preview, it.contentIcon, it.thumbs) }
}

/** The kinds of preview a row crossfades between ([RowPreviewText]). */
private enum class PreviewKind { Typing, Draft, Message, Failed, Other }

private fun previewKind(item: ChatListItemModel): PreviewKind =
    when (item.preview) {
        is ChatPreview.Action -> {
            PreviewKind.Typing
        }

        is ChatPreview.Draft -> {
            PreviewKind.Draft
        }

        is ChatPreview.Message -> {
            if (item.outgoingStatus == OutgoingStatus.Failed) PreviewKind.Failed else PreviewKind.Message
        }

        else -> {
            PreviewKind.Other
        }
    }

/** What [RowPreviewText] shows: its [preview] line, after the kind of message ([contentIcon]), with its media. */
private class ShownPreview(
    val kind: PreviewKind,
    val preview: PreviewText,
    @DrawableRes val contentIcon: Int?,
    val thumbs: ImmutableList<FileRef>,
)

/** The preview with the time stitched at its end (bidi-isolated) where the row shares its line with the time. */
@Composable
internal fun rememberShownPreview(
    preview: PreviewText,
    time: String,
    timeOnPreviewLine: Boolean,
): PreviewText =
    if (timeOnPreviewLine) {
        remember(preview, time) { preview.after("\u2066" + time + "\u2069") }
    } else {
        preview
    }
