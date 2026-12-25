package dev.purrsi.gram.core.data.di

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.purrsi.gram.core.common.Dispatcher
import dev.purrsi.gram.core.common.PurrsiDispatchers.Default
import dev.purrsi.gram.core.common.PurrsiDispatchers.IO
import dev.purrsi.gram.core.common.time.WallClock
import dev.purrsi.gram.core.data.account.SignedInUsers
import dev.purrsi.gram.core.data.attachment.UploadFiles
import dev.purrsi.gram.core.data.export.DocumentTree
import dev.purrsi.gram.core.data.repository.AndroidNetworkRepository
import dev.purrsi.gram.core.domain.repository.AppLockRepository
import dev.purrsi.gram.core.domain.repository.CleanLinksRepository
import dev.purrsi.gram.core.domain.repository.ComposerSettingsRepository
import dev.purrsi.gram.core.domain.repository.ContactSyncSettingsRepository
import dev.purrsi.gram.core.domain.repository.DeviceContactsRepository
import dev.purrsi.gram.core.domain.repository.KeywordAlertsRepository
import dev.purrsi.gram.core.domain.repository.LinkPreviewSettingsRepository
import dev.purrsi.gram.core.domain.repository.LockedChatIdsRepository
import dev.purrsi.gram.core.domain.repository.PasscodeRepository
import dev.purrsi.gram.core.domain.repository.PushTokenSource
import dev.purrsi.gram.core.domain.repository.VoiceChangerRepository
import kotlinx.coroutines.CoroutineDispatcher
import java.util.Optional

/**
 * What an account's graph ([AccountComponent]) takes from the app's: the device's parts, the app's own settings and
 * the dispatchers; its scope is its own ([AccountComponent.Factory]). `:app` hands it over from Hilt's graph, which
 * holds one of each for every account. A new account repository that needs something else from the app adds it here.
 */
@Suppress("TooManyFunctions")
interface AccountDependencies {
    @ApplicationContext
    fun context(): Context

    @Dispatcher(IO)
    fun ioDispatcher(): CoroutineDispatcher

    @Dispatcher(Default)
    fun defaultDispatcher(): CoroutineDispatcher

    fun wallClock(): WallClock

    fun uploadFiles(): UploadFiles

    fun androidNetworkRepository(): AndroidNetworkRepository

    fun documentTree(): DocumentTree

    fun deviceContactsRepository(): DeviceContactsRepository

    fun passcodeRepository(): PasscodeRepository

    /** The passcode lock is the app's (`DeviceModule`); the chat lock of each account follows it. */
    fun appLockRepository(): AppLockRepository

    fun linkPreviewSettingsRepository(): LinkPreviewSettingsRepository

    /** Whether a text loses its links' tracking parameters as it is sent (`OutgoingLinkCleaner`, FR-X8). */
    fun cleanLinksRepository(): CleanLinksRepository

    /** Whether messages go without sound unless the user picks otherwise (`SendDefaults`, FR-X11). */
    fun composerSettingsRepository(): ComposerSettingsRepository

    fun contactSyncSettingsRepository(): ContactSyncSettingsRepository

    /** The voice changer's chosen effect is the device's; sending each account's voice notes follows it. */
    fun voiceChangerRepository(): VoiceChangerRepository

    fun lockedChatIdsRepository(): LockedChatIdsRepository

    /** Keyword alerts' words and where they look are the app's; each account matches its own messages with them. */
    fun keywordAlertsRepository(): KeywordAlertsRepository

    fun pushTokenSource(): Optional<PushTokenSource>

    /** The other accounts' users, which an account's push registration names. */
    fun signedInUsers(): SignedInUsers
}
