package dev.purrsi.gram.feature.settings.ui.backup

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.domain.model.BackupFileInfo
import dev.purrsi.gram.core.domain.model.BackupFrequency
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import java.time.Instant

private val LastBackup =
    BackupFileInfo(
        document = "content://tree/backups/1",
        name = "Purrsi backup 2026-11-18.pgbackup",
        modifiedAt = Instant.parse("2026-11-18T10:00:00Z"),
        sizeBytes = 18_432,
    )

@Composable
private fun Sample(state: BackupUiState) {
    PurrsiPreview { BackupScreen(state = state, onEvent = {}, onPickFolder = {}, onPickFile = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun BackupLoadingPreview() = Sample(BackupUiState.Loading)

@PurrsiPreviews
@Composable
private fun BackupNoFolderPreview() = Sample(BackupUiState.Content())

/** A folder just picked: weekly backups chosen, waiting for the first backup with a password. */
@PurrsiPreviews
@Composable
private fun BackupNoBackupYetPreview() =
    Sample(BackupUiState.Content(folderName = "Backups", automatic = BackupFrequency.Weekly))

@PurrsiPreviews
@Composable
private fun BackupContentPreview() =
    Sample(
        BackupUiState.Content(
            folderName = "Backups",
            lastBackup = LastBackup,
            automatic = BackupFrequency.Weekly,
            automaticReady = true,
        ),
    )

@PurrsiPreviews
@Composable
private fun BackupAutomaticOffPreview() =
    Sample(BackupUiState.Content(folderName = "Backups", lastBackup = LastBackup, automatic = BackupFrequency.Off))

@PurrsiPreviews
@Composable
private fun BackupBackingUpPreview() =
    Sample(BackupUiState.Content(folderName = "Backups", lastBackup = LastBackup, backingUp = true))
