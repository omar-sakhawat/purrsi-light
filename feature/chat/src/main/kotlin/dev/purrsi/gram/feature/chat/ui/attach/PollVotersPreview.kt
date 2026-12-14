package dev.purrsi.gram.feature.chat.ui.attach

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

/** "Who can vote" of a channel's poll, as previews and goldens show it: [voters], with [countries] picked. */
@Composable
internal fun PollVotersSample(
    voters: PollVoters,
    countries: List<String> = emptyList(),
) {
    val editor = remember(voters, countries) { PollEditor(PollDraft(voters = voters, countries = countries)) }
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        LazyColumn { pollVotersItems(PollSheet(isChannel = true), editor) }
    }
}

@PurrsiPreviews
@Composable
private fun PollVotersCountriesPreview() {
    PurrsiPreview { PollVotersSample(PollVoters.Countries, listOf("DE", "FR", "IN")) }
}

@PurrsiPreviews
@Composable
private fun PollVotersNoCountryPreview() {
    PurrsiPreview { PollVotersSample(PollVoters.Countries) }
}
