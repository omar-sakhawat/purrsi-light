package dev.purrsi.gram.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.background.BackgroundConnection
import dev.purrsi.gram.background.FossBackgroundConnection
import dev.purrsi.gram.background.KeepConnectedController
import dev.purrsi.gram.core.domain.model.PushDelivery
import dev.purrsi.gram.core.domain.repository.PushDistributors
import dev.purrsi.gram.core.domain.repository.UnifiedPushTester
import dev.purrsi.gram.push.AndroidDistributorChannel
import dev.purrsi.gram.push.AndroidPushDistributors
import dev.purrsi.gram.push.DistributorChannel
import dev.purrsi.gram.push.KeystorePrivateKeyCipher
import dev.purrsi.gram.push.PrivateKeyCipher
import dev.purrsi.gram.push.UnifiedPushTest

/**
 * How new messages reach the `foss` flavor in the background: TDLib's own connection, which "Keep connected"
 * ([KeepConnectedController]) may keep open (`docs/adr/0003-keep-connected-foreground-service.md`), and UnifiedPush
 * (`docs/adr/0043-unifiedpush-for-foss.md`), both started by [FossBackgroundConnection].
 */
@Module
@InstallIn(SingletonComponent::class)
interface PushDeliveryModule {
    @Binds
    fun backgroundConnection(connection: FossBackgroundConnection): BackgroundConnection

    /** UnifiedPush's Web Push keys are kept encrypted by a Keystore key (`docs/adr/0043-unifiedpush-for-foss.md`). */
    @Binds
    fun privateKeyCipher(cipher: KeystorePrivateKeyCipher): PrivateKeyCipher

    /** The distributor apps, through Android's broadcasts. */
    @Binds
    fun distributorChannel(channel: AndroidDistributorChannel): DistributorChannel

    /** The distributors the switch in Settings → Notifications offers. */
    @Binds
    fun pushDistributors(distributors: AndroidPushDistributors): PushDistributors

    /** The test push in Settings → Notifications, the one call to a server that isn't Telegram's (ADR 0043). */
    @Binds
    fun unifiedPushTester(test: UnifiedPushTest): UnifiedPushTester

    companion object {
        @Provides
        fun pushDelivery(): PushDelivery = PushDelivery.TdlibConnection
    }
}
