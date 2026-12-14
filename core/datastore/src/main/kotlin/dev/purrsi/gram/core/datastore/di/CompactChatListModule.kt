package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreCompactChatListRepository
import dev.purrsi.gram.core.domain.repository.CompactChatListRepository

/** Whether the chat list shows compact rows, in the settings file. */
@Module
@InstallIn(SingletonComponent::class)
interface CompactChatListModule {
    @Binds
    fun compactChatListRepository(repository: DataStoreCompactChatListRepository): CompactChatListRepository
}
