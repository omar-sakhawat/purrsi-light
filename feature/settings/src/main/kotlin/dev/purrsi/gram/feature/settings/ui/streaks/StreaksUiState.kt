package dev.purrsi.gram.feature.settings.ui.streaks

import dev.purrsi.gram.core.common.result.DomainError
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** What the device-local chat streaks page shows. */
data class StreaksUiState(
    val rows: ImmutableList<StreakRow> = persistentListOf(),
    val isLoading: Boolean = true,
    val isClearDialogOpen: Boolean = false,
    val isClearing: Boolean = false,
)

/** One visible, non-secret, unlocked chat streak. */
data class StreakRow(
    val chatId: Long,
    val title: String,
    val days: Int,
    val isActiveToday: Boolean,
) {
    override fun toString() = "StreakRow(chatId=$chatId, days=$days, isActiveToday=$isActiveToday, …)"
}

sealed interface StreaksEvent {
    data object Clear : StreaksEvent

    data object DismissClear : StreaksEvent

    data object ConfirmClear : StreaksEvent
}

sealed interface StreaksEffect {
    data object WasCleared : StreaksEffect

    data class ShowError(
        val error: DomainError,
    ) : StreaksEffect
}
