package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreMiniAppSettingsRepository
import dev.purrsi.gram.core.domain.repository.MiniAppSettingsRepository

/** The Mini Apps switch, in the settings file. */
@Module
@InstallIn(SingletonComponent::class)
interface MiniAppSettingsModule {
    @Binds
    fun miniAppSettingsRepository(repository: DataStoreMiniAppSettingsRepository): MiniAppSettingsRepository
}
