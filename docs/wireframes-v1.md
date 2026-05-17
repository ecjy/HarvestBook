# HarvestBook V1 — Wireframes & Visual Spec

A spec you can paste into Claude design (or hand to a designer) to generate visual mockups of V1. ASCII wireframes describe layout + behavior; the **Style direction** and **Generation prompt** sections give the visual frame.

---

## Screen inventory (V1)

| # | Screen | Entry point | Purpose |
|---|---|---|---|
| 1 | Onboarding (4 steps) | First launch | Welcome → Usage Access → Notifications → Pick tracked apps |
| 2 | Today | App launch (default tab) | Today's reading time + unattributed sessions |
| 3 | Library | Bottom nav | List of books with cumulative reading time |
| 4 | Book Detail | Tap book in Library | Sessions for one book |
| 5 | Attribution sheet | Tap notification or unattributed chip | Pick which book a session belongs to |
| 6 | Settings | Bottom nav | Manage tracked apps, permissions, export |
| 7 | Notification | Background, when session ends | Confirm-the-book ping |

Deferred to V1.1: Stats screen, Goodreads import, charts.

---

## 1. Onboarding

### 1a. Welcome

```
┌────────────────────────────────────────┐
│                                        │
│                                        │
│                                        │
│              📚                         │
│                                        │
│         HarvestBook                    │
│                                        │
│   Track time across your ebook apps.   │
│   All data stays on your phone.        │
│                                        │
│                                        │
│                                        │
│        ┌──────────────────────┐        │
│        │    Get started →     │        │
│        └──────────────────────┘        │
│                                        │
└────────────────────────────────────────┘
```

### 1b. Grant Usage Access (Step 1 of 3)

```
┌────────────────────────────────────────┐
│  ●○○                                   │
│                                        │
│   📊                                    │
│                                        │
│  Allow Usage Access                    │
│  ────────────────                       │
│                                        │
│  Android needs your permission to      │
│  tell HarvestBook which apps you're    │
│  using. Without it, we can't track     │
│  reading time.                         │
│                                        │
│  Tap below → find HarvestBook in       │
│  the list → toggle it on → back arrow. │
│                                        │
│  ┌──────────────────────────────────┐  │
│  │      Open Android Settings       │  │
│  └──────────────────────────────────┘  │
│                                        │
│                                        │
│                       Skip for now →   │
└────────────────────────────────────────┘
```

State variants:
- **Default**: button reads "Open Android Settings"
- **After returning from settings, granted**: button auto-advances to step 2; brief checkmark animation
- **After returning, still denied**: button reads "Try again", warning banner: "Without this, HarvestBook can't see your reading"

### 1c. Allow notifications (Step 2 of 3)

```
┌────────────────────────────────────────┐
│  ●●○                                   │
│                                        │
│   🔔                                    │
│                                        │
│  Allow notifications                   │
│  ───────────────────                    │
│                                        │
│  When you finish a session, we'll      │
│  ping you to confirm which book.       │
│                                        │
│  One tap, done.                        │
│                                        │
│  ┌──────────────────────────────────┐  │
│  │            Allow                 │  │
│  └──────────────────────────────────┘  │
│                                        │
│                          Not now →     │
└────────────────────────────────────────┘
```

Pressing "Allow" triggers the system runtime permission dialog (Android 13+). On older Android, skip this step.

### 1d. Pick tracked apps (Step 3 of 3)

```
┌────────────────────────────────────────┐
│  ●●●                                   │
│                                        │
│  Which apps do you read in?            │
│  ────────────────────────                │
│                                        │
│  Toggle on the apps you use to read.   │
│  You can change this later.            │
│                                        │
│  ┌──────────────────────────────────┐  │
│  │ 🟧 Kindle                    [●─]│  │
│  │    installed                      │  │
│  ├──────────────────────────────────┤  │
│  │ 🟦 Libby                     [●─]│  │
│  │    installed                      │  │
│  ├──────────────────────────────────┤  │
│  │ ⬜ Kobo                      [─○]│  │
│  │    not installed                  │  │
│  ├──────────────────────────────────┤  │
│  │ 🟩 Google Play Books         [─○]│  │
│  │    installed                      │  │
│  ├──────────────────────────────────┤  │
│  │ 🟪 Moon+ Reader              [─○]│  │
│  │    installed                      │  │
│  └──────────────────────────────────┘  │
│                                        │
│  + Add another app                     │
│                                        │
│        ┌──────────────────────┐        │
│        │       Done →         │        │
│        └──────────────────────┘        │
└────────────────────────────────────────┘
```

Curated list shows first (the ones HarvestBook recognizes). Greys out ones not installed but keeps them visible. "Add another app" opens a searchable list of all installed apps.

---

## 2. Today

### 2a. Default state (has sessions, 1 unattributed)

```
┌────────────────────────────────────────┐
│  HarvestBook                       ⚙   │
│                                        │
│  Today                                 │
│  Sun, May 17                           │
│                                        │
│  ┌──────────────────────────────────┐  │
│  │                                  │  │
│  │       47 min                     │  │
│  │       ────                       │  │
│  │  across 3 sessions · 2 books     │  │
│  │                                  │  │
│  └──────────────────────────────────┘  │
│                                        │
│  ⚠ 1 session needs a book              │
│  ┌──────────────────────────────────┐  │
│  │ 🟧 Kindle · 23 min               │  │
│  │    10:05 → 10:28                  │  │
│  │                          Pick →  │  │
│  └──────────────────────────────────┘  │
│                                        │
│  Sessions                              │
│                                        │
│  ┌──────────────────────────────────┐  │
│  │ 📕 Project Hail Mary             │  │
│  │    Andy Weir                      │  │
│  │    🟧 Kindle · 18 min             │  │
│  │    08:42 → 09:00                  │  │
│  └──────────────────────────────────┘  │
│  ┌──────────────────────────────────┐  │
│  │ 📘 The Three-Body Problem        │  │
│  │    Cixin Liu                      │  │
│  │    🟦 Libby · 6 min               │  │
│  │    07:55 → 08:01                  │  │
│  └──────────────────────────────────┘  │
│                                        │
│  ───────────────────────────────       │
│  [📖 Today]  [📚 Library]  [⚙ Settings]│
└────────────────────────────────────────┘
```

### 2b. Empty state (first day, no sessions yet)

```
┌────────────────────────────────────────┐
│  HarvestBook                       ⚙   │
│                                        │
│  Today                                 │
│  Sun, May 17                           │
│                                        │
│                                        │
│              📖                         │
│                                        │
│       No reading tracked yet           │
│                                        │
│   Open Kindle, Libby, or one of your   │
│   tracked apps. We'll detect it.       │
│                                        │
│                                        │
│            Tracking: Kindle, Libby     │
│                          [manage →]    │
│                                        │
│  ───────────────────────────────       │
│  [📖 Today]  [📚 Library]  [⚙ Settings]│
└────────────────────────────────────────┘
```

### 2c. Permission-revoked banner (top of Today)

```
┌────────────────────────────────────────┐
│  HarvestBook                       ⚙   │
│  ┌──────────────────────────────────┐  │
│  │ ⚠ Usage access is off            │  │
│  │   We can't track without it.     │  │
│  │                          Fix → │  │
│  └──────────────────────────────────┘  │
│                                        │
│  Today                                 │
│  ...                                   │
```

---

## 3. Library

### 3a. Default state

```
┌────────────────────────────────────────┐
│  Library                          +    │
│                                        │
│  🔍 Search books                       │
│                                        │
│  Currently reading                     │
│                                        │
│  ┌──────────────────────────────────┐  │
│  │ 📕 Project Hail Mary             │  │
│  │    Andy Weir                      │  │
│  │    ▓▓▓▓▓▓▓░░░░░░░  4h 12m        │  │
│  │    8 sessions · last today        │  │
│  └──────────────────────────────────┘  │
│  ┌──────────────────────────────────┐  │
│  │ 📘 The Three-Body Problem        │  │
│  │    Cixin Liu                      │  │
│  │    ▓▓░░░░░░░░░░░░  1h 47m        │  │
│  │    3 sessions · last today        │  │
│  └──────────────────────────────────┘  │
│                                        │
│  Older                                 │
│                                        │
│  ┌──────────────────────────────────┐  │
│  │ 📒 Dune                          │  │
│  │    Frank Herbert                  │  │
│  │    ▓▓▓▓▓▓▓▓▓▓▓▓▓▓  23h 04m       │  │
│  │    41 sessions · last 3 weeks ago │  │
│  └──────────────────────────────────┘  │
│                                        │
│  ───────────────────────────────       │
│  [📖 Today]  [📚 Library]  [⚙ Settings]│
└────────────────────────────────────────┘
```

The progress-bar visual is just relative time — longest book sets 100%. No "page count known" assumption.

"Currently reading" = read in last 7 days. "Older" = read 7+ days ago. Sort: most-recent first within each.

### 3b. Empty state

```
┌────────────────────────────────────────┐
│  Library                          +    │
│                                        │
│              📚                         │
│                                        │
│         No books yet                   │
│                                        │
│   Books appear here after you          │
│   attribute your first reading         │
│   session.                             │
│                                        │
│   Or tap + to add one manually.        │
│                                        │
│  ───────────────────────────────       │
│  [📖 Today]  [📚 Library]  [⚙ Settings]│
└────────────────────────────────────────┘
```

### 3c. Add-book dialog (tap + FAB)

```
┌────────────────────────────────────────┐
│                                        │
│   Add a book                           │
│   ──────────                            │
│                                        │
│   Title                                │
│   ┌──────────────────────────────────┐ │
│   │ Project Hail Mary                │ │
│   └──────────────────────────────────┘ │
│                                        │
│   Author (optional)                    │
│   ┌──────────────────────────────────┐ │
│   │ Andy Weir                         │ │
│   └──────────────────────────────────┘ │
│                                        │
│            [Cancel]    [Add]           │
└────────────────────────────────────────┘
```

---

## 4. Book Detail

```
┌────────────────────────────────────────┐
│  ←  Project Hail Mary             ⋮    │
│                                        │
│           📕                            │
│      Project Hail Mary                 │
│         Andy Weir                      │
│                                        │
│  ┌────────────┬────────────┬─────────┐ │
│  │   4h 12m   │     8      │  today  │ │
│  │   total    │  sessions  │  last   │ │
│  └────────────┴────────────┴─────────┘ │
│                                        │
│  Sessions                              │
│                                        │
│  Today                                 │
│  ┌──────────────────────────────────┐  │
│  │ 🟧 Kindle · 18 min               │  │
│  │    08:42 → 09:00                  │  │
│  └──────────────────────────────────┘  │
│                                        │
│  Yesterday                             │
│  ┌──────────────────────────────────┐  │
│  │ 🟧 Kindle · 42 min               │  │
│  │    21:18 → 22:00                  │  │
│  └──────────────────────────────────┘  │
│  ┌──────────────────────────────────┐  │
│  │ 🟧 Kindle · 9 min                │  │
│  │    07:51 → 08:00                  │  │
│  └──────────────────────────────────┘  │
│                                        │
│  May 14                                │
│  ...                                   │
└────────────────────────────────────────┘
```

Overflow menu (⋮): Rename, Mark finished, Delete book.

---

## 5. Attribution sheet (modal bottom sheet)

Reached by: (a) tapping the notification, (b) tapping an unattributed chip on Today.

```
┌────────────────────────────────────────┐
│ ░░░░░░░░░░ (scrim) ░░░░░░░░░░░░░░░░░░ │
│ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  │
│ ┌────────────────────────────────────┐ │
│ │           ▬▬▬▬▬                    │ │
│ │                                    │ │
│ │   What did you read?               │ │
│ │   ────────────────                  │ │
│ │                                    │ │
│ │   🟧 Kindle · 23 min                │ │
│ │   Today, 10:05 → 10:28             │ │
│ │                                    │ │
│ │   Last book in Kindle              │ │
│ │   ┌──────────────────────────────┐ │ │
│ │   │ ●  📕 Project Hail Mary       │ │ │
│ │   │    Andy Weir                  │ │ │
│ │   └──────────────────────────────┘ │ │
│ │                                    │ │
│ │   Your library                     │ │
│ │   ┌──────────────────────────────┐ │ │
│ │   │ ○  📘 The Three-Body Problem │ │ │
│ │   ├──────────────────────────────┤ │ │
│ │   │ ○  📒 Dune                   │ │ │
│ │   ├──────────────────────────────┤ │ │
│ │   │ ○  📗 Children of Time       │ │ │
│ │   └──────────────────────────────┘ │ │
│ │                                    │ │
│ │   ┌──────────────────────────────┐ │ │
│ │   │   + Add new book              │ │ │
│ │   └──────────────────────────────┘ │ │
│ │                                    │ │
│ │   [Wasn't reading]     [Confirm]   │ │
│ └────────────────────────────────────┘ │
└────────────────────────────────────────┘
```

Behavior:
- Smart default radio (●) on the last book read in this app
- "Wasn't reading" = marks session as `confirmed=true, bookId=null` so it stops appearing in unattributed
- "Confirm" = saves session + updates `AppStateEntity.lastBookId` for next time
- "+ Add new book" opens the add-book dialog inline, then auto-selects the new book

### 5a. Empty-library variant (first session ever)

```
│  Your library                       │
│  ┌──────────────────────────────────┐
│  │       (no books yet)             │
│  └──────────────────────────────────┘
│                                      │
│  ┌──────────────────────────────────┐
│  │   + Add your first book          │
│  └──────────────────────────────────┘
```

---

## 6. Settings

```
┌────────────────────────────────────────┐
│  ← Settings                            │
│                                        │
│  TRACKED APPS                          │
│  ┌──────────────────────────────────┐  │
│  │ 🟧 Kindle                    [●─]│  │
│  ├──────────────────────────────────┤  │
│  │ 🟦 Libby                     [●─]│  │
│  ├──────────────────────────────────┤  │
│  │ ⬜ Kobo                      [─○]│  │
│  └──────────────────────────────────┘  │
│  + Add app                              │
│                                        │
│  PERMISSIONS                           │
│  ┌──────────────────────────────────┐  │
│  │ Usage access            granted ✓│  │
│  ├──────────────────────────────────┤  │
│  │ Notifications           granted ✓│  │
│  └──────────────────────────────────┘  │
│                                        │
│  DATA                                  │
│  ┌──────────────────────────────────┐  │
│  │ Export reading history (CSV)   →│  │
│  ├──────────────────────────────────┤  │
│  │ Delete all data                →│  │
│  └──────────────────────────────────┘  │
│                                        │
│  ABOUT                                 │
│  HarvestBook v1.0                      │
│  github.com/ecjy/HarvestBook            │
│                                        │
└────────────────────────────────────────┘
```

---

## 7. Notification

```
┌────────────────────────────────────────┐
│ 🔔 HarvestBook                  10:30  │
│                                        │
│  📖 Just read for 23 min in Kindle      │
│  Was it Project Hail Mary?             │
│                                        │
│  [Yes] [Pick another] [Not reading]    │
└────────────────────────────────────────┘
```

Action buttons:
- **Yes** = one-tap confirm to the smart-default book; no app open required
- **Pick another** = opens Attribution sheet
- **Not reading** = marks `confirmed=true, bookId=null`, dismisses

Channel: `harvestbook_attribution` (low importance — don't sound, just appear).

---

## Style direction — "Warm paper"

The app is about reading; the visual frame should evoke that without being twee.

### Palette

| Token | Hex | Use |
|---|---|---|
| `bg` | `#F5F0E6` | Page background (cream paper) |
| `surface` | `#FFFEF9` | Cards, sheets (paper white) |
| `surface-variant` | `#EBE3D2` | Pressed states, dividers |
| `text-primary` | `#2C2418` | Body text (aged ink) |
| `text-secondary` | `#6B5D45` | Captions, metadata (muted brown) |
| `accent` | `#8B5A2B` | Primary action, currently-reading highlight (warm umber) |
| `accent-soft` | `#D4B896` | Accent backgrounds, hover (cream-tan) |
| `success` | `#4A7C59` | Confirmed sessions, granted permissions (forest) |
| `warning` | `#B8860B` | Needs attribution, revoked permission (dark goldenrod) |
| `error` | `#A0432B` | Destructive actions (terracotta) |

Dark mode (V1.1, but pre-plan tokens):

| Token | Hex |
|---|---|
| `bg` | `#1C1814` |
| `surface` | `#262219` |
| `text-primary` | `#E8E0D0` |
| `accent` | `#D4B896` |

### Typography

- **Book titles**: serif — `Lora`, `Crimson Pro`, or `Source Serif Pro`. Weight 500-600.
- **UI / body**: sans — system default (`Roboto` on Android, `SF Pro` rendered demo). Weight 400-500.
- **Time / numbers**: tabular numerals (`font-variant-numeric: tabular-nums`) for vertical alignment in lists.
- **Sizes** (Material 3 scale):
  - Display: 32sp (the big "47 min" on Today)
  - Title large: 22sp (screen headers)
  - Title medium: 16sp (book titles in lists)
  - Body: 14sp
  - Label: 12sp (captions, timestamps)

### Components

- Material 3 baseline — but recolor the palette, don't ship default Material You purple.
- Cards: 12dp corner radius, 1dp border in `surface-variant` (not heavy elevation — keep paper-flat).
- Buttons: filled (accent bg, paper-white text), tonal (accent-soft bg, accent text), text (accent text only).
- Bottom nav: 3 tabs — Today (📖), Library (📚), Settings (⚙). Active tab: accent color + filled icon variant.
- FAB on Library: accent bg, "+" icon.
- Modal bottom sheet on Attribution: drag handle on top, scrim 60% black.
- Lists: 56dp min row height, 16dp horizontal padding, 8dp between cards.

### Iconography

- Material Symbols (rounded variant matches the warm aesthetic better than sharp).
- Emoji-style book icons (📕📘📒📗) are placeholder — V1.1 could fetch covers via OpenLibrary.

### Motion

- All transitions ≤200ms.
- Bottom sheet: slides up + fades in scrim.
- Tab switch: crossfade content, no slide.
- Attribution confirm: brief checkmark animation on the chosen radio, then sheet dismisses.

---

## Generation prompt — paste this into Claude design

> Design 7 mobile screens for **HarvestBook**, an Android app that tracks reading time across ebook apps (Kindle, Libby, Kobo). Single-column phone layouts, 360dp width, Material 3 components.
>
> **Aesthetic**: "warm paper" — cream paper background `#F5F0E6`, paper-white cards `#FFFEF9`, dark sepia text `#2C2418`, warm umber accent `#8B5A2B`, forest success `#4A7C59`, dark gold warning `#B8860B`. Book titles in a serif (Lora or similar); UI text in system sans. Cards: 12dp radius, flat (1dp border, not elevation). Bottom nav: 3 tabs — Today / Library / Settings.
>
> **Generate these 7 screens** (use the ASCII wireframes below as the layout source of truth; produce React + Tailwind components, one screen per artifact):
>
> 1. **Today (default)** — date header, big "47 min" summary card, an unattributed-session warning chip, then a list of confirmed sessions with book cover icon + title + author + app + duration + timestamp.
> 2. **Today (empty)** — same chrome, but middle of screen shows a friendly empty state with a book icon and "No reading tracked yet".
> 3. **Library** — search bar, "Currently reading" section, "Older" section, each book is a card with cover icon + title + author + relative-time bar + total time + sessions count + last-read date. FAB "+" bottom-right.
> 4. **Attribution bottom sheet** — modal sheet with drag handle, header "What did you read?", session metadata (app + duration + time range), "Last book in Kindle" pre-selected radio, list of other books in library, "+ Add new book" tile, and two buttons at the bottom: "Wasn't reading" (text button) and "Confirm" (filled, accent).
> 5. **Onboarding step 3 — pick apps** — progress dots (●●●), heading "Which apps do you read in?", list of toggle rows with app icon + name + installed/not-installed label, "+ Add another app" link, "Done →" filled button at bottom.
> 6. **Settings** — sectioned list (TRACKED APPS, PERMISSIONS, DATA, ABOUT). Toggles for app tracking, checkmarks for permissions, arrow-link rows for actions.
> 7. **Book Detail** — back arrow + title in app bar, big book icon + title + author centered, three-stat row (total / sessions / last), then session list grouped by date ("Today", "Yesterday", "May 14").
>
> Each artifact should be a self-contained React component with all styling inline (Tailwind classes), no external deps. Use lucide-react for icons. Render in a phone frame (360×780).

---

## Open scoping questions still on the table

These don't block the wireframes but will shape the build plan:

1. **Tracking**: WorkManager batch (every 15 min) vs foreground service (real-time) vs hybrid?
2. **Attribution UX**: notification + sheet (this spec assumes yes) vs in-app only?
3. **Stats screen**: V1 or V1.1? (this spec assumes V1.1)
4. **DI**: Manual constructor injection vs Hilt?

When you've decided, I'll write the implementation plan.
