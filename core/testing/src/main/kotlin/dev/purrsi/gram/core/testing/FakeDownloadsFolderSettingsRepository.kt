package dev.purrsi.gram.core.testing

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.SavedDownloadsFolder
import dev.purrsi.gram.core.domain.repository.DownloadsFolderSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** [DownloadsFolderSettingsRepository] in memory; [failure] makes saving fail. */
class FakeDownloadsFolderSettingsRepository : DownloadsFolderSettingsRepository {
    override val folder = MutableStateFlow<SavedDownloadsFolder?>(null)

    /** What saving fails with; null saves. */
    var failure: DomainError? = null

    override suspend fun setFolder(folder: SavedDownloadsFolder?): Outcome<Unit> {
        failure?.let { return Outcome.Failure(it) }
        this.folder.value = folder
        return Outcome.Success(Unit)
    }
}
