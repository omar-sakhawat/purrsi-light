package dev.purrsi.gram.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.background.BackgroundConnection
import dev.purrsi.gram.background.FirebasePushConnection
import dev.purrsi.gram.core.domain.model.PushDelivery
import dev.purrsi.gram.core.domain.repository.PushTokenSource
import dev.purrsi.gram.push.FirebasePushTokenSource

/**
 * How new messages reach the `gms` flavor in the background: Firebase Cloud Messaging
 * (`docs/adr/0004-push-delivery.md`), so Settings → Notifications offers no "Keep connected". The push service is FCM
 * ([FirebasePushTokenSource]); `foss` binds none, so core:data's `Optional<PushTokenSource>` stays empty there.
 */
@Module
@InstallIn(SingletonComponent::class)
interface PushDeliveryModule {
    @Binds
    fun backgroundConnection(connection: FirebasePushConnection): BackgroundConnection

    @Binds
    fun pushTokenSource(source: FirebasePushTokenSource): PushTokenSource

    companion object {
        @Provides
        fun pushDelivery(): PushDelivery = PushDelivery.Firebase
    }
}
