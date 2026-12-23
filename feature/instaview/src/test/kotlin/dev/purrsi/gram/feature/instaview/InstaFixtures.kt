package dev.purrsi.gram.feature.instaview

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AvailableReactions
import dev.purrsi.gram.core.domain.model.BasicGroup
import dev.purrsi.gram.core.domain.model.Birthdate
import dev.purrsi.gram.core.domain.model.Bookmark
import dev.purrsi.gram.core.domain.model.BookmarkTag
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatAbilities
import dev.purrsi.gram.core.domain.model.ChatFolder
import dev.purrsi.gram.core.domain.model.ChatHistory
import dev.purrsi.gram.core.domain.model.ChatInvite
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ChatMemberStatus
import dev.purrsi.gram.core.domain.model.ChatPermissions
import dev.purrsi.gram.core.domain.model.ChatPosition
import dev.purrsi.gram.core.domain.model.ChatReportResult
import dev.purrsi.gram.core.domain.model.ChatType
import dev.purrsi.gram.core.domain.model.DeleteChatAction
import dev.purrsi.gram.core.domain.model.DeleteChatOptions
import dev.purrsi.gram.core.domain.model.DirectMessagesChat
import dev.purrsi.gram.core.domain.model.FileRef
import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.ForwardOptions
import dev.purrsi.gram.core.domain.model.InteractionInfo
import dev.purrsi.gram.core.domain.model.JoinResult
import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.domain.model.MessageLink
import dev.purrsi.gram.core.domain.model.MessageProperties
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.model.MessageTopic
import dev.purrsi.gram.core.domain.model.Photo
import dev.purrsi.gram.core.domain.model.PhotoSize
import dev.purrsi.gram.core.domain.model.Reaction
import dev.purrsi.gram.core.domain.model.ReactionType
import dev.purrsi.gram.core.domain.model.ReplyTarget
import dev.purrsi.gram.core.domain.model.ReportOptionId
import dev.purrsi.gram.core.domain.model.SendOptions
import dev.purrsi.gram.core.domain.model.Sticker
import dev.purrsi.gram.core.domain.model.Supergroup
import dev.purrsi.gram.core.domain.model.Thumbnail
import dev.purrsi.gram.core.domain.model.ThumbnailFormat
import dev.purrsi.gram.core.domain.model.UnreadChatCount
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.model.UserFullInfo
import dev.purrsi.gram.core.domain.model.UserProfilePhotosPage
import dev.purrsi.gram.core.domain.model.UserStatus
import dev.purrsi.gram.core.domain.model.UserType
import dev.purrsi.gram.core.domain.model.Video
import dev.purrsi.gram.core.domain.repository.BookmarkRepository
import dev.purrsi.gram.core.domain.repository.ChatJoinRepository
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.GroupRepository
import dev.purrsi.gram.core.domain.repository.MessageActionRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import dev.purrsi.gram.core.domain.repository.UserProfileRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.collections.immutable.toPersistentMap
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

/** The channels' membership: Purrsi News is joined; Orbital Mechanics Weekly is not — a suggestion in the feed. */
internal class FakeGroupRepository : GroupRepository {
    private val supers: ImmutableMap<Long, Supergroup> =
        persistentMapOf(
            7L to fixtureSupergroup(7, isMember = true),
            9L to fixtureSupergroup(9, isMember = false),
            11L to fixtureSupergroup(11, isMember = true),
            13L to fixtureSupergroup(13, isMember = true),
            17L to fixtureSupergroup(17, isMember = true),
            19L to fixtureSupergroup(19, isMember = true),
        )

    override val basicGroups: Flow<ImmutableMap<Long, BasicGroup>> = flowOf(persistentMapOf())

    override fun basicGroup(id: Long): Flow<BasicGroup?> = flowOf(null)

    override val supergroups: Flow<ImmutableMap<Long, Supergroup>> = flowOf(supers)

    override fun supergroup(id: Long): Flow<Supergroup?> = flowOf(supers[id])
}

/** A joined (or not) channel behind one of [InstaFixtures.chats]' supergroup chats. */
private fun fixtureSupergroup(
    id: Long,
    isMember: Boolean,
): Supergroup =
    Supergroup(
        id = id,
        usernames = persistentListOf(),
        memberCount = 40,
        status = if (isMember) ChatMemberStatus.Member else ChatMemberStatus.Left,
        isChannel = true,
        isForum = false,
        isVerified = false,
        isScam = false,
        isFake = false,
    )

/** Joins succeed — the «دنبال‌کردن» pill's work in tests. */
internal class FakeChatJoinRepository : ChatJoinRepository {
    override suspend fun checkInvite(inviteLink: String): Outcome<ChatInvite> = Outcome.Failure(DomainError.NotFound)

    override suspend fun joinByInvite(inviteLink: String): Outcome<JoinResult> = Outcome.Success(JoinResult.RequestSent)

    override suspend fun join(chatId: Long): Outcome<JoinResult> = Outcome.Success(JoinResult.Joined(chatId))

    override suspend fun directMessagesChat(supergroupId: Long): Outcome<DirectMessagesChat> =
        Outcome.Failure(DomainError.NotFound)
}

/** The signed-in user of the shell's screenshot tests: enough for the profile tab to draw their identity. */
internal class FakeUserRepository(
    private val extra: Map<Long, User> = emptyMap(),
) : UserRepository {
    override val myUserId: MutableStateFlow<Long?> = MutableStateFlow(ME_ID)

    override val users: Flow<ImmutableMap<Long, User>> = flowOf((extra + (ME_ID to me())).toPersistentMap())

    override fun user(id: Long): Flow<User?> = flowOf(knownUser(id))

    override suspend fun getUser(id: Long): Outcome<User> =
        knownUser(id)?.let { Outcome.Success(it) } ?: Outcome.Failure(DomainError.NotFound)

    override fun knownUser(id: Long): User? = extra[id] ?: if (id == ME_ID) me() else null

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

/** A comment author of the post detail's thread, as their row draws them. */
internal fun fixtureUser(
    id: Long,
    first: String,
    last: String,
): User =
    User(
        id = id,
        firstName = first,
        lastName = last,
        usernames = persistentListOf(),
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

/** The demo post of the post detail page and the share sheet: the approved mock's card. */
internal fun demoPost(): InstaPost =
    InstaPost(
        chatId = DEMO_CHAT_ID,
        messageId = DEMO_POST_ID,
        title = "کافهٔ ریحان",
        photo = null,
        caption = "حس خوب یعنی یک فنجون چای در سکوت",
        likeCount = 1_240,
        commentCount = 3,
        forwardCount = 8,
        viewCount = 12_000,
        time = MESSAGE_DATE - 3_600,
        isVideo = false,
        thumbFileId = 71,
        photoRatio = 1080f / 660f,
        saveCount = 5,
    )

/** The demo post's comment authors. */
internal fun demoCommentUsers(): Map<Long, User> =
    mapOf(
        11L to fixtureUser(11, "سارا", "محمدی"),
        12L to fixtureUser(12, "Ali", "Ahmadi"),
        13L to fixtureUser(13, "نگار", ""),
    )

/** The demo post's comment thread (the newest first), as the messenger serves it. */
internal fun demoThread(): ChatHistory =
    ChatHistory(
        messages =
            persistentListOf(
                InstaFixtures
                    .message(DEMO_CHAT_ID, id = 303, text = "ترکیب رنگا محشره", date = MESSAGE_DATE - 600)
                    .copy(sender = MessageSender.User(13), interactionInfo = demoReactions(5)),
                InstaFixtures
                    .message(DEMO_CHAT_ID, id = 302, text = "عاشق این حسم", date = MESSAGE_DATE - 1_800)
                    .copy(sender = MessageSender.User(12), interactionInfo = demoReactions(0)),
                InstaFixtures
                    .message(DEMO_CHAT_ID, id = 301, text = "خیلی قشنگه! کجای هرات این؟", date = MESSAGE_DATE - 3_600)
                    .copy(sender = MessageSender.User(11), interactionInfo = demoReactions(12)),
            ),
        reachedStart = true,
    )

/** A comment's hearts: [count] of them, none of them the account's own. */
private fun demoReactions(count: Int) =
    InteractionInfo(
        viewCount = 0,
        forwardCount = 0,
        replyCount = null,
        reactions =
            if (count >
                0
            ) {
                persistentListOf(Reaction(ReactionType.Emoji("❤"), count, isChosen = false))
            } else {
                persistentListOf()
            },
        canGetAddedReactions = false,
    )

/** The chat and message of the demo post. */
internal const val DEMO_CHAT_ID = 3L

internal const val DEMO_POST_ID = 300L

/**
 * The message work as the screenshot tests fake it: every action answers successfully and the history is the one
 * the test hands in (empty by default).
 */
@Suppress("TooManyFunctions") // One function per MessageRepository member; the interface has many.
internal class FakeMessageRepository(
    private val history: ChatHistory = ChatHistory(persistentListOf(), reachedStart = true),
) : MessageRepository {
    override fun history(
        chatId: Long,
        topic: MessageTopic?,
    ): Flow<ChatHistory> = flowOf(history)

    override suspend fun loadOlder(
        chatId: Long,
        topic: MessageTopic?,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun loadNewer(
        chatId: Long,
        topic: MessageTopic?,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun loadAround(
        chatId: Long,
        messageId: Long,
        topic: MessageTopic?,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun loadNewest(
        chatId: Long,
        topic: MessageTopic?,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun prefetchOpening(chatId: Long): Outcome<Unit> = Outcome.Success(Unit)

    override fun holdsHistory(
        chatId: Long,
        topic: MessageTopic?,
    ): Boolean = true

    override suspend fun repliedMessage(
        chatId: Long,
        messageId: Long,
    ): Outcome<Message> = Outcome.Failure(DomainError.NotFound)

    override suspend fun message(
        chatId: Long,
        messageId: Long,
    ): Outcome<Message> = Outcome.Failure(DomainError.NotFound)

    override suspend fun loadFullRichMessage(
        chatId: Long,
        messageId: Long,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override fun trimMemory() = Unit

    override suspend fun sendText(
        chatId: Long,
        text: FormattedText,
        options: SendOptions,
        replyTo: ReplyTarget?,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun setDraft(
        chatId: Long,
        text: FormattedText,
        replyTo: ReplyTarget?,
    ): Outcome<Unit> = Outcome.Success(Unit)
}

/** The message actions as the screenshot tests fake them: every action succeeds. */
@Suppress("TooManyFunctions") // One function per MessageActionRepository member; the interface has many.
internal class FakeMessageActionRepository : MessageActionRepository {
    override suspend fun properties(
        chatId: Long,
        messageId: Long,
    ): Outcome<MessageProperties> = Outcome.Failure(DomainError.NotFound)

    override suspend fun availableReactions(
        chatId: Long,
        messageId: Long,
    ): Outcome<AvailableReactions> = Outcome.Failure(DomainError.NotFound)

    override suspend fun customEmojiStickers(customEmojiIds: List<Long>): Outcome<ImmutableMap<Long, Sticker>> =
        Outcome.Success(persistentMapOf())

    override suspend fun addReaction(
        chatId: Long,
        messageId: Long,
        reaction: ReactionType,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun removeReaction(
        chatId: Long,
        messageId: Long,
        reaction: ReactionType,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun editText(
        chatId: Long,
        messageId: Long,
        text: FormattedText,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun editCaption(
        chatId: Long,
        messageId: Long,
        caption: FormattedText,
        showCaptionAboveMedia: Boolean,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun delete(
        chatId: Long,
        messageIds: List<Long>,
        forEveryone: Boolean,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun pin(
        chatId: Long,
        messageId: Long,
        onlyForSelf: Boolean,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun unpin(
        chatId: Long,
        messageId: Long,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun resend(
        chatId: Long,
        messageIds: List<Long>,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun forward(
        fromChatId: Long,
        messageIds: List<Long>,
        toChatId: Long,
        comment: FormattedText?,
        options: ForwardOptions,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun report(
        chatId: Long,
        messageIds: List<Long>,
        option: ReportOptionId,
        text: String,
    ): Outcome<ChatReportResult> = Outcome.Failure(DomainError.NotFound)

    override suspend fun messageLink(
        chatId: Long,
        messageId: Long,
        forAlbum: Boolean,
        inThread: Boolean,
    ): Outcome<MessageLink> = Outcome.Success(MessageLink("https://t.me/c/$chatId/$messageId", isPublic = false))
}

/** The bookmarks as the screenshot tests fake them: nothing is saved, every save succeeds. */
internal class FakeBookmarkRepository(
    private val items: ImmutableList<Bookmark> = persistentListOf(),
) : BookmarkRepository {
    override val bookmarks: Flow<ImmutableList<Bookmark>> = flowOf(items)

    override val tags: Flow<ImmutableList<BookmarkTag>> = flowOf(persistentListOf())

    override fun bookmark(
        chatId: Long,
        messageId: Long,
    ): Flow<Bookmark?> = flowOf(null)

    override suspend fun save(bookmark: Bookmark): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun remove(
        chatId: Long,
        messageId: Long,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun addTag(
        name: String,
        color: Int,
    ): Outcome<BookmarkTag> = Outcome.Failure(DomainError.NotFound)

    override suspend fun updateTag(tag: BookmarkTag): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun removeTag(id: Long): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun reorderTags(ids: List<Long>): Outcome<Unit> = Outcome.Success(Unit)
}
