package dev.purrsi.gram.core.testing

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.PowerSaving
import dev.purrsi.gram.core.domain.model.PowerSavingMode
import dev.purrsi.gram.core.domain.model.PowerSavingPart
import dev.purrsi.gram.core.domain.model.PowerSavingSettings
import dev.purrsi.gram.core.domain.repository.BatterySaverRepository
import dev.purrsi.gram.core.domain.repository.PowerSavingPolicy
import dev.purrsi.gram.core.domain.repository.PowerSavingRepository
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** [PowerSavingRepository] in memory, starting at [initial]; [failure] makes the setters fail. */
class FakePowerSavingRepository(
    initial: PowerSavingSettings = PowerSavingSettings(),
) : PowerSavingRepository {
    /** The saved settings; tests may set them. */
    val saved = MutableStateFlow(initial)

    /** What the setters fail with; null saves. */
    var failure: DomainError? = null

    override val settings: Flow<PowerSavingSettings> = saved

    override suspend fun setMode(mode: PowerSavingMode): Outcome<Unit> = save { it.copy(mode = mode) }

    override suspend fun setPart(
        part: PowerSavingPart,
        off: Boolean,
    ): Outcome<Unit> = save { it.copy(parts = (if (off) it.parts + part else it.parts - part).toImmutableSet()) }

    private fun save(change: (PowerSavingSettings) -> PowerSavingSettings): Outcome<Unit> {
        failure?.let { return Outcome.Failure(it) }
        saved.value = change(saved.value)
        return Outcome.Success(Unit)
    }
}

/** [BatterySaverRepository] whose state tests set. */
class FakeBatterySaverRepository(
    on: Boolean = false,
) : BatterySaverRepository {
    override val isOn = MutableStateFlow(on)
}

/** [PowerSavingPolicy] whose parts in effect tests set; off at first. */
class FakePowerSavingPolicy(
    initial: PowerSaving = PowerSaving.None,
) : PowerSavingPolicy {
    override val inEffect = MutableStateFlow(initial)
}
