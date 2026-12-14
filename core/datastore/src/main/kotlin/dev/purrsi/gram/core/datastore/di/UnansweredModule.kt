package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreUnansweredSettingsRepository
import dev.purrsi.gram.core.domain.repository.UnansweredSettingsRepository

/** Unanswered's settings, in the settings file. */
@Module
@InstallIn(SingletonComponent::class)
interface UnansweredModule {
    @Binds
    fun unansweredSettingsRepository(repository: DataStoreUnansweredSettingsRepository): UnansweredSettingsRepository
}
