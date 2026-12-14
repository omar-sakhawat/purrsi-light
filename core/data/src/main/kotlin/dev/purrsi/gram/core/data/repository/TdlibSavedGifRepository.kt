package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toAnimation
import dev.purrsi.gram.core.data.updates.updateRouter
import dev.purrsi.gram.core.domain.model.Animation
import dev.purrsi.gram.core.domain.repository.SavedGifRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import org.drinkless.tdlib.TdApi

/**
 * [SavedGifRepository] on TDLib: `getSavedAnimations`, read again on `updateSavedAnimations` (which carries only file
 * ids), `removeSavedAnimation` by the file's id, and the option `animation_search_bot_username`. TDLib keeps the
 * saved GIFs in its database, so no cache of its own.
 */
@AccountScoped
class TdlibSavedGifRepository
    @Inject
    constructor(
        private val client: TdlibClient,
        @ApplicationScope private val scope: CoroutineScope,
    ) : SavedGifRepository {
        override fun savedGifs(): Flow<Outcome<List<Animation>>> =
            client.updateRouter(scope).readOn(setOf(TdApi.UpdateSavedAnimations::class)) {
                client.request(TdApi.GetSavedAnimations()).map { result ->
                    result.animations.orEmpty().map { it.toAnimation() }
                }
            }

        override suspend fun removeSaved(gif: Animation): Outcome<Unit> =
            client.request(TdApi.RemoveSavedAnimation(TdApi.InputFileId(gif.file.id))).map { }

        override suspend fun searchBotUsername(): Outcome<String?> =
            client.request(TdApi.GetOption(SEARCH_BOT_OPTION)).map { value ->
                (value as? TdApi.OptionValueString)?.value?.takeIf { it.isNotBlank() }
            }

        private companion object {
            const val SEARCH_BOT_OPTION = "animation_search_bot_username"
        }
    }
