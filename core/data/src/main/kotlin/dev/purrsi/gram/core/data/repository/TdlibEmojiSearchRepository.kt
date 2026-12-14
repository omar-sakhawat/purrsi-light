package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.domain.model.EmojiKeyword
import dev.purrsi.gram.core.domain.repository.EmojiSearchRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import org.drinkless.tdlib.TdApi
import javax.inject.Inject

/**
 * [EmojiSearchRepository] on TDLib's `searchEmojis`, which needs the file database (on, `TdlibParameters`) and answers
 * in no set order: this one puts an exact keyword first, then shorter keywords, keeping each emoji's first match.
 */
@AccountScoped
class TdlibEmojiSearchRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : EmojiSearchRepository {
        override suspend fun searchEmojis(
            text: String,
            languages: List<String>,
        ): Outcome<List<EmojiKeyword>> =
            client.request(TdApi.SearchEmojis(text, languages.toTypedArray())).map { found ->
                found.emojiKeywords
                    .map { EmojiKeyword(it.emoji, it.keyword) }
                    .sortedWith(compareBy({ !it.keyword.equals(text, ignoreCase = true) }, { it.keyword.length }))
                    .distinctBy { it.emoji }
            }
    }
