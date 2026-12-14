package dev.purrsi.gram.core.tdlib.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.tdlib.AccountSlot
import dev.purrsi.gram.core.tdlib.AndroidTdlibParametersProvider
import dev.purrsi.gram.core.tdlib.DatabaseKeyProvider
import dev.purrsi.gram.core.tdlib.DefaultTdlibClient
import dev.purrsi.gram.core.tdlib.KeystoreDatabaseKeyProvider
import dev.purrsi.gram.core.tdlib.TdlibClient
import dev.purrsi.gram.core.tdlib.TdlibParametersProvider

/** Needs a `TdlibConfig` and the `@Dispatcher` bindings, which `:app` provides. */
@Module
@InstallIn(SingletonComponent::class)
interface TdlibModule {
    @Binds
    fun tdlibClient(client: DefaultTdlibClient): TdlibClient

    @Binds
    fun parametersProvider(provider: AndroidTdlibParametersProvider): TdlibParametersProvider

    @Binds
    fun databaseKeyProvider(provider: KeystoreDatabaseKeyProvider): DatabaseKeyProvider

    companion object {
        /** One account until the account component (`docs/adr/0031-multiple-accounts.md`, stage 2) provides its own. */
        @Provides
        fun accountSlot(): AccountSlot = AccountSlot.First
    }
}
