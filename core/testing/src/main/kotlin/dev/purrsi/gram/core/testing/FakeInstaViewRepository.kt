package dev.purrsi.gram.core.testing

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.InstaViewRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** [InstaViewRepository] in memory; the shell is off at first, and saving fails with [failure] while set. */
class FakeInstaViewRepository(
    enabled: Boolean = false,
) : InstaViewRepository {
    override val enabled = MutableStateFlow(enabled)

    var failure: DomainError? = null

    override suspend fun setEnabled(enabled: Boolean): Outcome<Unit> {
        failure?.let { return Outcome.Failure(it) }
        this.enabled.value = enabled
        return Outcome.Success(Unit)
    }
}
