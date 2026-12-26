package dev.purrsi.gram.feature.settings.ui

import dev.purrsi.gram.core.domain.model.AppIcon

/** The current launcher icon and how the Appearance page changes it. */
internal class AppIconSelection(
    val current: AppIcon = AppIcon.Default,
    val onChoose: (AppIcon) -> Unit = {},
)
