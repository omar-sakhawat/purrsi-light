package dev.purrsi.gram.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.MessageEffectStyle
import dev.purrsi.gram.core.domain.model.MessageEffectsSettings
import dev.purrsi.gram.core.domain.repository.MessageEffectsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [MessageEffectsRepository] in the app's settings, a Preferences DataStore ([SettingsDataStore]): two keys, each
 * missing one reading as its default, and unreadable settings reading as the defaults whole.
 */
@Singleton
class DataStoreMessageEffectsRepository
    @Inject
    constructor(
        @param:SettingsDataStore private val dataStore: DataStore<Preferences>,
    ) : MessageEffectsRepository {
        override val settings: Flow<MessageEffectsSettings> =
            dataStore.data
                .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
                .map { it.toMessageEffects() }
                .distinctUntilChanged()

        override suspend fun setEnabled(enabled: Boolean): Outcome<Unit> =
            edit { preferences -> preferences[KEY_ENABLED] = enabled }

        override suspend fun setStyle(style: MessageEffectStyle): Outcome<Unit> =
            edit { preferences -> preferences[KEY_STYLE] = style.id }

        private suspend fun edit(change: (MutablePreferences) -> Unit): Outcome<Unit> =
            try {
                dataStore.edit(change)
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Settings not saved: ${error.message}"))
            }

        private companion object {
            val KEY_ENABLED = booleanPreferencesKey("message_effects_enabled")
            val KEY_STYLE = stringPreferencesKey("message_effects_style")
        }
    }

/** The settings these preferences hold, the defaults for whatever is missing. */
private fun Preferences.toMessageEffects(): MessageEffectsSettings {
    val defaults = MessageEffectsSettings()
    val style = MessageEffectStyle.entries.firstOrNull { it.id == this[KEY_STYLE_NAME] } ?: defaults.style
    return MessageEffectsSettings(enabled = this[KEY_ENABLED_NAME] ?: defaults.enabled, style = style)
}

private val KEY_ENABLED_NAME = booleanPreferencesKey("message_effects_enabled")
private val KEY_STYLE_NAME = stringPreferencesKey("message_effects_style")
