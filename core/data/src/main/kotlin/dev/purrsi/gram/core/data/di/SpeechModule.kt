package dev.purrsi.gram.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.data.speech.AndroidTextSpeaker
import dev.purrsi.gram.core.domain.repository.TextSpeaker

/** Reading text aloud with the device's own speech engine. */
@Module
@InstallIn(SingletonComponent::class)
interface SpeechModule {
    @Binds
    fun textSpeaker(speaker: AndroidTextSpeaker): TextSpeaker
}
