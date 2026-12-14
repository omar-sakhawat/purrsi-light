package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toInputChecklistTasks
import dev.purrsi.gram.core.domain.model.NewChecklistTask
import dev.purrsi.gram.core.domain.repository.ChecklistRepository
import dev.purrsi.gram.core.tdlib.TdlibClient
import javax.inject.Inject
import org.drinkless.tdlib.TdApi

/**
 * [ChecklistRepository] on `markChecklistTasksAsDone` and `addChecklistTasks`, without a cache: TDLib announces the
 * changed checklist with `updateMessageContent`, which [TdlibMessageRepository]'s windows apply to its message.
 */
@AccountScoped
class TdlibChecklistRepository
    @Inject
    constructor(
        private val client: TdlibClient,
    ) : ChecklistRepository {
        override suspend fun markTasks(
            chatId: Long,
            messageId: Long,
            doneTaskIds: List<Int>,
            notDoneTaskIds: List<Int>,
        ): Outcome<Unit> =
            client
                .request(
                    TdApi.MarkChecklistTasksAsDone(
                        chatId,
                        messageId,
                        doneTaskIds.toIntArray(),
                        notDoneTaskIds.toIntArray(),
                    ),
                ).map {}

        override suspend fun addTasks(
            chatId: Long,
            messageId: Long,
            tasks: List<NewChecklistTask>,
        ): Outcome<Unit> =
            client.request(TdApi.AddChecklistTasks(chatId, messageId, tasks.toInputChecklistTasks())).map {}
    }
