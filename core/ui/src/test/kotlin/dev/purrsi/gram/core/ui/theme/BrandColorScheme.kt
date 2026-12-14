package dev.purrsi.gram.core.ui.theme

import androidx.compose.material3.ColorScheme
import dev.purrsi.gram.core.domain.model.Contrast
import dev.purrsi.gram.core.domain.model.ThemePalette

/** The brand color theme's scheme (`docs/DESIGN_SYSTEM.md` §2.1), which most theme tests check against. */
internal fun brandColorScheme(
    dark: Boolean,
    contrast: Contrast,
): ColorScheme = themeColorScheme(ThemePalette.Purrsi, dark, contrast)
