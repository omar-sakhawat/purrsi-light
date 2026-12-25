package dev.purrsi.gram.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.common.Dispatcher
import dev.purrsi.gram.core.common.PurrsiDispatchers.IO
import dev.purrsi.gram.core.datastore.DataStoreAccountNotificationsRepository
import dev.purrsi.gram.core.datastore.DataStoreAppearanceRepository
import dev.purrsi.gram.core.datastore.DataStoreAutoDownloadRepository
import dev.purrsi.gram.core.datastore.DataStoreBackupSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreCallSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreChatWallpaperSeedsRepository
import dev.purrsi.gram.core.datastore.DataStoreContactSyncSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreKeepConnectedRepository
import dev.purrsi.gram.core.datastore.DataStoreKeywordAlertsRepository
import dev.purrsi.gram.core.datastore.DataStoreMessageEffectsRepository
import dev.purrsi.gram.core.datastore.DataStoreMutedWordsRepository
import dev.purrsi.gram.core.datastore.DataStoreNotificationPromptRepository
import dev.purrsi.gram.core.datastore.DataStorePasscodeRepository
import dev.purrsi.gram.core.datastore.DataStorePlaybackSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreSettingsBackupRepository
import dev.purrsi.gram.core.datastore.DataStoreTranscriptionSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreUnifiedPushRepository
import dev.purrsi.gram.core.datastore.DataStoreViewerHintsRepository
import dev.purrsi.gram.core.datastore.DataStoreVoiceChangerRepository
import dev.purrsi.gram.core.datastore.DataStoreWallpaperSeedRepository
import dev.purrsi.gram.core.datastore.SettingsDataStore
import dev.purrsi.gram.core.domain.repository.AccountNotificationsRepository
import dev.purrsi.gram.core.domain.repository.AppearanceRepository
import dev.purrsi.gram.core.domain.repository.AutoDownloadRepository
import dev.purrsi.gram.core.domain.repository.BackupSettingsRepository
import dev.purrsi.gram.core.domain.repository.CallSettingsRepository
import dev.purrsi.gram.core.domain.repository.ChatWallpaperSeedsRepository
import dev.purrsi.gram.core.domain.repository.ContactSyncSettingsRepository
import dev.purrsi.gram.core.domain.repository.KeepConnectedRepository
import dev.purrsi.gram.core.domain.repository.KeywordAlertsRepository
import dev.purrsi.gram.core.domain.repository.MessageEffectsRepository
import dev.purrsi.gram.core.domain.repository.MutedWordsRepository
import dev.purrsi.gram.core.domain.repository.NotificationPromptRepository
import dev.purrsi.gram.core.domain.repository.PasscodeRepository
import dev.purrsi.gram.core.domain.repository.PlaybackSettingsRepository
import dev.purrsi.gram.core.domain.repository.SettingsBackupRepository
import dev.purrsi.gram.core.domain.repository.TranscriptionSettingsRepository
import dev.purrsi.gram.core.domain.repository.UnifiedPushRepository
import dev.purrsi.gram.core.domain.repository.ViewerHintsRepository
import dev.purrsi.gram.core.domain.repository.VoiceChangerRepository
import dev.purrsi.gram.core.domain.repository.WallpaperSeedRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

/**
 * The app's settings file, a Preferences DataStore in `filesDir/datastore/settings.preferences_pb` (never backed up:
 * the app allows no backup), and the repositories on it. One instance per process: DataStore refuses two for one
 * file. It reads and writes on the IO dispatcher, in a scope that lives as long as the process.
 */
@Module
@InstallIn(SingletonComponent::class)
@Suppress("TooManyFunctions") // One binding per settings repository, as RepositoryModule has one per repository.
interface DataStoreModule {
    @Binds
    fun appearanceRepository(repository: DataStoreAppearanceRepository): AppearanceRepository

    @Binds
    fun wallpaperSeedRepository(repository: DataStoreWallpaperSeedRepository): WallpaperSeedRepository

    @Binds
    fun chatWallpaperSeedsRepository(repository: DataStoreChatWallpaperSeedsRepository): ChatWallpaperSeedsRepository

    @Binds
    fun notificationPromptRepository(repository: DataStoreNotificationPromptRepository): NotificationPromptRepository

    @Binds
    fun viewerHintsRepository(repository: DataStoreViewerHintsRepository): ViewerHintsRepository

    @Binds
    fun keepConnectedRepository(repository: DataStoreKeepConnectedRepository): KeepConnectedRepository

    @Binds
    fun unifiedPushRepository(repository: DataStoreUnifiedPushRepository): UnifiedPushRepository

    @Binds
    fun accountNotificationsRepository(
        repository: DataStoreAccountNotificationsRepository,
    ): AccountNotificationsRepository

    @Binds
    fun playbackSettingsRepository(repository: DataStorePlaybackSettingsRepository): PlaybackSettingsRepository

    @Binds
    fun settingsBackupRepository(repository: DataStoreSettingsBackupRepository): SettingsBackupRepository

    @Binds
    fun backupSettingsRepository(repository: DataStoreBackupSettingsRepository): BackupSettingsRepository

    @Binds
    fun keywordAlertsRepository(repository: DataStoreKeywordAlertsRepository): KeywordAlertsRepository

    @Binds
    fun mutedWordsRepository(repository: DataStoreMutedWordsRepository): MutedWordsRepository

    @Binds
    fun transcriptionSettingsRepository(
        repository: DataStoreTranscriptionSettingsRepository,
    ): TranscriptionSettingsRepository

    @Binds
    fun callSettingsRepository(repository: DataStoreCallSettingsRepository): CallSettingsRepository

    @Binds
    fun passcodeRepository(repository: DataStorePasscodeRepository): PasscodeRepository

    @Binds
    fun autoDownloadRepository(repository: DataStoreAutoDownloadRepository): AutoDownloadRepository

    @Binds
    fun messageEffectsRepository(repository: DataStoreMessageEffectsRepository): MessageEffectsRepository

    @Binds
    fun voiceChangerRepository(repository: DataStoreVoiceChangerRepository): VoiceChangerRepository

    @Binds
    fun contactSyncSettingsRepository(
        repository: DataStoreContactSyncSettingsRepository,
    ): ContactSyncSettingsRepository

    companion object {
        @Provides
        @Singleton
        @SettingsDataStore
        fun settingsDataStore(
            @ApplicationContext context: Context,
            @Dispatcher(IO) ioDispatcher: CoroutineDispatcher,
        ): DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                // A corrupt file starts over with the defaults rather than failing every read.
                corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                scope = CoroutineScope(SupervisorJob() + ioDispatcher),
                produceFile = { context.preferencesDataStoreFile(SETTINGS_FILE) },
            )

        private const val SETTINGS_FILE = "settings"
    }
}
