package dev.purrsi.gram.core.domain.repository

import dev.purrsi.gram.core.common.result.Outcome
import kotlinx.coroutines.flow.Flow

/**
 * How the chat list looks and acts (Appearance → Chat list), kept on this device: whether the story rings show above
 * the chats ([ChatListSettings.showStories], on by default; hiding them loads none), what swiping a row does
 * toward each side ([ChatListSettings.startSwipe], [ChatListSettings.endSwipe]), and whether swiping the list changes
 * the folder instead ([ChatListSettings.swipeChangesFolder], off by default), whether the folder tabs end in an
 * "Edit folders" button ([ChatListSettings.showEditFoldersButton], on by default), whether the rows show the kind of
 * chat before its name ([ChatListSettings.showChatTypeIcons], on by default), and how the folder tabs show their
 * folders (their names alone), whether Catch-up takes muted chats and
 * channels too ([ChatListSettings.catchUpIncludesMuted], off by default), and whether the folder tabs show their
 * unread counts ([ChatListSettings.showFolderTabCounters], on by default), and whether the Chats tab's header offers
 * the drafts ([ChatListSettings.showDraftsButton], on by default) and Catch-up ([ChatListSettings.showCatchUp], on by
 * default).
 */
interface ChatListSettingsRepository {
    /** The settings, then every change. Never fails: unreadable settings read as the defaults. */
    val settings: Flow<ChatListSettings>

    /** Saves whether the rings show; fails with `DomainError.Unknown` if it cannot be written (a full disk). */
    suspend fun setShowStories(show: Boolean): Outcome<Unit>

    /** Saves the two swipes' actions; fails as [setShowStories] does. */
    suspend fun setSwipeActions(
        start: SwipeAction,
        end: SwipeAction,
    ): Outcome<Unit>

    /** Saves whether swiping the list changes the folder; fails as [setShowStories] does. */
    suspend fun setSwipeChangesFolder(changes: Boolean): Outcome<Unit>

    /** Saves whether the folder tabs end in "Edit folders"; fails as [setShowStories] does. */
    suspend fun setShowEditFoldersButton(show: Boolean): Outcome<Unit>

    /** Saves whether a chat's kind shows before its name; fails as [setShowStories] does. */
    suspend fun setShowChatTypeIcons(show: Boolean): Outcome<Unit>

    /** Saves whether Catch-up takes muted chats and channels; fails as [setShowStories] does. */
    suspend fun setCatchUpIncludesMuted(include: Boolean): Outcome<Unit>

    /** Saves whether the folder tabs show their unread counts; fails as [setShowStories] does. */
    suspend fun setShowFolderTabCounters(show: Boolean): Outcome<Unit>

    /** Saves whether the Chats tab's header offers the drafts; fails as [setShowStories] does. */
    suspend fun setShowDraftsButton(show: Boolean): Outcome<Unit>

    /** Saves whether the Chats tab's header offers Catch-up; fails as [setShowStories] does. */
    suspend fun setShowCatchUp(show: Boolean): Outcome<Unit>
}

/**
 * The chat list's own settings: whether the story rings show above the chats, and what a swipe toward the end
 * ([startSwipe], from the start edge) and toward the start ([endSwipe]) does; both mirror in right-to-left layouts.
 * With [swipeChangesFolder] a horizontal swipe moves the whole list to the folder tab beside the selected one instead,
 * and rows do not swipe; [startSwipe] and [endSwipe] are kept for when it is turned off. While
 * [showEditFoldersButton] is off, the folder row ends at the tabs; their menus keep "Edit folders". While
 * [showChatTypeIcons] is off, the rows show no group or channel symbol before the chat's name. The folder tabs show
 * their names alone (Telegram 12.4's look, owner decision 2026-12-19). Catch-up (`docs/DESIGN_SYSTEM.md` §6
 * "Catch-up") leaves muted chats and channels out unless [catchUpIncludesMuted]. While [showFolderTabCounters] is
 * off, the folder tabs show no unread counts (`REQUIREMENTS.md` FR-X10). While [showDraftsButton] is off, the Chats
 * tab's header has no Drafts button (FR-X16). While [showCatchUp] is off, the header has no Catch-up chip, however
 * many chats there are to catch up on.
 */
data class ChatListSettings(
    val showStories: Boolean = true,
    val startSwipe: SwipeAction = SwipeAction.Read,
    val endSwipe: SwipeAction = SwipeAction.Archive,
    val swipeChangesFolder: Boolean = false,
    // Off at first (look parity A3–A5, 2026-12-21): the folder strip shows its folders alone, as the reference
    // look has it; the tabs' menus keep the entry, and Appearance → Chat list brings the button back.
    val showEditFoldersButton: Boolean = false,
    val showChatTypeIcons: Boolean = true,
    val catchUpIncludesMuted: Boolean = false,
    val showFolderTabCounters: Boolean = true,
    val showDraftsButton: Boolean = true,
    val showCatchUp: Boolean = true,
)

/**
 * What swiping a chat row does. Each acts as its row allows: [Read] marks a chat as read, or as unread with nothing
 * unread; [Archive], [Pin] and [Mute] turn into unarchive, unpin and unmute where they apply; [Delete] asks first;
 * [None] leaves the row still. A chat that cannot be muted (Saved Messages) has no [Mute] swipe.
 */
enum class SwipeAction {
    Read,
    Archive,
    Pin,
    Mute,
    Delete,
    None,
}
