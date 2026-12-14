package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toConnectionStatus
import dev.purrsi.gram.core.domain.model.ConnectionStatus
import dev.purrsi.gram.core.domain.repository.ConnectionRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@AccountScoped
class TdlibConnectionRepository
    @Inject
    constructor(
        client: TdlibClient,
    ) : ConnectionRepository {
        override val connectionStatus: Flow<ConnectionStatus> = client.connectionState.map { it.toConnectionStatus() }
    }
