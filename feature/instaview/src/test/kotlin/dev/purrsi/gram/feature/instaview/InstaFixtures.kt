package dev.purrsi.gram.feature.instaview

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.Birthdate
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatAbilities
import dev.purrsi.gram.core.domain.model.ChatFolder
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ChatPermissions
import dev.purrsi.gram.core.domain.model.ChatPosition
import dev.purrsi.gram.core.domain.model.ChatType
import dev.purrsi.gram.core.domain.model.DeleteChatAction
import dev.purrsi.gram.core.domain.model.DeleteChatOptions
import dev.purrsi.gram.core.domain.model.FileRef
import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.InteractionInfo
import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.model.MessageTopic
import dev.purrsi.gram.core.domain.model.Photo
import dev.purrsi.gram.core.domain.model.PhotoSize
import dev.purrsi.gram.core.domain.model.Reaction
import dev.purrsi.gram.core.domain.model.ReactionType
import dev.purrsi.gram.core.domain.model.Thumbnail
import dev.purrsi.gram.core.domain.model.ThumbnailFormat
import dev.purrsi.gram.core.domain.model.UnreadChatCount
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.model.UserFullInfo
import dev.purrsi.gram.core.domain.model.UserProfilePhotosPage
import dev.purrsi.gram.core.domain.model.UserStatus
import dev.purrsi.gram.core.domain.model.UserType
import dev.purrsi.gram.core.domain.model.Video
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.UserProfileRepository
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
        id: Long = chatId,
        text: String = "Hello",
        isChannelPost: Boolean = false,
        isOutgoing: Boolean = false,
        content: MessageContent? = null,
        interactionInfo: InteractionInfo? = null,
        date: Long = MESSAGE_DATE,
    ) = Message(
        id = id,
        chatId = chatId,
        sender = MessageSender.User(chatId),
        date = date,
        editDate = 0,
        isOutgoing = isOutgoing,
        sendingState = null,
        isPinned = false,
        isChannelPost = isChannelPost,
        containsUnreadMention = false,
        mediaAlbumId = 0,
        authorSignature = "",
        viaBotUserId = 0,
        replyTo = null,
        forwardInfo = null,
        interactionInfo = interactionInfo,
        selfDestruct = null,
        content = content ?: MessageContent.Text(text(text), linkPreview = null),
    )

    /** A wide photo post, as the feed's cards and the profile's grid show them. */
    fun photoContent(
        caption: String,
        width: Int = 1080,
        height: Int = 660,
        fileId: Int = 71,
    ): MessageContent =
        MessageContent.Photo(
            photo =
                Photo(
                    sizes = persistentListOf(PhotoSize("x", width, height, FileRef(id = fileId, size = 4096L))),
                    minithumbnail = null,
                ),
            caption = text(caption),
            hasSpoiler = false,
            isSecret = false,
            showCaptionAboveMedia = false,
        )

    /** A streamable video post, as the reels and the grid show them. */
    fun videoContent(
        caption: String,
        width: Int = 1080,
        height: Int = 1920,
        fileId: Int = 72,
    ): MessageContent =
        MessageContent.Video(
            video =
                Video(
                    duration = 30,
                    width = width,
                    height = height,
                    minithumbnail = null,
                    thumbnail = Thumbnail(ThumbnailFormat.Jpeg, width, height, FileRef(id = fileId, size = 2048L)),
                    supportsStreaming = true,
                    file = FileRef(id = fileId + 1, size = 8192L),
                ),
            caption = text(caption),
            hasSpoiler = false,
            isSecret = false,
            showCaptionAboveMedia = false,
        )

    /** A post's real counts: views, replies and likes, as the messenger knows them. */
    fun counts(
        views: Int,
        replies: Int? = null,
        likes: Int = 0,
    ) = InteractionInfo(
        viewCount = views,
        forwardCount = 0,
        replyCount = replies,
        reactions =
            if (likes > 0) {
                persistentListOf(Reaction(ReactionType.Emoji("❤"), likes, isChosen = false))
            } else {
                persistentListOf()
            },
    )

    /** The shell's demo chats: media posts for the feed, reels and grid, unread chats for the inbox's dots. */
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
                    lastMessage =
                        message(
                            2,
                            isChannelPost = true,
                            content = photoContent("Issue 42: transfer orbits explained", fileId = 102),
                            interactionInfo = counts(views = 1250, replies = 48, likes = 350),
                            date = MESSAGE_DATE - 3_600,
                        ),
                    unreadCount = 12,
                ),
                chat(
                    id = 3,
                    title = "Grace Hopper",
                    lastMessage = message(3, text = "Found the moth in relay 70", date = MESSAGE_DATE - 90_000),
                    unreadMentionCount = 1,
                ),
                chat(
                    id = 4,
                    type = ChatType.Supergroup(supergroupId = 9, isChannel = true),
                    title = "Orbital Mechanics Weekly",
                    lastMessage =
                        message(
                            4,
                            isChannelPost = true,
                            content = videoContent("Launch window opens Friday", fileId = 104),
                            interactionInfo = counts(views = 121_600, replies = 12, likes = 3_500),
                            date = MESSAGE_DATE - 86_400,
                        ),
                    isMuted = true,
                ),
                chat(
                    id = 5,
                    title = "فاطمه احمدی",
                    lastMessage =
                        message(
                            5,
                            text = "ممنون از شما",
                            isOutgoing = true,
                            content = photoContent("عکس من تو طبیعت گردی ثبت شده", fileId = 105),
                            interactionInfo = counts(views = 227, likes = 21),
                            date = MESSAGE_DATE - 259_200,
                        ),
                ),
                chat(
                    id = 6,
                    type = ChatType.Supergroup(supergroupId = 11, isChannel = true),
                    title = "Photo Walks",
                    lastMessage =
                        message(
                            6,
                            isChannelPost = true,
                            isOutgoing = true,
                            content = photoContent("Golden hour over the old city", fileId = 106),
                            interactionInfo = counts(views = 194, likes = 18),
                            date = MESSAGE_DATE - 400_000,
                        ),
                ),
                chat(
                    id = 7,
                    type = ChatType.Supergroup(supergroupId = 13, isChannel = true),
                    title = "Cafe Notes",
                    lastMessage =
                        message(
                            7,
                            isChannelPost = true,
                            isOutgoing = true,
                            content = photoContent("The usual corner table", fileId = 107),
                            interactionInfo = counts(views = 251, likes = 31),
                            date = MESSAGE_DATE - 500_000,
                        ),
                ),
                chat(
                    id = 8,
                    type = ChatType.Supergroup(supergroupId = 17, isChannel = true),
                    title = "Book Swap",
                    lastMessage =
                        message(
                            8,
                            isChannelPost = true,
                            isOutgoing = true,
                            content = photoContent("This month's shelf", fileId = 108),
                            interactionInfo = counts(views = 94, likes = 9),
                            date = MESSAGE_DATE - 600_000,
                        ),
                ),
                chat(
                    id = 9,
                    type = ChatType.Supergroup(supergroupId = 19, isChannel = true),
                    title = "Trail Diaries",
                    lastMessage =
                        message(
                            9,
                            isChannelPost = true,
                            isOutgoing = true,
                            content = videoContent("The ridge above the valley", fileId = 109),
                            interactionInfo = counts(views = 424, likes = 44),
                            date = MESSAGE_DATE - 700_000,
                        ),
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
        chats.firstOrNull { (it.type as? ChatType.Private)?.userId == userId }?.let {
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

/** The signed-in user of the shell's screenshot tests: enough for the profile tab to draw their identity. */
internal class FakeUserRepository : UserRepository {
    override val myUserId: MutableStateFlow<Long?> = MutableStateFlow(ME_ID)

    override val users: Flow<ImmutableMap<Long, User>> = flowOf(persistentMapOf(ME_ID to me()))

    override fun user(id: Long): Flow<User?> = flowOf(if (id == ME_ID) me() else null)

    override suspend fun getUser(id: Long): Outcome<User> =
        if (id == ME_ID) Outcome.Success(me()) else Outcome.Failure(DomainError.NotFound)

    private fun me() =
        User(
            id = ME_ID,
            firstName = "Omar",
            lastName = "Noorzay",
            usernames = persistentListOf("purrsi_gram"),
            phoneNumber = "",
            status = UserStatus.Empty,
            profilePhoto = null,
            isVerified = false,
            isScam = false,
            isFake = false,
            isPremium = false,
            isContact = false,
            isMutualContact = false,
            isSupport = false,
            type = UserType.Regular,
            haveAccess = true,
        )
}

/** The signed-in user's full info: their bio, as the profile tab shows it. */
internal class FakeUserProfileRepository : UserProfileRepository {
    override fun fullInfo(userId: Long): Flow<Outcome<UserFullInfo>> =
        flowOf(
            Outcome.Success(
                UserFullInfo(
                    bio = InstaFixtures.text("علاقه مند به عکاسی و طبیعت گردی ❤"),
                    birthdate = null,
                    isBlocked = false,
                    botDescription = null,
                    groupsInCommon = 0,
                ),
            ),
        )

    override suspend fun setNote(
        userId: Long,
        note: String,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun suggestBirthdate(
        userId: Long,
        birthdate: Birthdate,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun profilePhotos(
        userId: Long,
        offset: Int,
        limit: Int,
    ): Outcome<UserProfilePhotosPage> = Outcome.Failure(DomainError.NotFound)
}

/** The id of [FakeUserRepository]'s signed-in user. */
internal const val ME_ID = 1L

/** The fixed clock the fixtures' message dates sit around: 2025-12-19 14:13:20 UTC. */
internal const val MESSAGE_DATE = 1_766_120_000L

/** How far past [MESSAGE_DATE] the screenshot clock sits, so relative times stay put across recordings. */
internal const val CLOCK_OFFSET = 7_200L
