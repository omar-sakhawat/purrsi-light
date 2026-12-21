package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreInstaViewRepository
import dev.purrsi.gram.core.domain.repository.InstaViewRepository

/** The shell's own settings file ([DataStoreModule]): whether the InstaView shell shows. */
@Module
@InstallIn(SingletonComponent::class)
interface InstaViewModule {
    @Binds
    fun instaViewRepository(repository: DataStoreInstaViewRepository): InstaViewRepository
}
