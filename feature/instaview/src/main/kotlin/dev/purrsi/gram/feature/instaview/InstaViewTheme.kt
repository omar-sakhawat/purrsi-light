package dev.purrsi.gram.feature.instaview

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.luminance
import dev.purrsi.gram.core.ui.theme.InstaDarkColors
import dev.purrsi.gram.core.ui.theme.InstaLightColors
import dev.purrsi.gram.core.ui.theme.LocalInstaColors

/**
 * Dresses [content] in the photo-sharing client's palette (`docs/INSTAVIEW.md` §2): dark where the app's theme is
 * dark, light where it is light, so the shell follows the Appearance page like the rest of the app. The palette and
 * the shell's measures are design tokens with the app's own (`core/ui/theme/InstaTokens.kt`).
 */
@Composable
fun InstaTheme(
    content: @Composable () -> Unit,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < LuminanceMidpoint || isSystemInDarkTheme()
    val colors = if (dark) InstaDarkColors else InstaLightColors
    CompositionLocalProvider(
        LocalInstaColors provides colors,
        LocalContentColor provides colors.text,
        content = content,
    )
}

/** Below this background luminance the shell wears its dark palette ([InstaTheme]). */
private const val LuminanceMidpoint = 0.5f
