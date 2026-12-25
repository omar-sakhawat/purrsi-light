package dev.purrsi.gram.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.data.account.AccountsSignedInUsers
import dev.purrsi.gram.core.data.account.SignedInUsers
import dev.purrsi.gram.core.data.attachment.AndroidMergeFilePartsRepository
import dev.purrsi.gram.core.data.backup.AndroidBackupDocuments
import dev.purrsi.gram.core.data.backup.AndroidBackupKeyStore
import dev.purrsi.gram.core.data.backup.BackupDocuments
import dev.purrsi.gram.core.data.backup.BackupKeyStore
import dev.purrsi.gram.core.data.backup.DocumentBackupFolderRepository
import dev.purrsi.gram.core.data.backup.KeystoreAutomaticBackupRepository
import dev.purrsi.gram.core.data.backup.LocalBackupRepository
import dev.purrsi.gram.core.data.emoji.AndroidEmojiCatalogRepository
import dev.purrsi.gram.core.data.repository.AndroidBatterySaverRepository
import dev.purrsi.gram.core.data.repository.AndroidDeviceContactsRepository
import dev.purrsi.gram.core.data.repository.AndroidDeviceLanguageDetector
import dev.purrsi.gram.core.data.repository.AndroidDeviceLocationRepository
import dev.purrsi.gram.core.data.repository.AndroidDeviceTextFinder
import dev.purrsi.gram.core.data.repository.AndroidNetworkRepository
import dev.purrsi.gram.core.data.repository.AndroidPickedPhotoRepository
import dev.purrsi.gram.core.data.repository.AndroidPickedSongRepository
import dev.purrsi.gram.core.data.repository.AndroidSharedStorageRepository
import dev.purrsi.gram.core.data.repository.AndroidWebViewSupportRepository
import dev.purrsi.gram.core.data.repository.DefaultAccountGraphs
import dev.purrsi.gram.core.data.repository.DefaultAppLockRepository
import dev.purrsi.gram.core.data.repository.DefaultAutoDownloadPolicy
import dev.purrsi.gram.core.data.repository.DefaultDemoRepository
import dev.purrsi.gram.core.data.repository.DefaultDeviceAccountsRepository
import dev.purrsi.gram.core.data.repository.DefaultDevicePushRepository
import dev.purrsi.gram.core.data.repository.DefaultPowerSavingPolicy
import dev.purrsi.gram.core.data.repository.DocumentDownloadsFolderRepository
import dev.purrsi.gram.core.data.repository.InMemoryShownChatListRepository
import dev.purrsi.gram.core.data.repository.PackageAppIconRepository
import dev.purrsi.gram.core.data.transcription.AndroidVoiceTranscriber
import dev.purrsi.gram.core.domain.repository.AccountGraphs
import dev.purrsi.gram.core.domain.repository.AppIconRepository
import dev.purrsi.gram.core.domain.repository.AppLockRepository
import dev.purrsi.gram.core.domain.repository.AutoDownloadPolicy
import dev.purrsi.gram.core.domain.repository.AutomaticBackupRepository
import dev.purrsi.gram.core.domain.repository.BackupFolderRepository
import dev.purrsi.gram.core.domain.repository.BackupRepository
import dev.purrsi.gram.core.domain.repository.BatterySaverRepository
import dev.purrsi.gram.core.domain.repository.DemoRepository
import dev.purrsi.gram.core.domain.repository.DeviceAccountsRepository
import dev.purrsi.gram.core.domain.repository.DeviceContactsRepository
import dev.purrsi.gram.core.domain.repository.DeviceLanguageDetector
import dev.purrsi.gram.core.domain.repository.DeviceLocationRepository
import dev.purrsi.gram.core.domain.repository.DevicePushRepository
import dev.purrsi.gram.core.domain.repository.DeviceTextFinder
import dev.purrsi.gram.core.domain.repository.DownloadsFolderRepository
import dev.purrsi.gram.core.domain.repository.EmojiCatalogRepository
import dev.purrsi.gram.core.domain.repository.MergeFilePartsRepository
import dev.purrsi.gram.core.domain.repository.NetworkRepository
import dev.purrsi.gram.core.domain.repository.PickedPhotoRepository
import dev.purrsi.gram.core.domain.repository.PickedSongRepository
import dev.purrsi.gram.core.domain.repository.PowerSavingPolicy
import dev.purrsi.gram.core.domain.repository.SharedStorageRepository
import dev.purrsi.gram.core.domain.repository.ShownChatListRepository
import dev.purrsi.gram.core.domain.repository.VoiceTranscriber
import dev.purrsi.gram.core.domain.repository.WebViewSupportRepository

/**
 * What belongs to the device rather than to an account (`docs/adr/0031-multiple-accounts.md`): the network, Battery
 * Saver, the phone's contacts and location, shared storage, the emoji the fonts draw, the passcode lock. One instance
 * for every account.
 */
@Suppress("TooManyFunctions")
@Module
@InstallIn(SingletonComponent::class)
interface DeviceModule {
    /** The passcode lock is the app's: one for every account. */
    @Binds
    fun appLockRepository(repository: DefaultAppLockRepository): AppLockRepository

    @Binds
    fun deviceAccountsRepository(repository: DefaultDeviceAccountsRepository): DeviceAccountsRepository

    @Binds
    fun accountGraphs(graphs: DefaultAccountGraphs): AccountGraphs

    /** Backups hold the settings and every account (docs/adr/0039): one for the device. */
    @Binds
    fun backupRepository(repository: LocalBackupRepository): BackupRepository

    @Binds
    fun backupDocuments(documents: AndroidBackupDocuments): BackupDocuments

    @Binds
    fun backupFolderRepository(repository: DocumentBackupFolderRepository): BackupFolderRepository

    @Binds
    fun backupKeyStore(keys: AndroidBackupKeyStore): BackupKeyStore

    @Binds
    fun automaticBackupRepository(repository: KeystoreAutomaticBackupRepository): AutomaticBackupRepository

    /** The demo is the device's: it shows instead of the accounts while it is on (docs/adr/0034). */
    @Binds
    fun demoRepository(repository: DefaultDemoRepository): DemoRepository

    @Binds
    fun devicePushRepository(repository: DefaultDevicePushRepository): DevicePushRepository

    @Binds
    fun signedInUsers(users: AccountsSignedInUsers): SignedInUsers

    @Binds
    fun deviceContactsRepository(repository: AndroidDeviceContactsRepository): DeviceContactsRepository

    @Binds
    fun pickedPhotoRepository(repository: AndroidPickedPhotoRepository): PickedPhotoRepository

    @Binds
    fun pickedSongRepository(repository: AndroidPickedSongRepository): PickedSongRepository

    @Binds
    fun sharedStorageRepository(repository: AndroidSharedStorageRepository): SharedStorageRepository

    @Binds
    fun downloadsFolderRepository(repository: DocumentDownloadsFolderRepository): DownloadsFolderRepository

    @Binds
    fun deviceLocationRepository(repository: AndroidDeviceLocationRepository): DeviceLocationRepository

    @Binds
    fun webViewSupportRepository(repository: AndroidWebViewSupportRepository): WebViewSupportRepository

    @Binds
    fun emojiCatalogRepository(repository: AndroidEmojiCatalogRepository): EmojiCatalogRepository

    @Binds
    fun networkRepository(repository: AndroidNetworkRepository): NetworkRepository

    @Binds
    fun autoDownloadPolicy(policy: DefaultAutoDownloadPolicy): AutoDownloadPolicy

    @Binds
    fun batterySaverRepository(repository: AndroidBatterySaverRepository): BatterySaverRepository

    @Binds
    fun powerSavingPolicy(policy: DefaultPowerSavingPolicy): PowerSavingPolicy

    @Binds
    fun deviceLanguageDetector(detector: AndroidDeviceLanguageDetector): DeviceLanguageDetector

    @Binds
    fun deviceTextFinder(finder: AndroidDeviceTextFinder): DeviceTextFinder

    @Binds
    fun voiceTranscriber(transcriber: AndroidVoiceTranscriber): VoiceTranscriber

    /** The Chats tab's shown list is the app's, whichever account shows. */
    @Binds
    fun shownChatListRepository(repository: InMemoryShownChatListRepository): ShownChatListRepository

    /** The launcher icon choice, from the manifest's aliases (the owner's 2026-12-24 order). */
    @Binds
    fun appIconRepository(repository: PackageAppIconRepository): AppIconRepository

    /** Joining split files is a device operation, with no account or Telegram upload limit. */
    @Binds
    fun mergeFilePartsRepository(repository: AndroidMergeFilePartsRepository): MergeFilePartsRepository
}
