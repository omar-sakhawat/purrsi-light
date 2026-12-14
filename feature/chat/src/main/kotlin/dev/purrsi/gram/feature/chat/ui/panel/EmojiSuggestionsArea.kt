package dev.purrsi.gram.feature.chat.ui.panel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import dev.purrsi.gram.core.domain.model.EmojiKeyword
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R
import dev.purrsi.gram.feature.chat.ui.preview.PanelPreviewData
import kotlinx.collections.immutable.ImmutableList

/**
 * The emoji suggested for the word typed after a ":" ([EmojiSuggestionState]), above the composer as the sticker
 * suggestions show ([StickerSuggestionsArea]): a row of the panel's emoji cells ([EmojiCell], `sizes.panelEmoji`) on
 * `surfaceContainer` with `large` corners, inset `spacing.small`, scrolling sideways, growing in and shrinking away on
 * the motion scheme's springs. A tap puts the emoji in place of the ":" word ([onPick]). Screen readers hear a pane,
 * "Emoji suggestions", and each emoji's name. Nothing while [enabled] is false (recording).
 */
@Composable
internal fun EmojiSuggestionsArea(
    emoji: ImmutableList<EmojiKeyword>,
    onPick: (EmojiKeyword) -> Unit,
    enabled: Boolean,
) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = enabled && emoji.isNotEmpty(),
        enter =
            expandVertically(motion.defaultSpatialSpec(), expandFrom = Alignment.Bottom) +
                fadeIn(motion.defaultEffectsSpec()),
        exit =
            shrinkVertically(motion.fastSpatialSpec(), shrinkTowards = Alignment.Bottom) +
                fadeOut(motion.fastEffectsSpec()),
    ) {
        val title = stringResource(R.string.panel_emoji_suggestions)
        val cell = MaterialTheme.sizes.panelEmoji
        val style = emojiTextStyle(cell)
        val layouts = rememberTextMeasurer(cacheSize = MAX_EMOJI_SUGGESTIONS)
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.small)
                    .padding(top = MaterialTheme.spacing.small)
                    .semantics { paneTitle = title },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            LazyRow(
                contentPadding = PaddingValues(MaterialTheme.spacing.extraSmall),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
            ) {
                items(emoji, key = { it.emoji }, contentType = { EMOJI }) { found ->
                    EmojiCell(found.emoji, style, layouts, Modifier.size(cell)) { onPick(found) }
                }
            }
        }
    }
}

@PurrsiPreviews
@Composable
private fun EmojiSuggestionsAreaPreview() {
    PurrsiPreview {
        EmojiSuggestionsArea(PanelPreviewData.emojiSuggestions, onPick = {}, enabled = true)
    }
}
