# InstaView

> The owner's decision, 2026-12-21: while it is on, PurrsiGram's whole UI dresses as the photo-sharing client's —
> "InstaView" in code and settings. Every Purrsi feature keeps working underneath: the same chats, the same stories,
> the same media viewer, the same settings. Mocks approved from the owner's own screenshots of that client.

## 1. What it is

One setting (`InstaViewRepository`, kept on the device and across logouts like the other settings) switches the app
between:

- **Purrsi itself** — the usual Telegram-shaped UI, unchanged; and
- **InstaView** — the `:feature:instaview` shell: feed, messages, reels and profile laid out like the photo-sharing
  client, over the messenger's own data.

Turning it off — in the chat list header or on the Settings → Appearance page — brings the usual UI back at once.

## 2. The shell

`InstaViewShell` (`:feature:instaview`) is the Chats tab's content while the gate (`InstaViewGate`) is on; opening a
chat pushes the real conversation above it, as always. Its five tabs run left to right as the owner's screenshots
have them: **profile, search, messages, reels, home** — home at the end (the right), with the pick pill on the
current tab. The palette is the reference client's in both themes (`InstaTheme`): black or white pages, its blue for
follow buttons, its red heart; the app's Appearance page decides light or dark like everything else.

Counts read like the reference client's: Persian numerals with "هزار"/"میلیون" (`PersianCount`), while row times stay
in English, "2:04 PM" (owner decision 2026-12-19).

**Stories run right to left** (owner decision 2026-12-21): "داستان شما" is rightmost, the friends' stories extend to
its left. This supersedes the older screenshot-derived order.

## 3. Messages and search

The messages tab is the reference client's inbox over the real chat list (`ChatRepository.chatList(Main)`): the
search pill, the Primary/General/Requests tabs, the message-requests row, the rows (avatar, name, preview, time,
the blue unread dot) and the suggestions. A row opens the real conversation (`ChatRoute`). The search tab filters the
same chats as the user types.

## 4. Feed

The home feed is the account's channel posts (`Chat.isChannelPost`) as cards: the post header (avatar, name, the
menu), the post's area, the action row (heart rightmost, the bookmark far left), the counts and the caption, each as
the owner's screenshots have them. Double-tap posts a like — the heart flies over the post and the counts tick up.

## 5. Profile

The profile tab is the account's own: the avatar with its ring and "+" badge at the right, the stats (posts,
followers, following) counting what the messenger really knows — chats and contacts, never a fake — the "ویرایش
نمایه"/"اشتراک‌گذاری نمایه" buttons, the highlights pill, the grid/reels/remix/tagged tabs and the media grid.

## 6. Reels

The reels tab swipes through the account's videos (the latest video posts) one per screen, with the action rail at
the end (left) and the follow button, username and avatar at the start (right), the audio line and the caption
below. Double-tap likes one.

**Videos stream** (owner decision 2026-12-21): they show while they buffer and start at once, progressive playback
like the reference client — never download-first. The media pipeline (`:feature:media`) provides playback.

## 7. The setting

`InstaViewRepository` (`core/domain`) reads and writes the flag in the settings DataStore
(`DataStoreInstaViewRepository`, key `shell.insta_view`); where it cannot be read, the app is Purrsi itself. Two
places flip it: the toggle in the chat list header (`InstaViewHeaderButton`) and the switch on Settings → Appearance
(`AppearanceEvent.SetInstaView`).
