package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.domain.repository.FrequentContactsRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [FrequentContactsRepository] on TDLib's option `disable_top_chats` (true: no suggestions, and TDLib clears the top
 * chats it counted), which `getTopChats` then answers with an error that search already takes as none. No cache, as
 * TDLib keeps the option.
 */
@AccountScoped
class TdlibFrequentContactsRepository
    @Inject
    constructor(
        private val client: TdlibClient,
        @ApplicationScope scope: CoroutineScope,
    ) : FrequentContactsRepository {
        override val suggests: Flow<Boolean> = client.booleanOption(OPTION, scope).map { disabled -> !disabled }

        override suspend fun setSuggests(suggests: Boolean): Outcome<Unit> = client.setBooleanOption(OPTION, !suggests)

        private companion object {
            const val OPTION = "disable_top_chats"
        }
    }
