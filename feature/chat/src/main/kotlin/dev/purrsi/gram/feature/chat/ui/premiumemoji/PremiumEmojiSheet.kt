package dev.purrsi.gram.feature.chat.ui.premiumemoji

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import dev.purrsi.gram.core.ui.component.PurrsiBottomSheet
import dev.purrsi.gram.core.ui.sticker.CustomEmojiImage
import dev.purrsi.gram.core.ui.sticker.LocalCustomEmoji
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R
import dev.purrsi.gram.feature.chat.ui.PremiumEmojiEvent
import dev.purrsi.gram.feature.chat.ui.copyPlainText
import dev.purrsi.gram.feature.chat.ui.rememberUriOpener
import dev.purrsi.gram.core.ui.R as UiR

/** The Telegram bot that builds premium-emoji posts for everyone, its own owner having Premium (Bot API 9.4). */
private const val POST_BOT_URL = "https://t.me/PostBot"

/**
 * The free premium-emoji sheet (the owner's 2026-12-23 decision): a `ModalBottomSheet` that opens expanded, at most
 * `contentMaxWidth` — the sparkle beside «Premium emoji, free», the honest note that Telegram lets no free account send
 * premium emoji itself, a gallery of real animated premium emoji (anyone may view them) whose taps add their plain
 * emoji to the text below, the text field, three honest steps through the established @PostBot (whose owner has
 * Premium, so its posts carry real premium emoji, free for whoever uses it), «Copy text» and «Open @PostBot» — which
 * really opens the bot's chat in the app, the text already on the clipboard — and that the bot is someone else's and
 * sees only what the user sends it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PremiumEmojiSheet(onEvent: (PremiumEmojiEvent) -> Unit) {
    PurrsiBottomSheet(
        onDismissRequest = { onEvent(PremiumEmojiEvent.Dismiss) },
        sheetState =
            rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
    ) {
        PremiumEmojiSheetContent()
    }
}

/** The sheet's content, apart from its window for previews and tests. */
@Composable
internal fun PremiumEmojiSheetContent() {
    val text = rememberSaveable(saver = TextFieldState.Saver) { TextFieldState() }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.spacing.large)
                    .padding(bottom = MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            PremiumEmojiHeader()
            PremiumEmojiGallery { emoji -> text.edit { append(emoji) } }
            TextField(
                state = text,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.premium_emoji_text_label)) },
            )
            Text(
                text = stringResource(R.string.premium_emoji_guide),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PremiumEmojiButtons(text)
            Text(
                text = stringResource(R.string.premium_emoji_safety),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The sparkle, the title, and the honest note. */
@Composable
private fun PremiumEmojiHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(UiR.drawable.ic_auto_awesome),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.premium_emoji_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
        }
        Text(
            text = stringResource(R.string.premium_emoji_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The gallery: every option a round button showing the real premium emoji, its plain emoji until it loads. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PremiumEmojiGallery(onPick: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        PREMIUM_EMOJI_GALLERY.forEach { option -> PremiumEmojiCell(option, onPick) }
    }
}

/** One gallery cell: the premium emoji's animation, or its plain emoji before it loads. */
@Composable
private fun PremiumEmojiCell(
    option: PremiumEmojiOption,
    onPick: (String) -> Unit,
) {
    val renderer = LocalCustomEmoji.current
    val color = MaterialTheme.colorScheme.onSurface
    val tint = remember(color) { ColorProducer { color } }
    Box(
        Modifier
            .size(MaterialTheme.sizes.panelEmoji)
            .clip(CircleShape)
            .clickable(role = Role.Button) { onPick(option.emoji) }
            .semantics { text = AnnotatedString(option.emoji) },
        contentAlignment = Alignment.Center,
    ) {
        if (renderer == null) {
            Text(text = option.emoji, style = MaterialTheme.typography.titleLarge)
        } else {
            CustomEmojiImage(renderer, option.customEmojiId, tint, Modifier.size(MaterialTheme.sizes.panelEmoji))
        }
    }
}

/** «Copy text», and «Open @PostBot» which copies the text and really opens the bot's chat in the app. */
@Composable
private fun PremiumEmojiButtons(text: TextFieldState) {
    val context = LocalContext.current
    val uriOpener = rememberUriOpener()
    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        TextButton(onClick = { context.copyPlainText(text.text.toString()) }) {
            Text(stringResource(R.string.premium_emoji_copy))
        }
        Button(
            onClick = {
                context.copyPlainText(text.text.toString())
                val _ = uriOpener(POST_BOT_URL)
            },
        ) {
            Text(stringResource(R.string.premium_emoji_open_bot))
        }
    }
}
