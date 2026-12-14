package dev.purrsi.gram.di

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.DownloadPriority
import dev.purrsi.gram.core.domain.model.FileState
import dev.purrsi.gram.core.domain.model.FileUpload
import dev.purrsi.gram.core.domain.repository.AccountGraphs
import dev.purrsi.gram.core.domain.repository.FileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * The files of whichever account is active at each call (`docs/adr/0031-multiple-accounts.md`), for app-wide
 * singletons that outlive an account switch, where an injected [FileRepository] would stay the first account's.
 */
internal class ActiveAccountFiles(
    private val graphs: AccountGraphs,
) : FileRepository {
    private val active: FileRepository? get() = graphs.repositories(graphs.activeSlot.value)?.fileRepository()

    override fun observe(fileId: Int): Flow<FileState> = active?.observe(fileId) ?: emptyFlow()

    override fun observeUpload(fileId: Int): Flow<FileUpload> = active?.observeUpload(fileId) ?: emptyFlow()

    override suspend fun download(
        fileId: Int,
        priority: DownloadPriority,
    ): Outcome<Unit> = active?.download(fileId, priority) ?: NO_ACCOUNT

    override suspend fun cancelDownload(fileId: Int): Outcome<Unit> = active?.cancelDownload(fileId) ?: NO_ACCOUNT

    override suspend fun pauseDownload(fileId: Int): Outcome<Unit> = active?.pauseDownload(fileId) ?: NO_ACCOUNT

    override suspend fun cancelShownDownload(fileId: Int): Outcome<Unit> =
        active?.cancelShownDownload(fileId) ?: NO_ACCOUNT

    private companion object {
        val NO_ACCOUNT = Outcome.Failure(DomainError.NotFound)
    }
}
