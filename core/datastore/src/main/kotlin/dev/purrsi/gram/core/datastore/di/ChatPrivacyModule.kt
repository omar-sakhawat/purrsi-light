package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreAiEditorConsentRepository
import dev.purrsi.gram.core.datastore.DataStoreCleanLinksRepository
import dev.purrsi.gram.core.datastore.DataStoreDeclinedBirthdaysRepository
import dev.purrsi.gram.core.datastore.DataStoreDirectShareRepository
import dev.purrsi.gram.core.datastore.DataStoreIdVisibilityRepository
import dev.purrsi.gram.core.datastore.DataStoreIncognitoKeyboardRepository
import dev.purrsi.gram.core.datastore.DataStoreLinkPreviewSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreLockedChatIdsRepository
import dev.purrsi.gram.core.datastore.DataStorePhoneNumberVisibilityRepository
import dev.purrsi.gram.core.datastore.DataStoreSharePhoneNumberRepository
import dev.purrsi.gram.core.domain.repository.AiEditorConsentRepository
import dev.purrsi.gram.core.domain.repository.CleanLinksRepository
import dev.purrsi.gram.core.domain.repository.DeclinedBirthdaysRepository
import dev.purrsi.gram.core.domain.repository.DirectShareRepository
import dev.purrsi.gram.core.domain.repository.IdVisibilityRepository
import dev.purrsi.gram.core.domain.repository.IncognitoKeyboardRepository
import dev.purrsi.gram.core.domain.repository.LinkPreviewSettingsRepository
import dev.purrsi.gram.core.domain.repository.LockedChatIdsRepository
import dev.purrsi.gram.core.domain.repository.PhoneNumberVisibilityRepository
import dev.purrsi.gram.core.domain.repository.SharePhoneNumberRepository

/**
 * The repositories of the settings file ([DataStoreModule]) that keep what the screen and Telegram see of the user's
 * chats: the locked chats, link previews in secret chats, whether phone numbers and IDs show on screen, whether
 * Android's share sheet offers the chats, and the birthday suggestions the user declined.
 */
@Module
@InstallIn(SingletonComponent::class)
interface ChatPrivacyModule {
    @Binds
    fun lockedChatIdsRepository(repository: DataStoreLockedChatIdsRepository): LockedChatIdsRepository

    @Binds
    fun linkPreviewSettingsRepository(repository: DataStoreLinkPreviewSettingsRepository): LinkPreviewSettingsRepository

    @Binds
    fun phoneNumberVisibilityRepository(
        repository: DataStorePhoneNumberVisibilityRepository,
    ): PhoneNumberVisibilityRepository

    @Binds
    fun idVisibilityRepository(repository: DataStoreIdVisibilityRepository): IdVisibilityRepository

    @Binds
    fun incognitoKeyboardRepository(repository: DataStoreIncognitoKeyboardRepository): IncognitoKeyboardRepository

    @Binds
    fun cleanLinksRepository(repository: DataStoreCleanLinksRepository): CleanLinksRepository

    @Binds
    fun sharePhoneNumberRepository(repository: DataStoreSharePhoneNumberRepository): SharePhoneNumberRepository

    @Binds
    fun directShareRepository(repository: DataStoreDirectShareRepository): DirectShareRepository

    @Binds
    fun declinedBirthdaysRepository(repository: DataStoreDeclinedBirthdaysRepository): DeclinedBirthdaysRepository

    @Binds
    fun aiEditorConsentRepository(repository: DataStoreAiEditorConsentRepository): AiEditorConsentRepository
}
