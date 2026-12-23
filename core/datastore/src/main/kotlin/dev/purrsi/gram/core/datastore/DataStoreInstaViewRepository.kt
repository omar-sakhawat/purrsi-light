package dev.purrsi.gram.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.InstaViewRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [InstaViewRepository] in the app's settings, a Preferences DataStore ([SettingsDataStore]). A file that cannot be
 * read or a missing key counts as `true`: a fresh install opens on the photo-sharing shell (the owner's ask
 * 2026-12-23 — the app must look like the reference out of the box), and the toggle brings Purrsi back.
 */
@Singleton
class DataStoreInstaViewRepository
    @Inject
    constructor(
        @param:SettingsDataStore private val dataStore: DataStore<Preferences>,
    ) : InstaViewRepository {
        override val enabled: Flow<Boolean> =
            dataStore.data
                .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
                .map { preferences -> preferences[INSTA_VIEW_ENABLED] ?: true }
                .distinctUntilChanged()

        override suspend fun setEnabled(enabled: Boolean): Outcome<Unit> =
            try {
                dataStore.edit { it[INSTA_VIEW_ENABLED] = enabled }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Settings not saved: ${error.message}"))
            }
    }

// The key in the settings file; renaming it loses what users saved under it.
private val INSTA_VIEW_ENABLED = booleanPreferencesKey("shell.insta_view")
