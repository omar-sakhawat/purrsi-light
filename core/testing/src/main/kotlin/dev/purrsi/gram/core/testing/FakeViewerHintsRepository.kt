package dev.purrsi.gram.core.testing

import dev.purrsi.gram.core.domain.repository.ViewerHintsRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** A [ViewerHintsRepository] in memory. */
class FakeViewerHintsRepository(
    shown: Boolean = false,
) : ViewerHintsRepository {
    override val controlsHintShown = MutableStateFlow(shown)

    override suspend fun setControlsHintShown() {
        controlsHintShown.value = true
    }
}
