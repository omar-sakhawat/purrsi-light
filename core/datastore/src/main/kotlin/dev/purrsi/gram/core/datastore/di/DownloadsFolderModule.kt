package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreDownloadsFolderSettingsRepository
import dev.purrsi.gram.core.domain.repository.DownloadsFolderSettingsRepository

/** The folder chosen for "Save to Downloads", in the settings file. */
@Module
@InstallIn(SingletonComponent::class)
interface DownloadsFolderModule {
    @Binds
    fun downloadsFolderSettingsRepository(
        repository: DataStoreDownloadsFolderSettingsRepository,
    ): DownloadsFolderSettingsRepository
}
