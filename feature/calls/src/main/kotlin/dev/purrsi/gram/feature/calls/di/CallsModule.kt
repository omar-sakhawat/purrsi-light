package dev.purrsi.gram.feature.calls.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.feature.calls.CallClock
import dev.purrsi.gram.feature.calls.CallForeground
import dev.purrsi.gram.feature.calls.CallTones
import dev.purrsi.gram.feature.calls.CallerNames
import dev.purrsi.gram.feature.calls.ChatTitles
import dev.purrsi.gram.feature.calls.engine.CallEngine
import dev.purrsi.gram.feature.calls.engine.DemoAwareCallEngine
import dev.purrsi.gram.feature.calls.engine.DemoAwareScreenCaptureConsent
import dev.purrsi.gram.feature.calls.engine.ScreenCaptureConsent
import dev.purrsi.gram.feature.calls.service.CallService
import dev.purrsi.gram.feature.calls.service.RepositoryChatTitles
import dev.purrsi.gram.feature.calls.service.RepositoryGroupCallChats
import dev.purrsi.gram.feature.calls.service.SystemCallClock
import dev.purrsi.gram.feature.calls.service.ToneGeneratorCallTones
import dev.purrsi.gram.feature.calls.service.UserCallerNames
import dev.purrsi.gram.feature.calls.system.CallSystem
import dev.purrsi.gram.feature.calls.system.TelecomCallSystem
import dev.purrsi.gram.feature.calls.ui.AndroidCameraAccess
import dev.purrsi.gram.feature.calls.ui.AndroidMicrophoneAccess
import dev.purrsi.gram.feature.calls.ui.CameraAccess
import dev.purrsi.gram.feature.calls.ui.GroupCallChats
import dev.purrsi.gram.feature.calls.ui.MicrophoneAccess

/** The call managers' parts on the device: the engine, Telecom, the service, the tones, the clock and the names. */
@Module
@InstallIn(SingletonComponent::class)
internal interface CallsModule {
    // NTgCalls, or the demo's engine while the demo shows (docs/adr/0034-demo-mode-for-store-review.md).
    @Binds
    fun callEngine(engine: DemoAwareCallEngine): CallEngine

    @Binds
    fun screenCaptureConsent(consent: DemoAwareScreenCaptureConsent): ScreenCaptureConsent

    @Binds
    fun callSystem(system: TelecomCallSystem): CallSystem

    @Binds
    fun callForeground(starter: CallService.Starter): CallForeground

    @Binds
    fun callTones(tones: ToneGeneratorCallTones): CallTones

    @Binds
    fun callerNames(names: UserCallerNames): CallerNames

    @Binds
    fun chatTitles(titles: RepositoryChatTitles): ChatTitles

    @Binds
    fun groupCallChats(chats: RepositoryGroupCallChats): GroupCallChats

    @Binds
    fun microphoneAccess(access: AndroidMicrophoneAccess): MicrophoneAccess

    @Binds
    fun cameraAccess(access: AndroidCameraAccess): CameraAccess

    companion object {
        @Provides
        fun callClock(): CallClock = SystemCallClock
    }
}
