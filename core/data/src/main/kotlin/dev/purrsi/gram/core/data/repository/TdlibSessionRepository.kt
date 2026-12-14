package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toActiveSession
import dev.purrsi.gram.core.data.mapper.toActiveSessions
import dev.purrsi.gram.core.domain.model.ActiveSession
import dev.purrsi.gram.core.domain.model.ActiveSessions
import dev.purrsi.gram.core.domain.repository.SessionRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import org.drinkless.tdlib.TdApi
import javax.inject.Inject

/**
 * [SessionRepository] on TDLib's `getActiveSessions`, `terminateSession`, `terminateAllOtherSessions`,
 * `setInactiveSessionTtl`, `confirmSession`
 * and `confirmQrCodeAuthentication`, each a request to Telegram. TDLib sorts the sessions
 * (td/telegram/AccountManager.cpp), and keeps terminations it has not sent yet in its database, sending them once it
 * can.
 */
@AccountScoped
class TdlibSessionRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : SessionRepository {
        override suspend fun activeSessions(): Outcome<ActiveSessions> =
            client.request(TdApi.GetActiveSessions()).map { it.toActiveSessions() }

        override suspend fun terminate(sessionId: Long): Outcome<Unit> =
            client.request(TdApi.TerminateSession(sessionId)).map {}

        override suspend fun terminateAllOthers(): Outcome<Unit> =
            client.request(TdApi.TerminateAllOtherSessions()).map {}

        override suspend fun setInactiveSessionTtl(days: Int): Outcome<Unit> =
            client.request(TdApi.SetInactiveSessionTtl(days)).map {}

        override suspend fun confirm(sessionId: Long): Outcome<Unit> =
            client.request(TdApi.ConfirmSession(sessionId)).map {}

        override suspend fun confirmQrCodeLogin(link: String): Outcome<ActiveSession> =
            client.request(TdApi.ConfirmQrCodeAuthentication(link)).map { it.toActiveSession() }
    }
