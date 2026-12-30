package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.domain.repository.DataOptionsRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import org.drinkless.tdlib.TdApi
import javax.inject.Inject

/**
 * [DataOptionsRepository] on TDLib: its option `prefer_ipv6`, read with `getOption` once per collection and followed
 * through `updateOption`, to which it subscribes first; and `clearAllDraftMessages` without secret chats. No cache, as
 * TDLib keeps both.
 */
@AccountScoped
class TdlibDataOptionsRepository
    @Inject
    constructor(
        private val client: TdlibClient,
        @ApplicationScope scope: CoroutineScope,
    ) : DataOptionsRepository {
        override val prefersIpv6: Flow<Boolean> = client.booleanOption(PREFER_IPV6, scope)

        override suspend fun setPrefersIpv6(prefers: Boolean): Outcome<Unit> =
            client.setBooleanOption(PREFER_IPV6, prefers)

        override suspend fun deleteCloudDrafts(): Outcome<Unit> =
            client.request(TdApi.ClearAllDraftMessages(true)).map {}

        override val showsSensitiveContent: Flow<Boolean> = client.booleanOption(SENSITIVE_CONTENT, scope)

        override suspend fun setShowsSensitiveContent(shows: Boolean): Outcome<Unit> =
            client.setBooleanOption(SENSITIVE_CONTENT, shows)

        override val ignoresPlatformRestrictions: Flow<Boolean> = client.booleanOption(PLATFORM_RESTRICTIONS, scope)

        override suspend fun setIgnoresPlatformRestrictions(ignores: Boolean): Outcome<Unit> =
            client.setBooleanOption(PLATFORM_RESTRICTIONS, ignores)

        private companion object {
            const val PREFER_IPV6 = "prefer_ipv6"
            const val SENSITIVE_CONTENT = "ignore_sensitive_content_restrictions"
            const val PLATFORM_RESTRICTIONS = "ignore_platform_restrictions"
        }
    }
