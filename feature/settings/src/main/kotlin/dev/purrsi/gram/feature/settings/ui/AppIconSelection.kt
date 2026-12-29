package dev.purrsi.gram.feature.settings.ui

import dev.purrsi.gram.core.domain.model.AppIcon

/** The current launcher icon and the action used by the stateless Appearance screen to choose another one. */
internal class AppIconSelection(
    val current: AppIcon = AppIcon.Default,
    val onChoose: (AppIcon) -> Unit = {},
)
