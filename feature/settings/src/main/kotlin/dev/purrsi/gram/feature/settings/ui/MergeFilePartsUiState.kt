package dev.purrsi.gram.feature.settings.ui

import dev.purrsi.gram.core.common.result.DomainError

/** The parts and the result of one merge on the «Merge file parts» page. */
data class MergeFilePartsUiState(
    val partUris: List<String> = emptyList(),
    val merging: Boolean = false,
    val mergedPath: String? = null,
    val error: DomainError? = null,
)
