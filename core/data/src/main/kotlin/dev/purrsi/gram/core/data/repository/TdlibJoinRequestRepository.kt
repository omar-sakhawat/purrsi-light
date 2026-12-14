package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.domain.model.JoinRequest
import dev.purrsi.gram.core.domain.model.JoinRequestsPage
import dev.purrsi.gram.core.domain.repository.JoinRequestRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import org.drinkless.tdlib.TdApi

/**
 * [JoinRequestRepository] on TDLib's `getChatJoinRequests` (every link's requests: an empty link),
 * `processChatJoinRequest` and `processChatJoinRequests`. Nothing is cached; TDLib announces the count with
 * `updateChatPendingJoinRequests`.
 */
@AccountScoped
class TdlibJoinRequestRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : JoinRequestRepository {
        override suspend fun requests(
            chatId: Long,
            query: String,
            after: JoinRequest?,
            limit: Int,
        ): Outcome<JoinRequestsPage> {
            val offset = after?.let { TdApi.ChatJoinRequest(it.userId, it.date.toInt(), it.bio) }
            return client.request(TdApi.GetChatJoinRequests(chatId, "", query, offset, limit)).map { found ->
                JoinRequestsPage(
                    requests =
                        found.requests
                            .orEmpty()
                            .map { JoinRequest(it.userId, it.date.toLong(), it.bio.orEmpty()) }
                            .toImmutableList(),
                    totalCount = found.totalCount.coerceAtLeast(0),
                )
            }
        }

        override suspend fun process(
            chatId: Long,
            userId: Long,
            approve: Boolean,
        ): Outcome<Unit> = client.request(TdApi.ProcessChatJoinRequest(chatId, userId, approve)).map {}

        override suspend fun processAll(
            chatId: Long,
            approve: Boolean,
        ): Outcome<Unit> = client.request(TdApi.ProcessChatJoinRequests(chatId, "", approve)).map {}
    }
