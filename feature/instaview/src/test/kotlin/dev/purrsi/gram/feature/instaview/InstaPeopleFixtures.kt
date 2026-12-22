package dev.purrsi.gram.feature.instaview

import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AddContactResult
import dev.purrsi.gram.core.domain.model.AddedReactionsPage
import dev.purrsi.gram.core.domain.model.Birthdate
import dev.purrsi.gram.core.domain.model.EditableContact
import dev.purrsi.gram.core.domain.model.EditableProfile
import dev.purrsi.gram.core.domain.model.FoundMessage
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.model.MessageViewer
import dev.purrsi.gram.core.domain.model.ProfileLink
import dev.purrsi.gram.core.domain.model.ReactionType
import dev.purrsi.gram.core.domain.model.StoryPostAbility
import dev.purrsi.gram.core.domain.model.StoryPrivacy
import dev.purrsi.gram.core.domain.model.StoryUpload
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.model.UserStatus
import dev.purrsi.gram.core.domain.model.UserType
import dev.purrsi.gram.core.domain.model.UsernameCheck
import dev.purrsi.gram.core.domain.repository.ContactRepository
import dev.purrsi.gram.core.domain.repository.MentionRepository
import dev.purrsi.gram.core.domain.repository.MessageInteractionRepository
import dev.purrsi.gram.core.domain.repository.ProfileRepository
import dev.purrsi.gram.core.domain.repository.StoryPostRepository
import dev.purrsi.gram.feature.instaview.activity.InstaActivityViewModel
import dev.purrsi.gram.feature.instaview.editprofile.InstaEditProfileViewModel
import dev.purrsi.gram.feature.instaview.follows.InstaFollowInteractions
import dev.purrsi.gram.feature.instaview.follows.InstaFollowsViewModel
import dev.purrsi.gram.feature.instaview.likes.InstaLikesViewModel
import dev.purrsi.gram.feature.instaview.settings.InstaSavedViewModel
import dev.purrsi.gram.feature.instaview.settings.InstaSettingsViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.transformWhile

/** Demo people for the people pages: two with handles (one you follow back), one without (the «پیام» pill). */
internal object InstaPeople {
    val maryam =
        User(
            id = 21,
            firstName = "مریم",
            lastName = "احمدی",
            usernames = persistentListOf("maryam"),
            phoneNumber = "",
            status = UserStatus.Empty,
            profilePhoto = null,
            isVerified = false,
            isScam = false,
            isFake = false,
            isPremium = false,
            isContact = true,
            isMutualContact = true,
            isSupport = false,
            type = UserType.Regular,
            haveAccess = true,
        )

    val ali =
        User(
            id = 22,
            firstName = "Ali",
            lastName = "Rahimi",
            usernames = persistentListOf("ali.r"),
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

    val negar =
        User(
            id = 23,
            firstName = "نگار",
            lastName = "",
            usernames = persistentListOf(),
            phoneNumber = "",
            status = UserStatus.Empty,
            profilePhoto = null,
            isVerified = false,
            isScam = false,
            isFake = false,
            isPremium = false,
            isContact = true,
            isMutualContact = true,
            isSupport = false,
            type = UserType.Regular,
            haveAccess = true,
        )

    val all = listOf(maryam, ali, negar)
}

/**
 * The people pages' repository fakes (`docs/INSTAVIEW.md` §5): the demo contacts and likers, a real edit-profile
 * save target, and the account's real mentions — enough for every people page to draw its real rows.
 */
@Suppress("TooManyFunctions")
internal class FakeContactRepository(
    private val list: MutableStateFlow<Outcome<ImmutableList<User>>?> =
        MutableStateFlow(Outcome.Success(InstaPeople.all.toImmutableList())),
) : ContactRepository {
    val following = mutableMapOf<Long, Boolean>()

    override fun contacts(): Flow<Outcome<ImmutableList<User>>> =
        flow {
            list
                .filterNotNull()
                .transformWhile { outcome ->
                    emit(outcome)
                    outcome is Outcome.Success
                }.collect { emit(it) }
        }

    override suspend fun search(query: String): Outcome<ImmutableList<Long>> =
        Outcome.Success(
            InstaPeople.all
                .filter {
                    it.firstName.contains(query, ignoreCase = true) ||
                        it.usernames.any { u ->
                            u.contains(query)
                        }
                }.map { it.id }
                .toImmutableList(),
        )

    override suspend fun addByPhoneNumber(
        phoneNumber: String,
        firstName: String,
        lastName: String,
        sharePhoneNumber: Boolean,
    ): Outcome<AddContactResult> = Outcome.Failure(DomainError.NotFound)

    override suspend fun addByUsername(
        username: String,
        firstName: String,
        lastName: String,
        sharePhoneNumber: Boolean,
    ): Outcome<Long> {
        val id =
            InstaPeople.all.firstOrNull { it.usernames.contains(username) }?.id
                ?: return Outcome.Failure(DomainError.NotFound)
        following[id] = true
        return Outcome.Success(id)
    }

    override suspend fun editableContact(userId: Long): Outcome<EditableContact> = Outcome.Failure(DomainError.NotFound)

    override suspend fun save(
        userId: Long,
        firstName: String,
        lastName: String,
        sharePhoneNumber: Boolean,
        note: String?,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun delete(userId: Long): Outcome<Unit> {
        following[userId] = false
        return Outcome.Success(Unit)
    }

    override suspend fun privateChatId(userId: Long): Outcome<Long> = Outcome.Success(userId)

    override suspend fun inviteLink(): String = "https://t.me/+demo"
}

/** The edit-profile page's real save target: keeps the fields as the test sets them. */
internal class FakeProfileRepository : ProfileRepository {
    override val bioLengthMax: MutableStateFlow<Int> = MutableStateFlow(150)
    var profile =
        EditableProfile(firstName = "Omar", lastName = "Noorzay", username = "omer.noorzay", bio = "سازندهٔ پرسی")

    override suspend fun editableProfile(): Outcome<EditableProfile> = Outcome.Success(profile)

    override suspend fun checkUsername(username: String): Outcome<UsernameCheck> =
        Outcome.Success(UsernameCheck.Available)

    override suspend fun setName(
        firstName: String,
        lastName: String,
    ): Outcome<Unit> {
        profile = profile.copy(firstName = firstName, lastName = lastName)
        return Outcome.Success(Unit)
    }

    override suspend fun setUsername(username: String): Outcome<Unit> {
        profile = profile.copy(username = username)
        return Outcome.Success(Unit)
    }

    override suspend fun setBio(bio: String): Outcome<Unit> {
        profile = profile.copy(bio = bio)
        return Outcome.Success(Unit)
    }

    override suspend fun setBirthdate(birthdate: Birthdate?): Outcome<Unit> {
        profile = profile.copy(birthdate = birthdate)
        return Outcome.Success(Unit)
    }

    override suspend fun setProfilePhoto(
        path: String,
        onProgress: (progress: Float) -> Unit,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun deleteProfilePhoto(): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun profileLink(): Outcome<ProfileLink> =
        Outcome.Success(ProfileLink(url = "https://t.me/+purrsiDemo", expiresInSeconds = 0))
}

/** The likers as [onReactions] answers them; every request is recorded. */
internal class FakeMessageInteractionRepository : MessageInteractionRepository {
    var onViewers: suspend () -> Outcome<ImmutableList<MessageViewer>> = { Outcome.Success(persistentListOf()) }

    var onReactions: suspend (type: ReactionType?, offset: String) -> Outcome<AddedReactionsPage> = { _, _ ->
        Outcome.Success(AddedReactionsPage(0, persistentListOf(), nextOffset = ""))
    }

    val requests = mutableListOf<String>()

    override suspend fun viewers(
        chatId: Long,
        messageId: Long,
    ): Outcome<ImmutableList<MessageViewer>> {
        requests += "viewers:$chatId:$messageId"
        return onViewers()
    }

    override suspend fun addedReactions(
        chatId: Long,
        messageId: Long,
        type: ReactionType?,
        offset: String,
        limit: Int,
    ): Outcome<AddedReactionsPage> {
        requests += "reactions:$chatId:$messageId:${type ?: "all"}:$offset"
        return onReactions(type, offset)
    }

    override suspend fun removeReactions(
        chatId: Long,
        messageId: Long,
        sender: MessageSender,
    ): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun removeAllRecentReactions(
        chatId: Long,
        sender: MessageSender,
    ): Outcome<Unit> = Outcome.Success(Unit)
}

/** The account's mentions as [answer] holds them. */
internal class FakeMentionRepository : MentionRepository {
    var answer: Outcome<List<FoundMessage>> = Outcome.Success(emptyList())

    override suspend fun mentions(): Outcome<ImmutableList<FoundMessage>> =
        when (val result = answer) {
            is Outcome.Success -> Outcome.Success(result.value.toImmutableList())
            is Outcome.Failure -> result
        }
}

/** The story-post page's real facts: the close-friends count the settings page shows. */
internal class FakeStoryPostRepository(
    private val closeFriends: Int = 2,
) : StoryPostRepository {
    override val uploads = MutableStateFlow<ImmutableList<StoryUpload>>(persistentListOf())

    override suspend fun cancel(storyIds: List<Int>): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun ability(): Outcome<StoryPostAbility> = Outcome.Failure(DomainError.NotFound)

    override suspend fun closeFriendCount(): Outcome<Int> = Outcome.Success(closeFriends)

    override suspend fun post(
        items: List<dev.purrsi.gram.core.domain.model.Attachment>,
        caption: dev.purrsi.gram.core.domain.model.FormattedText,
        privacy: StoryPrivacy,
    ): Outcome<Unit> = Outcome.Failure(DomainError.NotFound)
}

/** The likes page's view model over the demo likers (Maryam and Ali liked). */
internal fun instaLikesVm(): InstaLikesViewModel {
    val interactions = FakeMessageInteractionRepository()
    interactions.onReactions = { _, _ ->
        Outcome.Success(
            AddedReactionsPage(
                totalCount = 2,
                reactions =
                    listOf(
                        dev.purrsi.gram.core.domain.model.AddedReaction(
                            type = ReactionType.Emoji("❤"),
                            sender = MessageSender.User(InstaPeople.maryam.id),
                            isOutgoing = false,
                            date = MESSAGE_DATE,
                        ),
                        dev.purrsi.gram.core.domain.model.AddedReaction(
                            type = ReactionType.Emoji("❤"),
                            sender = MessageSender.User(InstaPeople.ali.id),
                            isOutgoing = false,
                            date = MESSAGE_DATE,
                        ),
                    ).toImmutableList(),
                nextOffset = "",
            ),
        )
    }
    return InstaLikesViewModel(
        interactions,
        FakeUserRepository(
            InstaPeople.all.associateBy {
                it.id
            },
        ),
        InstaFollowInteractions(FakeContactRepository()),
    )
}

/** The follows page's view model over the demo contacts. */
internal fun instaFollowsVm(): InstaFollowsViewModel =
    InstaFollowsViewModel(
        FakeContactRepository(),
        FakeUserRepository(
            InstaPeople.all.associateBy {
                it.id
            },
        ),
        InstaFollowInteractions(FakeContactRepository()),
    )

/** The edit-profile page's view model over the demo profile. */
internal fun instaEditProfileVm(): InstaEditProfileViewModel = InstaEditProfileViewModel(FakeProfileRepository())

/** The settings page's view model: two close friends and one saved post. */
internal fun instaSettingsVm(): InstaSettingsViewModel =
    InstaSettingsViewModel(FakeStoryPostRepository(), FakeBookmarkRepository(demoBookmarks()))

/** The saved page's view model over the demo saved posts. */
internal fun instaSavedVm() = InstaSavedViewModel(FakeBookmarkRepository(demoBookmarks()))

/** The demo saved board: two really saved posts, as the saved page and the settings count show them. */
private fun demoBookmarks(): ImmutableList<dev.purrsi.gram.core.domain.model.Bookmark> =
    listOf(
        dev.purrsi.gram.core.domain.model.Bookmark(
            chatId = DEMO_CHAT_ID,
            messageId = DEMO_POST_ID,
            savedAt = MESSAGE_DATE,
            preview =
                dev.purrsi.gram.core.domain.model.BookmarkPreview(
                    sender = "Ada Lovelace",
                    text = "The new punch cards arrived",
                ),
        ),
        dev.purrsi.gram.core.domain.model.Bookmark(
            chatId = DEMO_CHAT_ID + 1,
            messageId = DEMO_POST_ID + 1,
            savedAt = MESSAGE_DATE - 86_400,
            preview =
                dev.purrsi.gram.core.domain.model.BookmarkPreview(
                    sender = "مریم احمدی",
                    text = "این پست قشنگ بود",
                ),
        ),
    ).toImmutableList()

/** The activity page's view model: one mention (Maryam) and one chat with new reactions. */
internal fun instaActivityVm(): InstaActivityViewModel {
    val mentions = FakeMentionRepository()
    mentions.answer =
        Outcome.Success(
            listOf(
                FoundMessage(
                    message =
                        InstaFixtures
                            .message(
                                DEMO_CHAT_ID,
                                id = 400,
                                text = "ببین اینجا منشن کردم",
                            ).copy(sender = MessageSender.User(InstaPeople.maryam.id)),
                    chat = InstaFixtures.chat(DEMO_CHAT_ID, title = "Ada Lovelace"),
                ),
            ),
        )
    val chats =
        FakeChatRepository(
            chats =
                InstaFixtures.chats.map {
                    if (it.id == DEMO_CHAT_ID) it.copy(unreadReactionCount = 3) else it
                },
        )
    return InstaActivityViewModel(
        mentions,
        chats,
        FakeUserRepository(
            InstaPeople.all.associateBy {
                it.id
            },
        ),
        InstaFollowInteractions(FakeContactRepository()),
    )
}
