package dev.purrsi.gram.feature.chat.ui.bot

import dev.purrsi.gram.core.domain.repository.BotInfoRepository
import dev.purrsi.gram.core.domain.repository.MiniAppSettingsRepository
import dev.purrsi.gram.core.domain.repository.SnippetRepository
import dev.purrsi.gram.core.domain.repository.WebViewSupportRepository
import javax.inject.Inject

/**
 * Where what "/" brings up in the composer comes from: the chat's bots and their commands ([bots]) and the account's
 * snippets (`REQUIREMENTS.md` FR-X2, [snippets]), which [ChatBotCommands] suggests together, the commands first; and
 * whether the bots' Mini Apps open ([miniApps], FR-X30, and [webView], whether WebView runs them), for their menu and
 * keyboard buttons.
 */
class SlashSources
    @Inject
    constructor(
        val bots: BotInfoRepository,
        val snippets: SnippetRepository,
        val miniApps: MiniAppSettingsRepository,
        val webView: WebViewSupportRepository,
    )
