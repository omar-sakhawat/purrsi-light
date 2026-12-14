package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.domain.model.PowerSaving
import dev.purrsi.gram.core.domain.repository.BatterySaverRepository
import dev.purrsi.gram.core.domain.repository.PowerSavingPolicy
import dev.purrsi.gram.core.domain.repository.PowerSavingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** [PowerSavingPolicy] from the settings and Battery Saver (`PowerSavingSettings.inEffect`). */
class DefaultPowerSavingPolicy
    @Inject
    constructor(
        settingsRepository: PowerSavingRepository,
        batterySaver: BatterySaverRepository,
    ) : PowerSavingPolicy {
        override val inEffect: Flow<PowerSaving> =
            combine(settingsRepository.settings, batterySaver.isOn) { settings, on -> settings.inEffect(on) }
                .distinctUntilChanged()
    }
