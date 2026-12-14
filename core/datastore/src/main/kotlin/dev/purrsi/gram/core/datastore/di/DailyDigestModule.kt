package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreDailyDigestSettingsRepository
import dev.purrsi.gram.core.domain.repository.DailyDigestSettingsRepository

/** The Daily digest's settings, in the settings file. */
@Module
@InstallIn(SingletonComponent::class)
interface DailyDigestModule {
    @Binds
    fun dailyDigestSettingsRepository(repository: DataStoreDailyDigestSettingsRepository): DailyDigestSettingsRepository
}
