package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreTypingStatusRepository
import dev.purrsi.gram.core.domain.repository.TypingStatusRepository

/** Whether conversations tell the chat what the user is doing ("Send typing status"), in the settings file. */
@Module
@InstallIn(SingletonComponent::class)
interface TypingStatusModule {
    @Binds
    fun typingStatusRepository(repository: DataStoreTypingStatusRepository): TypingStatusRepository
}
