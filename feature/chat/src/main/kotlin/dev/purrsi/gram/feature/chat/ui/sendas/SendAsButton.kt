package dev.purrsi.gram.feature.chat.ui.sendas

import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.text.UiText
import dev.purrsi.gram.core.ui.text.resolve
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.feature.chat.R

/**
 * The send-as button at the start of the composer, before the attach button (`REQUIREMENTS.md` FR-C5,
 * `docs/DESIGN_SYSTEM.md` §6 "Composer"): the avatar of who new messages go out as ([choice]), small
 * (`sizes.avatarExtraSmall`) in a small icon button (the default `IconButtonDefaults.smallContainerSize`) whose state
 * layer morphs in the Expressive shapes while pressed, with a 48 dp touch target, centred on a one-line text field. It
 * opens the send-as picker ([onClick]). Screen readers hear who the user sends as ("Send as …"), as a button.
 */
@Composable
internal fun SendAsButton(
    choice: SendAsChoice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = choice.name.resolve()
    val description = stringResource(R.string.send_as_button, name)
    IconButton(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = description },
        shapes = IconButtonDefaults.shapes(),
    ) {
        Avatar(
            photo = choice.photo,
            name = name,
            id = choice.id,
            size = MaterialTheme.sizes.avatarExtraSmall,
        )
    }
}

@PurrsiPreviews
@Composable
private fun SendAsButtonPreview() {
    PurrsiPreview {
        SendAsButton(SendAsChoice(id = -200, name = UiText.Plain("Purrsi News"), photo = null), onClick = {})
    }
}
