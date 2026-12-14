package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toNetworkUsage
import dev.purrsi.gram.core.domain.model.NetworkUsage
import dev.purrsi.gram.core.domain.repository.NetworkUsageRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import org.drinkless.tdlib.TdApi
import javax.inject.Inject

/**
 * [NetworkUsageRepository] on TDLib's `getNetworkStatistics` (every session since the last reset, not only this one)
 * and `resetNetworkStatistics`, both answered from TDLib's database.
 */
@AccountScoped
class TdlibNetworkUsageRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : NetworkUsageRepository {
        override suspend fun usage(): Outcome<NetworkUsage> =
            client.request(TdApi.GetNetworkStatistics(false)).map { it.toNetworkUsage() }

        override suspend fun reset(): Outcome<Unit> = client.request(TdApi.ResetNetworkStatistics()).map {}
    }
