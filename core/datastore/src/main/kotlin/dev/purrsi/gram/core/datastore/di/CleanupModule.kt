package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreCleanupSettingsRepository
import dev.purrsi.gram.core.domain.repository.CleanupSettingsRepository

/** Cleanup suggestions' settings, in the settings file. */
@Module
@InstallIn(SingletonComponent::class)
interface CleanupModule {
    @Binds
    fun cleanupSettingsRepository(repository: DataStoreCleanupSettingsRepository): CleanupSettingsRepository
}
