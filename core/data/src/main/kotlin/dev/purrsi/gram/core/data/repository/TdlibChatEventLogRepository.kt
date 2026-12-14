package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toChatEvent
import dev.purrsi.gram.core.data.mapper.toTdFilters
import dev.purrsi.gram.core.domain.model.ChatEvent
import dev.purrsi.gram.core.domain.model.ChatEventFilter
import dev.purrsi.gram.core.domain.repository.ChatEventLogRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.drinkless.tdlib.TdApi

/** [ChatEventLogRepository] on TDLib's `getChatEventLog`, without a search query or a list of members. */
@AccountScoped
class TdlibChatEventLogRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : ChatEventLogRepository {
        override suspend fun events(
            chatId: Long,
            fromEventId: Long,
            filters: Set<ChatEventFilter>,
            limit: Int,
        ): Outcome<ImmutableList<ChatEvent>> =
            client
                .request(TdApi.GetChatEventLog(chatId, "", fromEventId, limit, filters.toTdFilters(), null))
                .map { events -> events.events.map { it.toChatEvent(chatId) }.toImmutableList() }
    }
