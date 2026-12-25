package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome

/**
 * Joins the parts of one large file that [AttachmentRepository.prepareLargeFile] split into `name.ext.partNofM`
 * documents. The parts are content URIs returned by Android's document picker; every part of the same file must be
 * selected, with one shared base name and one shared total. The merged file is written on this device, without a
 * Telegram upload-size limit, and its path is returned for opening or sharing.
 */
interface MergeFilePartsRepository {
    /**
     * Merges [partUris] in part-number order and returns the merged file's path. Fails with
     * `DomainError.FileUnavailable` when a part is missing, unreadable, or does not belong to the same file.
     */
    suspend fun merge(partUris: List<String>): Outcome<String>
}
