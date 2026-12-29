package dev.purrsi.gram.feature.settings.ui

import dev.purrsi.gram.core.domain.model.Contrast

/** Device-provided appearance values and launcher-icon selection used by [AppearanceContent]. */
internal class AppearanceContentEnvironment(
    val wallpaperSchemes: WallpaperSchemes?,
    val systemContrast: Contrast?,
    val appIcon: AppIconSelection,
)
