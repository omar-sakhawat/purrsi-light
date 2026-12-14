package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.SavedDownloadsFolder
import kotlinx.coroutines.flow.Flow

/**
 * The folder chosen for "Save to Downloads" ([DownloadsFolderRepository]), kept on this phone and never in a backup: a
 * folder's access is this phone's.
 */
interface DownloadsFolderSettingsRepository {
    /** The chosen folder, null for Download/Purrsi (and when unreadable); then every change. */
    val folder: Flow<SavedDownloadsFolder?>

    /** Keeps [folder], or none; fails with `DomainError.Unknown` if it cannot be written. */
    suspend fun setFolder(folder: SavedDownloadsFolder?): Outcome<Unit>
}
