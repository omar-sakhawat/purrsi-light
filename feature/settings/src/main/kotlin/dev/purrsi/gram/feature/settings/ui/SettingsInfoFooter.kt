package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The explanation at the bottom of a page with a master switch (`docs/DESIGN_SYSTEM.md` §13.10 "Pages with a master
 * switch", owner decision 2026-11-19): Material Symbols' `info` in `onSurfaceVariant`, decorative, above [text] in
 * `bodyMedium` `onSurfaceVariant`, inset as the groups' footers are.
 */
@Composable
internal fun SettingsInfoFooter(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        Icon(painterResource(UiR.drawable.ic_info), contentDescription = null, tint = colors.onSurfaceVariant)
        Text(text, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@PurrsiPreviews
@Composable
private fun SettingsInfoFooterPreview() {
    PurrsiPreview {
        SettingsInfoFooter(
            "Raise the phone to your ear while a voice message plays to hear it through the earpiece.",
            Modifier.padding(MaterialTheme.spacing.large),
        )
    }
}
