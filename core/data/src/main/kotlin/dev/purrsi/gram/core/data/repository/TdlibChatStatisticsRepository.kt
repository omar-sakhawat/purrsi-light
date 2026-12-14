package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toChatStatistics
import dev.purrsi.gram.core.data.mapper.toStatisticGraph
import dev.purrsi.gram.core.domain.model.ChatStatistics
import dev.purrsi.gram.core.domain.model.StatisticGraph
import dev.purrsi.gram.core.domain.repository.ChatStatisticsRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import org.drinkless.tdlib.TdApi

/**
 * [ChatStatisticsRepository] on TDLib's `getChatStatistics`, `getPollVoteStatistics` (a poll's votes over time) and
 * `getStatisticalGraph` (the graphs it gives only as a token). Telegram's colors for light and dark (`is_dark`) are not
 * used: the theme colors the charts.
 */
@AccountScoped
class TdlibChatStatisticsRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : ChatStatisticsRepository {
        override suspend fun statistics(chatId: Long): Outcome<ChatStatistics> =
            client.request(TdApi.GetChatStatistics(chatId, false)).map { it.toChatStatistics() }

        override suspend fun graph(
            chatId: Long,
            token: String,
        ): Outcome<StatisticGraph> =
            client.request(TdApi.GetStatisticalGraph(chatId, token, 0)).map {
                it.toStatisticGraph()
                    ?: StatisticGraph.Failed("")
            }

        override suspend fun pollVotes(
            chatId: Long,
            messageId: Long,
        ): Outcome<StatisticGraph> =
            client.request(TdApi.GetPollVoteStatistics(chatId, messageId, false)).map {
                it.voteGraph.toStatisticGraph() ?: StatisticGraph.Failed("")
            }
    }
