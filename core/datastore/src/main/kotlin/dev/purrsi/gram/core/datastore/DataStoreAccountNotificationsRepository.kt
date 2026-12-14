package dev.purrsi.gram.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.AccountNotificationsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * [AccountNotificationsRepository] in the app's settings, a Preferences DataStore ([SettingsDataStore]). A file that
 * cannot be read and a missing key read as on, the default: no account's notifications go missing unasked.
 */
@Singleton
class DataStoreAccountNotificationsRepository
    @Inject
    constructor(
        @param:SettingsDataStore private val dataStore: DataStore<Preferences>,
    ) : AccountNotificationsRepository {
        override val fromAllAccounts: Flow<Boolean> =
            dataStore.data
                .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
                .map { it[FROM_ALL_ACCOUNTS] ?: true }
                .distinctUntilChanged()

        override suspend fun setFromAllAccounts(enabled: Boolean): Outcome<Unit> =
            try {
                dataStore.edit { it[FROM_ALL_ACCOUNTS] = enabled }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Settings not saved: ${error.message}"))
            }
    }

// The key in the settings file; renaming it loses what users saved under it.
private val FROM_ALL_ACCOUNTS = booleanPreferencesKey("notifications.from_all_accounts")
