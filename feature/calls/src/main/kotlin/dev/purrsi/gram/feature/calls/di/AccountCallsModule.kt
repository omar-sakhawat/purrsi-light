package dev.purrsi.gram.feature.calls.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.domain.repository.CallRepository
import dev.purrsi.gram.feature.calls.AccountCallUsers
import dev.purrsi.gram.feature.calls.AllAccounts
import dev.purrsi.gram.feature.calls.AllAccountsCallRepository
import dev.purrsi.gram.feature.calls.CallUsers

/** The calls of every account (`docs/adr/0031-multiple-accounts.md`): their repository and their people. */
@Module
@InstallIn(SingletonComponent::class)
internal interface AccountCallsModule {
    @Binds
    @AllAccounts
    fun allAccountsCalls(calls: AllAccountsCallRepository): CallRepository

    @Binds
    fun callUsers(users: AccountCallUsers): CallUsers
}
