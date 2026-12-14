package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toSponsoredMessages
import dev.purrsi.gram.core.data.mapper.toSponsoredReportResult
import dev.purrsi.gram.core.domain.model.ReportOptionId
import dev.purrsi.gram.core.domain.model.SponsoredMessages
import dev.purrsi.gram.core.domain.model.SponsoredReportResult
import dev.purrsi.gram.core.domain.repository.SponsoredMessageRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import org.drinkless.tdlib.TdApi

/**
 * [SponsoredMessageRepository] on TDLib's sponsored message functions, one request per call with the usual timeout.
 * TDLib keeps the sponsored messages of a chat itself and answers again from memory, so nothing is cached here; a
 * `FLOOD_WAIT` fails the call and is never retried in a loop (`docs/TDLIB.md`, compliance notes).
 */
@AccountScoped
class TdlibSponsoredMessageRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : SponsoredMessageRepository {
        override suspend fun sponsoredMessages(chatId: Long): Outcome<SponsoredMessages> =
            client.request(TdApi.GetChatSponsoredMessages(chatId)).map { it.toSponsoredMessages() }

        override suspend fun click(
            chatId: Long,
            messageId: Long,
            isMediaClick: Boolean,
            fromFullscreen: Boolean,
        ): Outcome<Unit> =
            client.request(TdApi.ClickChatSponsoredMessage(chatId, messageId, isMediaClick, fromFullscreen)).map {}

        override suspend fun report(
            chatId: Long,
            messageId: Long,
            option: ReportOptionId,
        ): Outcome<SponsoredReportResult> =
            client
                .request(TdApi.ReportChatSponsoredMessage(chatId, messageId, option.bytes))
                .map { it.toSponsoredReportResult() }
    }
