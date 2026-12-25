package dev.purrsi.gram.feature.chat.ui.premiumemoji

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.repository.CustomEmojiRepository
import dev.purrsi.gram.feature.chat.ui.PremiumEmojiEvent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The free premium-emoji sheet (the owner's 2026-12-23 decision, after researching @PostBot): whether it shows, and
 * the gallery's premium emoji asked from the [CustomEmojiRepository] once it opens, so their real animations load.
 * Anyone may view custom emoji, free accounts included.
 */
@HiltViewModel
internal class PremiumEmojiViewModel
    @Inject
    constructor(
        private val customEmoji: CustomEmojiRepository,
    ) : ViewModel() {
        private val showing = MutableStateFlow(false)

        /** The sheet while it shows, else false. */
        val sheet: StateFlow<Boolean> = showing

        fun onEvent(event: PremiumEmojiEvent) {
            showing.value = event is PremiumEmojiEvent.Open
            if (showing.value) loadGallery()
        }

        /** Asks for every gallery emoji's picture; what fails keeps its plain emoji. */
        private fun loadGallery() {
            viewModelScope.launch {
                customEmoji.load(PREMIUM_EMOJI_GALLERY.map { it.customEmojiId })
            }
        }
    }

/**
 * The gallery the free premium-emoji sheet offers (the owner's 2026-12-23 decision, after researching @PostBot): 46
 * well-known premium emoji from public packs, with their real custom emoji ids, so the sheet shows the actual
 * animations. Anyone may view custom emoji — sending them needs Telegram Premium, which is what the sheet's bot route
 * is for.
 */
internal val PREMIUM_EMOJI_GALLERY: ImmutableList<PremiumEmojiOption> =
    persistentListOf(
        PremiumEmojiOption(5316802593391916971L, "❤️"),
        PremiumEmojiOption(5316924123786524990L, "🔥"),
        PremiumEmojiOption(5319164206929426020L, "👍"),
        PremiumEmojiOption(5436040291507247633L, "🎉"),
        PremiumEmojiOption(4920369071792325179L, "😂"),
        PremiumEmojiOption(4920678833423647684L, "🥰"),
        PremiumEmojiOption(5372886001465170842L, "😍"),
        PremiumEmojiOption(4920593037156942705L, "😎"),
        PremiumEmojiOption(4920402310544228989L, "🤩"),
        PremiumEmojiOption(5188208446461188962L, "💯"),
        PremiumEmojiOption(5316977222467206948L, "🙏"),
        PremiumEmojiOption(5471921242866981303L, "👏"),
        PremiumEmojiOption(5316595051982239381L, "💪"),
        PremiumEmojiOption(5357080225463149588L, "🤝"),
        PremiumEmojiOption(5190661263629243818L, "💐"),
        PremiumEmojiOption(5440911110838425969L, "🌹"),
        PremiumEmojiOption(5199749070830197566L, "🎁"),
        PremiumEmojiOption(5370999492914976897L, "🎂"),
        PremiumEmojiOption(5319201848022808495L, "✨"),
        PremiumEmojiOption(5319070993254201336L, "⚡️"),
        PremiumEmojiOption(5316990468146346495L, "💙"),
        PremiumEmojiOption(5316643215745498571L, "💜"),
        PremiumEmojiOption(5449380056201697322L, "💚"),
        PremiumEmojiOption(5449366943666543715L, "💛"),
        PremiumEmojiOption(5449599833973203438L, "🧡"),
        PremiumEmojiOption(5449692618151695997L, "🖤"),
        PremiumEmojiOption(5451714942157724312L, "🤍"),
        PremiumEmojiOption(5316653334688446735L, "✅"),
        PremiumEmojiOption(5465665476971471368L, "❌"),
        PremiumEmojiOption(5467928559664242360L, "❗️"),
        PremiumEmojiOption(5316738057213327417L, "❓"),
        PremiumEmojiOption(5316637280100693932L, "💡"),
        PremiumEmojiOption(5316773525053258010L, "🔔"),
        PremiumEmojiOption(5316631095347788915L, "🎵"),
        PremiumEmojiOption(5316728625465146646L, "🎮"),
        PremiumEmojiOption(5409008750893734809L, "🏆"),
        PremiumEmojiOption(5467406098367521267L, "👑"),
        PremiumEmojiOption(5471952986970267163L, "💎"),
        PremiumEmojiOption(5316571734604790521L, "🚀"),
        PremiumEmojiOption(5316828569354123789L, "🌈"),
        PremiumEmojiOption(5318861536289108970L, "☀️"),
        PremiumEmojiOption(5316710702566619149L, "🌙"),
        PremiumEmojiOption(5287571024500498635L, "☁️"),
        PremiumEmojiOption(5395325195542078574L, "🍀"),
        PremiumEmojiOption(5440354006335495210L, "🌸"),
        PremiumEmojiOption(5316790180936431490L, "🦋"),
    )
