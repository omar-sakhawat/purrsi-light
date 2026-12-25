package dev.purrsi.gram.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.VoiceEffect
import dev.purrsi.gram.core.domain.repository.VoiceChangerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [VoiceChangerRepository] in the app's settings, a Preferences DataStore ([SettingsDataStore]): one key, a missing
 * or unknown one reading as [VoiceEffect.Original], and unreadable settings reading as it too.
 */
@Singleton
class DataStoreVoiceChangerRepository
    @Inject
    constructor(
        @param:SettingsDataStore private val dataStore: DataStore<Preferences>,
    ) : VoiceChangerRepository {
        override val effect: Flow<VoiceEffect> =
            dataStore.data
                .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
                .map { preferences -> preferences[KEY_EFFECT].toVoiceEffect() }
                .distinctUntilChanged()

        override suspend fun setEffect(effect: VoiceEffect): Outcome<Unit> =
            try {
                dataStore.edit { preferences -> preferences[KEY_EFFECT] = effect.id }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Settings not saved: ${error.message}"))
            }

        private companion object {
            val KEY_EFFECT = stringPreferencesKey("voice_changer_effect")
        }
    }

/** The effect [id] names, [VoiceEffect.Original] for null or one this version does not know. */
private fun String?.toVoiceEffect(): VoiceEffect =
    VoiceEffect.entries.firstOrNull { it.id == this } ?: VoiceEffect.Original
