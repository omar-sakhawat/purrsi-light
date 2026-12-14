package dev.purrsi.gram.core.testing

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.IncognitoKeyboardRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** [IncognitoKeyboardRepository] in memory, off at first as in the app. */
class FakeIncognitoKeyboardRepository(
    enabled: Boolean = false,
) : IncognitoKeyboardRepository {
    override val enabled = MutableStateFlow(enabled)

    override suspend fun setEnabled(enabled: Boolean): Outcome<Unit> {
        this.enabled.value = enabled
        return Outcome.Success(Unit)
    }
}
