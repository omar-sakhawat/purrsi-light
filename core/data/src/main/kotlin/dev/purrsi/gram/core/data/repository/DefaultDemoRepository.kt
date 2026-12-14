package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.data.di.Accounts
import dev.purrsi.gram.core.demo.DemoIncomingCall
import dev.purrsi.gram.core.domain.repository.DemoRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** [DemoRepository] over [Accounts], which keeps the demo's graph beside the accounts. */
@Singleton
class DefaultDemoRepository
    @Inject
    constructor(
        private val accounts: Accounts,
    ) : DemoRepository {
        override val isDemo: StateFlow<Boolean> get() = accounts.isDemo

        override suspend fun enter() = accounts.enterDemo()

        override suspend fun leave() = accounts.leaveDemo()

        override suspend fun receiveCall(userId: Long) {
            accounts.demoClient()?.send(DemoIncomingCall(userId))
        }
    }
