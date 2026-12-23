package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toSponsoredReportResult
import dev.purrsi.gram.core.domain.model.ReportOptionId
import dev.purrsi.gram.core.domain.model.SponsoredMessages
import dev.purrsi.gram.core.domain.model.SponsoredReportResult
import dev.purrsi.gram.core.domain.repository.SponsoredMessageRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import org.drinkless.tdlib.TdApi
import javax.inject.Inject

/**
 * [SponsoredMessageRepository] on TDLib's sponsored message functions. The owner's 2026-12-23 decision («تبلیغات رو
 * کلا حذف کن»): the messenger ships no advertising at all, so the repository reports none and never asks TDLib for
 * any — the chat screen finds an empty list wherever it looks. [click] and [report] stay for the interface's sake and
 * are never called.
 */
@AccountScoped
class TdlibSponsoredMessageRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : SponsoredMessageRepository {
        override suspend fun sponsoredMessages(chatId: Long): Outcome<SponsoredMessages> =
            Outcome.Success(SponsoredMessages.None)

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
