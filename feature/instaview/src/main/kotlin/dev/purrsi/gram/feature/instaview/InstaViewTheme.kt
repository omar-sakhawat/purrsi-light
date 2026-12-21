package dev.purrsi.gram.feature.instaview

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * The InstaView palette (owner decision 2026-12-21, from the owner's own screenshots of the photo-sharing client):
 * black or white pages, its blue for links and follow buttons, its red heart. Both themes show the same layout; the
 * app's own theme picks the one that matches, and the Appearance page switches it like everything else.
 */
@Immutable
data class InstaColors(
    val page: Color,
    val elevated: Color,
    val chip: Color,
    val text: Color,
    val secondary: Color,
    val blue: Color,
    val heart: Color,
    val ring: Color,
    val divider: Color,
)

/** The dark palette, from the owner's screenshots: `#000000` pages, `#A8A8A8` secondary text. */
val InstaDarkColors =
    InstaColors(
        page = Color(0xFF000000),
        elevated = Color(0xFF1C1C1C),
        chip = Color(0xFF262626),
        text = Color(0xFFFFFFFF),
        secondary = Color(0xFFA8A8A8),
        blue = Color(0xFF0095F6),
        heart = Color(0xFFFF3040),
        ring = Color(0xFF4A4A4A),
        divider = Color(0xFF262626),
    )

/** The light palette: `#FFFFFF` pages, `#737373` secondary text. */
val InstaLightColors =
    InstaColors(
        page = Color(0xFFFFFFFF),
        elevated = Color(0xFFEFEFEF),
        chip = Color(0xFFEFEFEF),
        text = Color(0xFF000000),
        secondary = Color(0xFF737373),
        blue = Color(0xFF0095F6),
        heart = Color(0xFFFF3040),
        ring = Color(0xFFDBDBDB),
        divider = Color(0xFFDBDBDB),
    )

/** The [InstaColors] of the enclosing [InstaTheme]. */
val LocalInstaColors = staticCompositionLocalOf { InstaDarkColors }

/**
 * Dresses [content] in the photo-sharing client's palette: dark where the app's theme is dark, light where it is
 * light (`docs/INSTAVIEW.md` §2), so the shell follows the Appearance page like the rest of the app.
 */
@Composable
fun InstaTheme(
    content: @Composable () -> Unit,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    CompositionLocalProvider(
        LocalInstaColors provides if (dark) InstaDarkColors else InstaLightColors,
        LocalContentColor provides if (dark) InstaDarkColors.text else InstaLightColors.text,
        content = content,
    )
}
