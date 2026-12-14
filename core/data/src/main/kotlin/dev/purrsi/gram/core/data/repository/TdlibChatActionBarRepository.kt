package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.domain.repository.ChatActionBarRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import org.drinkless.tdlib.TdApi
import javax.inject.Inject

/**
 * [ChatActionBarRepository] on `removeChatActionBar` and `sharePhoneNumber`, without a cache: TDLib reports the bar
 * gone with `updateChatActionBar`, which [TdlibChatRepository] applies to the chat.
 */
@AccountScoped
class TdlibChatActionBarRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : ChatActionBarRepository {
        override suspend fun dismiss(chatId: Long): Outcome<Unit> =
            client.request(TdApi.RemoveChatActionBar(chatId)).map {}

        override suspend fun sharePhoneNumber(userId: Long): Outcome<Unit> =
            client.request(TdApi.SharePhoneNumber(userId)).map {}
    }
