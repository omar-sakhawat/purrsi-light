package dev.purrsi.gram.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.data.usecase.DefaultPrefetchChatHistory
import dev.purrsi.gram.core.domain.usecase.PrefetchChatHistory

/** The use cases of `core:domain` that act on the active account's repositories. */
@Module
@InstallIn(SingletonComponent::class)
interface UseCaseModule {
    /** A tap on a chat reads its messages ahead of the conversation (`docs/audit/smoothness-audit-2026-12.md`, F1). */
    @Binds
    fun prefetchChatHistory(prefetch: DefaultPrefetchChatHistory): PrefetchChatHistory
}
