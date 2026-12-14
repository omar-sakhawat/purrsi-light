package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.purrsi.gram.core.ui.illustration.Illustration
import dev.purrsi.gram.core.ui.illustration.IllustrationScene
import dev.purrsi.gram.core.ui.illustration.Illustrations
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

/**
 * A feature page's explainer (`docs/adr/0046-illustrations.md` point 8): its 120 × 120 [scene], first on the page and
 * centred above its first group. It shows each time the page opens. It is decorative, like every illustration, and
 * cannot be dismissed: the page's groups and footers carry its meaning.
 */
@Composable
internal fun SettingsExplainer(
    scene: IllustrationScene,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Illustration(scene) }
}

@PurrsiPreviews
@Composable
private fun SettingsExplainerPreview() {
    PurrsiPreview { SettingsExplainer(Illustrations.s42) }
}
