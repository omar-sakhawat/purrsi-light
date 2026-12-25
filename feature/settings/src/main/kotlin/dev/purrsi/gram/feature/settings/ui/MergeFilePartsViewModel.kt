package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.MergeFilePartsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The merge operation, on the repository's IO dispatcher; the page only shows its state. */
@HiltViewModel
class MergeFilePartsViewModel
    @Inject
    constructor(
        private val repository: MergeFilePartsRepository,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(MergeFilePartsUiState())
        val state: StateFlow<MergeFilePartsUiState> = mutableState.asStateFlow()

        fun onEvent(event: MergeFilePartsEvent) {
            when (event) {
                is MergeFilePartsEvent.PartsPicked -> {
                    // A late picker result must not replace the selection of a merge already in progress.
                    if (!state.value.merging) {
                        mutableState.value = MergeFilePartsUiState(partUris = event.uris)
                    }
                }

                MergeFilePartsEvent.Merge -> {
                    merge()
                }
            }
        }

        private fun merge() {
            val uris = state.value.partUris
            if (uris.isEmpty() || state.value.merging) return
            mutableState.value = state.value.copy(merging = true, error = null, mergedPath = null)
            viewModelScope.launch {
                when (val result = repository.merge(uris)) {
                    is Outcome.Success -> {
                        mutableState.value = state.value.copy(merging = false, mergedPath = result.value)
                    }

                    is Outcome.Failure -> {
                        mutableState.value = state.value.copy(merging = false, error = result.error)
                    }
                }
            }
        }
    }
