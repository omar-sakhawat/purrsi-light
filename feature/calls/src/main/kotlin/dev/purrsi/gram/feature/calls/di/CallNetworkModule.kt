package dev.purrsi.gram.feature.calls.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.domain.repository.NetworkRepository
import dev.purrsi.gram.feature.calls.CallNetwork
import dev.purrsi.gram.feature.calls.DataSavingNetworkRepository

/** The network the call managers follow: the device's, with "Use less data for calls" applied. */
@Module
@InstallIn(SingletonComponent::class)
internal interface CallNetworkModule {
    @Binds
    @CallNetwork
    fun callNetwork(network: DataSavingNetworkRepository): NetworkRepository
}
