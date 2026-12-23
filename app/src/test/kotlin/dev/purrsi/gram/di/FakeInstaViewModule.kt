package dev.purrsi.gram.di

import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.datastore.di.InstaViewModule
import dev.purrsi.gram.core.domain.repository.InstaViewRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/**
 * The app's Hilt tests drive the messenger shell (a fresh install shows InstaView by default, which its own suite
 * covers): this swaps the shell's setting for one that opens the messenger, without touching production code.
 */
class FakeInstaViewRepository
    @Inject
    constructor() : InstaViewRepository {
        override val enabled: Flow<Boolean> = flowOf(false)

        override suspend fun setEnabled(enabled: Boolean): Outcome<Unit> = Outcome.Success(Unit)
    }

/** [InstaViewModule] replaced for the app's tests: see [FakeInstaViewRepository]. */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [InstaViewModule::class],
)
abstract class FakeInstaViewModule {
    @Binds
    abstract fun instaViewRepository(repository: FakeInstaViewRepository): InstaViewRepository
}
