package dev.purrsi.gram.core.testing

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.ProxyAutoSwitchRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** [ProxyAutoSwitchRepository] in memory, off at first as in the app. */
class FakeProxyAutoSwitchRepository(
    enabled: Boolean = false,
) : ProxyAutoSwitchRepository {
    override val enabled = MutableStateFlow(enabled)

    override suspend fun setEnabled(enabled: Boolean): Outcome<Unit> {
        this.enabled.value = enabled
        return Outcome.Success(Unit)
    }
}
