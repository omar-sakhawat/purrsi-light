package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.domain.repository.LinkPreviewSettingsRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import org.drinkless.tdlib.TdApi

/**
 * The link preview options of a text sent to a chat: none in a secret chat while the user has not allowed link
 * previews there ([LinkPreviewSettingsRepository], off by default), since Telegram's servers would make them; TDLib's
 * default elsewhere (null). Whether the chat is secret comes from `getChat`, which TDLib answers from memory for chats
 * it knows.
 */
@AccountScoped
class SecretChatLinkPreviews
    @Inject
    constructor(
        private val client: TdlibClient,
        private val settings: LinkPreviewSettingsRepository,
    ) {
        suspend fun optionsFor(chatId: Long): TdApi.LinkPreviewOptions? {
            val chat = (client.request(TdApi.GetChat(chatId)) as? Outcome.Success)?.value
            val withoutPreview = chat?.type is TdApi.ChatTypeSecret && !settings.secretChatPreviews.first()
            return if (withoutPreview) TdApi.LinkPreviewOptions(true, "", false, false, false) else null
        }
    }
