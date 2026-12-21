package dev.purrsi.gram.feature.instaview

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatAbilities
import dev.purrsi.gram.core.domain.model.ChatFolder
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ChatPermissions
import dev.purrsi.gram.core.domain.model.ChatPosition
import dev.purrsi.gram.core.domain.model.ChatType
import dev.purrsi.gram.core.domain.model.DeleteChatAction
import dev.purrsi.gram.core.domain.model.DeleteChatOptions
import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.model.MessageTopic
import dev.purrsi.gram.core.domain.model.UnreadChatCount
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Domain models and repository fakes for the shell's screenshot tests: a small chat list with a draft, a mention and
 * a silenced channel, enough for every tab to draw its real rows (`docs/INSTAVIEW.md` §5).
 */
internal object InstaFixtures {
    fun text(text: String) = FormattedText(text, persistentListOf())

    fun chat(
        id: Long,
        type: ChatType = ChatType.Private(userId = id),
        title: String = "Chat $id",
        lastMessage: Message? = null,
        unreadCount: Int = 0,
        unreadMentionCount: Int = 0,
        isMuted: Boolean = false,
    ) = Chat(
        id = id,
        type = type,
        title = title,
        photo = null,
        lastMessage = lastMessage,
        positions = persistentListOf(ChatPosition(ChatListType.Main, order = 1000L - id, isPinned = false)),
        unreadCount = unreadCount,
        unreadMentionCount = unreadMentionCount,
        unreadReactionCount = 0,
        lastReadInboxMessageId = 0,
        lastReadOutboxMessageId = 0,
        isMarkedAsUnread = false,
        isMuted = isMuted,
        draft = null,
        hasProtectedContent = false,
        messageAutoDeleteTime = 0,
        permissions = ChatPermissions.All,
        lists = setOf(ChatListType.Main).toImmutableSet(),
    )

    fun message(
        chatId: Long,
        id: Long = 10,
        text: String = "Hello",
        isChannelPost: Boolean = false,
    ) = Message(
        id = id,
        chatId = chatId,
        sender = MessageSender.User(chatId),
        date = 1_766_120_000L,
        editDate = 0,
        isOutgoing = false,
        sendingState = null,
        isPinned = false,
        isChannelPost = isChannelPost,
        containsUnreadMention = false,
        mediaAlbumId = 0,
        authorSignature = "",
        viaBotUserId = 0,
        replyTo = null,
        forwardInfo = null,
        interactionInfo = null,
        selfDestruct = null,
        content = MessageContent.Text(text(text), linkPreview = null),
    )

    /** The shell's demo chats: Ada typing a reply, a channel's post, a silenced group with a draft. */
    val chats: List<Chat>
        get() =
            listOf(
                chat(
                    id = 1,
                    title = "Ada Lovelace",
                    lastMessage = message(1, text = "The new punch cards arrived"),
                    unreadCount = 3,
                ),
                chat(
                    id = 2,
                    type = ChatType.Supergroup(supergroupId = 7, isChannel = true),
                    title = "Purrsi News",
                    lastMessage = message(2, text = "Issue 42: transfer orbits explained", isChannelPost = true),
                    unreadCount = 12,
                ),
                chat(
                    id = 3,
                    title = "Grace Hopper",
                    lastMessage = message(3, text = "Found the moth in relay 70"),
                    unreadMentionCount = 1,
                ),
                chat(
                    id = 4,
                    title = "Orbital Mechanics Weekly",
                    lastMessage = message(4, text = "Launch window opens Friday"),
                    isMuted = true,
                ),
            )
}

/** The chats of [InstaFixtures], as a repository the shell's view-models can read. */
internal class FakeChatRepository(
    private val chats: List<Chat> = InstaFixtures.chats,
) : ChatRepository {
    private val lists = MutableStateFlow(mapOf(ChatListType.Main to chats))

    override fun chatList(list: ChatListType): Flow<ImmutableList<Chat>> =
        lists.map { it[list].orEmpty().toImmutableList() }

    override suspend fun loadChats(
        list: ChatListType,
        limit: Int,
    ): Outcome<Boolean> = Outcome.Success(false)

    override val folders: Flow<ImmutableList<ChatFolder>> = flowOf(persistentListOf())

    override val mainChatListPosition: Flow<Int> = flowOf(0)

    override fun chat(id: Long): Flow<Chat?> = flowOf(chats.firstOrNull { it.id == id })

    override suspend fun getChat(id: Long): Outcome<Chat> =
        chats.firstOrNull { it.id == id }?.let { Outcome.Success(it) } ?: Outcome.Failure(DomainError.NotFound)

    override suspend fun privateChat(userId: Long): Outcome<Chat> =
        chats.firstOrNull { it.type is ChatType.Private && it.type.userId == userId }?.let {
            Outcome.Success(it)
        } ?: Outcome.Failure(DomainError.NotFound)

    override fun unreadChatCount(list: ChatListType): Flow<UnreadChatCount> = flowOf(UnreadChatCount.None)

    override suspend fun setPinned(
        chatId: Long,
        list: ChatListType,
        isPinned: Boolean,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun setMuted(
        chatId: Long,
        isMuted: Boolean,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun setArchived(
        chatId: Long,
        isArchived: Boolean,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun markAsRead(chatId: Long): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun markAsUnread(chatId: Long): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun deleteOptions(chatId: Long): Outcome<DeleteChatOptions> =
        Outcome.Success(DeleteChatOptions(DeleteChatAction.Delete, canDeleteForEveryone = false))

    override suspend fun abilities(chatId: Long): Outcome<ChatAbilities> = Outcome.Failure(DomainError.NotFound)

    override suspend fun deleteChat(
        chatId: Long,
        forEveryone: Boolean,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun openChat(chatId: Long): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun closeChat(chatId: Long): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun viewMessages(
        chatId: Long,
        messageIds: List<Long>,
        topic: MessageTopic?,
    ): Outcome<Unit> = Outcome.Success(Unit)
}

/** No signed-in user: the profile tab draws its empty state. */
internal class FakeUserRepository : UserRepository {
    override val myUserId: MutableStateFlow<Long?> = MutableStateFlow(null)

    override val users: Flow<ImmutableMap<Long, User>> = flowOf(persistentMapOf())

    override fun user(id: Long): Flow<User?> = flowOf(null)

    override suspend fun getUser(id: Long): Outcome<User> = Outcome.Failure(DomainError.NotFound)
}
