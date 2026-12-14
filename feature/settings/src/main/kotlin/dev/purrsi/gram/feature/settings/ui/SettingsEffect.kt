package dev.purrsi.gram.feature.settings.ui

import dev.purrsi.gram.core.common.result.DomainError

/** One-off side effects of [SettingsViewModel], handled once by [SettingsRoute]. */
sealed interface SettingsEffect {
    /** A failed request, shown in a snackbar (errors are never dialogs). */
    data class ShowError(
        val error: DomainError,
    ) : SettingsEffect
}
