# Kharcha: guide for AI agents and contributors

This is the single source of truth about this repo for any AI agent or new contributor.
`CLAUDE.md` only imports this file, so edit this one.

Last verified: 2026-12-15 (Mandli, sign-in and the intro pages were written that day and checked by
the cloud build and the plain tests only: the cloud project exists since that day, but nobody has signed
in, made a Mandli or scanned a QR yet). The app's screens were last walked through on 2026-11-17 (the build before
0.1.13; 0.1.13 itself was never walked through). The channels, the workflows and the Play setup of 2026-12-11 were checked by the cloud
build only: nobody has installed a Dev or Stable build on a phone yet, and nothing is on Google
Play yet.

## Working rules (AI agents: read this first)

These are rules, not advice. `CONTRIBUTING.md` says the same for people; `docs/RELEASE.md` has the
channels. GitHub does **not** enforce them: no ruleset is set on `main`, so a direct or forced push to
`main` would go through. Only squash merging and deleting the
merged branch are set in the repo settings. The rules hold because you follow them.

1. **Branch and pull request for every change. Never push to `main`, never rewrite it.** Branch
   from an up-to-date `main` as `feat/…`, `fix/…`, `chore/…` or `docs/…`.
2. **One problem per pull request.** A second problem you notice gets its own branch.
3. **Title and body.** The title is a conventional commit in plain language, e.g.
   `fix(friends): a typed split keeps the last rupee` (scopes: `items`, `sheets`, `friends`,
   `habit`, `widgets`, `home`, `settings`, `data`, `ci`, `docs`). The body follows
   `.github/pull_request_template.md`: Problem, Change, Verification (what was actually run;
   "tests pass" alone is not enough; say what was not checked), Risk.
4. **Merge it yourself.** Wait for the `Check` status to be green, then squash merge and delete the
   branch (`gh pr merge --squash --delete-branch`). No approval is needed. If `Check` is red, fix
   it on the same branch; never bypass it.
5. **Never compile on the owner's laptop** (no JDK, no Android SDK, by the owner's rule). The
   cloud build is the compiler: push the branch and read the `Check`.
6. **A change to anything on screen gets one walkthrough run** (section 8) and says in the pull
   request which steps were seen.
7. **Never commit plans, research notes or scratch files.** Docs are for decisions and traps only.
8. **Stable tags (`vX.Y.Z`) and anything sent to Google Play happen only on the owner's explicit
   instruction**, each time.
9. **Secrets never go in the repo or in anything you print**: not in code, commits, pull requests
   or logs. The Play upload key is a GitHub secret; the only key in the repo is the preview key.
10. **Never commit the owner's screenshots, exports or real data.** The repo is public.

## 1. Keep this file true

This file is maintained as part of the work, not after it. The rules:

1. **Same commit.** If a change makes any line here wrong or incomplete, fix that line in the
   same commit as the change. A task is not done while this file is out of date.
2. **Code wins.** If this file and the code disagree, trust the code, then correct this file
   before doing anything else.
3. **Facts and plans stay apart.** Things that exist are written as facts. Things that do not
   exist yet are marked **Planned**. When a planned thing is built, move it to fact and remove
   the marker. Never describe a plan as if it were built.
4. **Stamp it.** After updating, change the "Last verified" line above (date and commit) and add
   one line to the change log in section 11.
5. **Keep it short.** Delete what is no longer true or no longer useful. Do not let it grow into
   a history book; git has the history.

What to update when:

| When you change | Update |
|---|---|
| A feature is added, finished or removed | Feature table in section 3 |
| A data class, a field, a file on disk or a data rule | Section 7 |
| A library, version, folder or layer | Section 6 |
| A design token, component choice or design rule | Section 5 |
| A screen or its wording | The matching step in `WalkthroughTest.kt` |
| How to build, test, release or get an APK | Section 8 |
| An open question gets an answer | Remove it from section 10, record the answer where it belongs |
| The owner states a new rule or preference | Section 4 |

## 2. What the app is

Kharcha ("expense") is a personal money tracker for Android. It was built to give Android what
the iOS app "Expenses: Spending Tracker" (Blue Comet Labs) gives iPhones: the owner used that
app, liked it, and wanted the same on Android. Kharcha matches its features. It does not copy
its code, name, icon or look.

What the owner does with it:

- Keep **sheets** (separate ledgers: Personal, a trip, a shared flat), each in its own currency.
- Add **expenses, income and transfers** quickly, with a category, a note, a merchant, a date,
  and receipt pictures.
- See **totals** for a period, **stats** by category and **trends** over time.
- Get data **in and out**: CSV, a full backup file, one sheet as a file to share.

The owner is Nayan (`nayan-dey` on GitHub), based in India: rupees and UPI are the everyday
case, but every currency works.

## 3. Where things stand

Main branch `main`, in `nayan-dey/expenses` (a **public** repo; changes arrive by pull request). The working copy is at
`~/Documents/safaguardd/nayan-reverse-eng-apps/kharcha`.

"Written" means the code exists and compiled. "Seen" means its screens were seen in walkthrough
screenshots on a cloud emulator (the last full walkthrough: 2026-11-17, every step reached its
screen, 71 screenshots, no crash). "Seen" is about screens drawing correctly with sample data, not about
every button having been pressed. Nothing has been tried on a real phone by an agent.

| Feature | State |
|---|---|
| Sheets: name, currency, total balance or spent, total period, per-sheet form options | Seen |
| Sort sheets (manual, edited, created, name), collapse the list | Seen |
| All sheets added up in the preferred currency (home hero card) | Seen |
| Items: expense, income, transfer between sheets | Seen |
| Amount keypad with a calculator (+ − × ÷) | Seen |
| Quick add: tap + for an expense, drag + upwards for income (home and a sheet); "Add expense" and "Add income" when the app icon is held on the phone's home screen | Written |
| The sum typed on the keypad is kept and shown again in the item's details | Seen |
| Category and "paid with" guessed from the note (your history, category names, a word list) | Seen for the category; "paid with" written |
| Any currency per item, exchange rate frozen on the item, rate editable per item | Written |
| Exchange rates: downloaded, hand-set rates, converter screen | Written |
| Categories: icon (about 190 to choose from), colour, expense or income | Seen |
| Category suggestions on the item form (by note, then most used) | Seen |
| Merchant, with past merchants offered | Written |
| Pending items (kept out of totals, own tab) | Seen |
| Repeating items (daily to yearly), filled in when the app opens | Written |
| Pictures on items (camera or gallery), viewer, share | Written |
| Search (one sheet, or every sheet from home) and filters | Seen |
| Select several items: delete, move to another sheet, change category, pending | Written |
| Monthly budget per sheet with a progress bar | Seen |
| Stats: ring chart by category, daily average, largest, compared with last month | Seen |
| Trends: bars by day, week, month, year; balance over time | Seen |
| CSV export (optionally a ZIP with pictures) and CSV import with category review | Written |
| Backup to one file, restore, and merge (latest edit wins) | Written |
| "Back up now": one tap writes a backup into Downloads/Kharcha; "Send a copy" opens the share sheet | Written, cannot be tested on an emulator |
| Old backups keep opening: saved copies of them are opened by a test on every build | Written, the test passes in the cloud build |
| Share one sheet as a file, merge it on another phone | Written |
| Trash for sheets, categories and items; empties itself after 30 days | Seen |
| Print a sheet or save it as PDF | Written, cannot be tested on an emulator |
| App lock (fingerprint, face or PIN), block screenshots, sensitive mode | Written, lock cannot be tested on an emulator |
| The eye that hides amounts is in every top bar; showing them again asks for a fingerprint or PIN | Seen in the bars; the prompt cannot be tested on an emulator |
| Home dashboard: last 7 days as bars and this month by category (ring) right under the total; further down, against last month and how it was paid | Seen (in the old order) |
| Light and dark theme, phone (wallpaper) colours, haptics | Seen |
| Six launcher icons to choose from | Written |
| Friends: split a bill (who paid, split with), who owes whom, settle up, remind | Seen |
| Split a bill that includes people you pay for (family, a guest): they count as heads, their parts stay with you | Seen |
| Split by typing each friend's amount ("Equally" or "Type amounts") | Seen |
| Money lent to or borrowed from a friend (a loan: not spending, shown under Friends) | Seen |
| Pay a friend back through any UPI app (amount and UPI address filled in) | Written, cannot be tested on an emulator |
| "Paid with" on items: UPI, cash, card, bank | Seen |
| Insights: last 7 or 30 days against the stretch before, with what a change is worth | Seen |
| "Ask Gemini": a summary you read first, then share with Gemini or any app | Written, the hand-over cannot be tested on an emulator |
| Daily streak drawn as a tree that grows through six stages; its leaves go dry until today is logged | Seen |
| Gems: earned by logging, spent to bring back a streak broken in the last 3 days | Seen (the count); buying a day back is covered by tests only |
| Saving and investing goals: target, monthly amount, "done for this month" | Seen |
| Reminders one, three or six times a day (weekly round-up on Sundays, monthly on the 1st) | Screen seen; timing cannot be tested on an emulator |
| Daily automatic backup to Downloads/Kharcha (Android 10 and newer) | Written, not seen running |
| Four home-screen widgets: "today" and "this month" (2 by 2), wide (4 by 2) and large (4 by 4) with the tree | Written, not seen on a home screen |
| Look: six typefaces, text size, six accent colours, pure black, corner style | Seen |
| Receipt scanning that fills in the form | Not started (see section 10) |
| Intro pages on first start (three pages, "Skip"), then "Continue with Google" or "Skip for now", then the first-sheet form | Written |
| The tour ("How Kharcha works"): four cards on what a sheet is, adding, the charts and groups; opens once on home, and from Settings | Written |
| Google sign-in (only for Mandli), account screen: UPI address to share, sign out, delete the account | Written, never run by anybody signed in (the robot cannot sign in) |
| Mandli: a group that shares expenses across phones. Create, join by six-letter code or QR scan, invite sheet with QR, and the QR with the code on the group's own page | Written; the owner has made one and added expenses on his phone |
| Mandli expenses: who paid, split between any of the members equally or by typed amounts, edit, delete with undo | Written, never run; the sums are covered by `MandliTest` |
| Mandli: who pays whom in the fewest payments, mark as paid, pay by UPI, remind, share the month as a message | Written, never run; the sums are covered by `MandliTest` |
| Mandli works with no network (kept on the phone, sent later, marked "waiting to send") | Written, never run |
| Live sync of your own sheets between phones | Not started (see section 10) |
| Languages other than English | Not started |

## 4. Rules from the owner

Do not reopen these unless the owner does.

- **The app is Kharcha, app id `com.yumelabs.kharcha`, published on Google Play by Yume Labs**
  (2026-12-11). `com.kharcha.app` was the first choice but Play Console refused it as already in
  use. The id can never change once the first build is uploaded. The code's package stays
  `com.kharcha.app`: do not rename it.
- **Two channels, Dev and Stable, and pull requests only**, modelled on the owner's Nindo 2.0
  repo. No Nightly channel.
- **Public repo** (made public again on 2026-12-11 so anybody can download the APK from the
  releases). The download link used in adverts is
  https://github.com/nayan-dey/expenses/releases/latest/download/kharcha.apk: the release workflow attaches
  `kharcha.apk` to every stable release, so never rename that file.
- **Native Android**: Kotlin and Jetpack Compose.
- **Material 3 Expressive**, using Google's real components. Never hand-draw a control that
  Material already provides. The look should be as good as the sibling apps Kerb and Galla.
- **Local first, "no db, no nothing", for your own money.** Sheets, items, categories, friends,
  goals and settings live on the phone in plain files and are never uploaded. The app must be
  fully usable offline and without a sign-in, forever.
- **Mandli is the one exception, by the owner's decision of 2026-12-15.** He shares a house with
  three others and wanted every phone to see the same expenses, so Mandli has a Google sign-in and
  a cloud database (Firebase, chosen over Convex, Supabase and PocketBase because it keeps working
  offline by itself). The sign-in is offered at first start with a "Skip", and asked for again only
  when Mandli is opened. Nothing outside `data/Cloud.kt` and `ui/mandli/` may depend on it.
- **On screen the feature is called "Groups"**, not Mandli (owner's choice of 2026-12-16, so new
  users understand it at once). Every text a person reads says group or Groups, including the
  privacy policy and the Play listing. The code, the files, the database (`mandlis`) and this guide
  keep the name Mandli: do not rename them.
- **Everything is unlocked.** Features the iOS app sells as "Pro" are simply part of the app.
  There are no purchases and no locked features.
- **A backup made by any older version must open in every newer one.** There is no account and
  no server, so the backup file is the only way his records survive a new phone or a reinstall.
  Section 7 says how this is kept true and section 8 how it is checked.
- **Splitting must stay easy.** One form, few taps, plain words. He often eats out with a friend
  and a family member: the family member is not a "friend who owes", their part is his to pay.
- **Its own style, as engaging as possible.** The iOS app was only a starting point for the
  features; the owner never asked for its look. Keep Material 3 Expressive as the building
  blocks, and make the app feel alive: charts on the home screen, gems and streaks in
  the spirit of Duolingo (never its artwork).
- **No mascot.** Gullu, the money-pot mascot, was removed everywhere at his request on 2026-12-16
  ("it's no use"). Home leads with graphs of daily spending and where the money goes instead.
  Do not bring a mascot back.
- **New users must understand sheets fast** (2026-12-16). The tour says it in one card, in plain
  words ("a sheet is a notebook"). Keep it to a few cards, one idea each, always skippable.
- **Settings does not boast.** No "everything is unlocked" card. It was removed at his request.
- **Hiding amounts is one tap from anywhere, and showing them needs proof.** The eye sits in
  every top bar. Showing amounts again asks for a fingerprint, face or PIN. (He asked for the
  prompt "to toggle on off"; hiding was left without a prompt because it only ever protects
  him. Ask before changing that.)
- **It is built around how the owner lives.** He pays almost everything by UPI, goes out with
  the same five or six friends and loses track of who owes whom, and spends on food and friends
  instead of saving. The app must make splitting a bill quick, show where money could be saved,
  and build a daily habit (streak, tree, reminder, goals) that leads towards saving and investing.
- **No investment advice.** The app tracks goals and says how much could be set aside. It never
  names a fund, a share or a product.
- **Match the features, not the artwork.** Kharcha has its own name, icon, colours and layout.
  Do not copy the iOS app's branding or screens pixel for pixel.
- **Builds never run on the owner's laptop.** No JDK or Android SDK is installed there and none
  should be. Build and test through GitHub Actions (section 8).
- **This file is kept up to date by whoever changes the code** (section 1).
- Explain things in plain language. Avoid jargon, or explain it the first time it appears.

## 5. Design system

The identity is **"iris and marigold on ink"**. Tokens live in
`app/src/main/java/com/kharcha/app/ui/theme/`.

- **Colour** (`Color.kt`): surfaces are a near-black with a hint of indigo in dark, a cool paper
  white in light. **Iris**, a blue-violet, is the brand: the one big number on a screen sits on
  an iris "hero" card. **Marigold** is the accent for things waiting for attention (pending, a
  budget nearly used). Money in is mint green, money out is coral; red is kept for delete and
  "over budget". `KharchaExtras` holds the colours Material has no role for.
- **Type** (`Type.kt`): fonts in `res/font`. Plus Jakarta Sans is the default; Manrope, Figtree,
  Space Grotesk, Google Sans and Poppins can be chosen. All of them draw ₹ themselves. The
  first four are variable fonts (one file, every weight). Google Sans (SIL Open Font License,
  from Google Fonts) is cut down to Latin letters, digits and money signs with only its weight
  axis kept, which takes it from 5 MB to about 130 KB; its weights stop at 700. Poppins has no
  variable file, so it ships as four files (400 to 700), and it has no same-width digits, so
  columns of money line up a little less neatly. Use `MaterialTheme.typography` or `KharchaType` (hero, figure, amount, eyebrow, key);
  both follow the chosen typeface. No one-off sizes, except the hero amount, which shrinks by
  length so it always fits one line. Never name a font family in a screen.
- **Shape** (`Theme.kt`): soft and round, radii 8 / 14 / 22 / 28 / 36. A sheet is shown as its
  first letter on a shape from Material's shape library; a category is a coloured circle with
  an icon.
- **Motion**: `MotionScheme.expressive()`. Amounts roll when they change, chart bars spring up,
  the ring chart sweeps round, the shape in the hero card turns slowly.
- **Phone colours**: an optional setting swaps iris for the wallpaper palette (Android 12 and
  newer). Iris is the default.
- **Look options** (Settings, Appearance; `Look` in `Theme.kt`): theme (automatic, light, dark),
  pure black for the dark theme, six accent colours, six typefaces plus the phone's own, four
  text sizes, three corner styles. The other accents are not separate palettes: `withAccent`
  turns every iris-tinted colour of the scheme to another hue, so one scheme stays the source.
- **The tree** (`ui/habit/Tree.kt`): the streak as a plant in six stages, at 0, 1, 3, 7, 14 and
  30 days. It is an illustration, drawn by hand like the charts. Until today is logged its
  leaves are drawn dry ("thirsty").
- **The home dashboard** (`ui/home/DashboardCards.kt`, sums in `domain/Dashboard.kt`): one card
  per question, each answered with a picture. Bars for the last seven days and a ring for
  this month by category come first, right under the total; this month against the same day of
  last month and one bar cut by the way of paying come after the streak, friends and group
  cards. Sheet names sit as chips so a sheet is still one tap away.
- **Widgets** cannot use Compose or the theme: they are XML layouts (`res/layout/widget_*.xml`)
  in fixed brand colours, filled in by `platform/Widgets.kt`. The tree reaches them as a
  bitmap from `platform/HabitArt.kt`.
- **The mark**: a ring chart with one slice lifted out. Launcher icon:
  `res/drawable/ic_launcher_foreground*.xml`; in the app: `KharchaLogo` in `Basics.kt`.

Rules:

- Use Google's real Material components. `ui/components/` only picks a component and fills its
  slots; it draws nothing by hand except the three charts, the logo and the streak tree,
  which Material has no component for.
- Inside a list operation (`map`, `joinToString`, `remember { }`) a composable such as `money()`
  cannot be called. Read `LocalSensitive.current` once outside and use `Money.format` inside.
- Use the Expressive version where one exists: `HorizontalFloatingToolbar` with its FAB (the
  bar at the bottom of home and of a sheet), buttons and icon buttons with `shapes`,
  `ToggleButton` groups, `SegmentedListItem`, `TopAppBar` with subtitle,
  `LinearWavyProgressIndicator`, `LoadingIndicator`, `MaterialShapes`. Otherwise use the
  standard Material 3 one (switch, cards, text fields, sliders, snackbar, dialogs, bottom
  sheets, date and time pickers, menus).
- Before using a Material API not already used in this repo, check its exact signature in the
  library source (Material 3 `1.5.0-rc01`; the sources jar is on Google's Maven). There is no
  local compiler to catch a wrong guess.
- Every amount shown on screen goes through `money()` or `moneySigned()` in `Basics.kt`, so
  "Sensitive mode" can hide it. `AppBar` puts the eye (`SensitiveToggle`) in every top bar by
  itself; `setSensitive` is the one place that switches the mode, and it asks for a fingerprint
  before showing amounts again.
- Haptics go through `rememberHaptics()` and follow the phone's touch-feedback setting.
- The root `Surface` sets the content colour once, so icons and text are never dark on dark.
- Pickers are bottom sheets (`Sheets.kt`), not separate screens, so a form never loses its place.

## 6. Architecture

One Gradle project at the repo root, single `app` module, package `com.kharcha.app`, app id `com.yumelabs.kharcha` (they differ on purpose, see section 4).

- **Stack**: Kotlin, Jetpack Compose, Navigation 3, kotlinx.serialization (JSON), coroutines
  and Flow, Material 3 `1.5.0-rc01`. For Mandli only: Firebase Auth and Firestore (through the
  Firebase BoM), Android's Credential Manager with `googleid` for "Continue with Google", Play
  services' code scanner, and ZXing `core` to draw a QR. Versions are in `gradle/libs.versions.toml`.
- **No database.** No Room, no SQLite, no DataStore. See section 7.
- **No dependency-injection framework.** `AppContainer` builds everything once.
- **Almost no ViewModels.** The whole data set is in memory as a `StateFlow`, so a screen is a
  plain composable that collects it and works out what to show with `remember`. Form state uses
  `rememberSaveable` (with `jsonSaver` for whole objects). The only ViewModel is `NavViewModel`,
  which keeps the back stack and the snackbar host across rotation.
- **Two things use the internet.** `data/RatesRepository.kt` downloads exchange rates, and
  `data/Cloud.kt` is the Google sign-in and the Mandlis (Firebase Auth and Firestore). Nothing
  from the files on the phone is ever uploaded. Keep it that way.
- **`Cloud` is switched off without `app/google-services.json`.** `app/build.gradle.kts` reads
  that file (if it exists) into `BuildConfig.FIREBASE_*` and `GOOGLE_WEB_CLIENT`, per package
  name, and `Cloud` starts Firebase by hand from those. Google's `google-services` Gradle plugin
  is not used, because it fails the build when the file is missing. With blank values
  `Cloud.available` is false, no Firebase code runs, and the screens say so.
- **Mandli writes never wait.** Firestore keeps its own copy on the phone, so `saveEntry`,
  `setDeleted`, `rename` and `leave` return at once and are sent when there is a network. Only
  joining (the code is looked up on the server), signing in and deleting the account need one. ("Ask Gemini" and "Pay by UPI"
  hand text to another app through Android's share and view intents, when the person taps them.)
- **Background work without a server**: one alarm at a time (`platform/Reminders.kt`,
  `AlarmManager`, inexact, no special permission), always set for the next thing due: the next
  reminder time (`platform/Nudges.kt`: one, three or six a day), the daily backup, or just after
  midnight when a widget is on the home screen (so the widgets start the new day). `DailyReceiver`
  calls `AppContainer.dailyTick`, which fills in repeats, writes the automatic backup, posts
  the reminder that is due (never the same one twice: `Settings.lastNudge`), redraws the
  widgets and sets the next alarm. `BootReceiver` sets the alarm again after a restart.
- **Taps from outside** (a widget, a notification, a launcher shortcut from `platform/Shortcuts.kt`) reach `MainActivity` as an intent action
  listed in `platform/Launch`; `KharchaRoot` then opens the right screen.

| Folder (under `app/src/main/java/com/kharcha/app/`) | Job |
|---|---|
| `core/model/Models.kt` | Every stored class: `Sheet`, `Item`, `Category`, `AppData`, `Settings`, `Rates` |
| `core/model/Mandli.kt` | The Mandli values (`Mandli`, `Member`, `MandliEntry`, `Transfer`). Plain classes with no cloud code in them, and not stored in the files |
| `data/Cloud.kt` | Google sign-in and the Mandlis: the only code that talks to Firebase |
| `domain/MandliMath.kt` | The sums of a Mandli: equal shares, balances, the fewest payments, the month, the message for the group chat |
| `platform/Qr.kt` | Join codes, the invite link inside the QR, Play services' scanner, the QR's squares |
| `ui/mandli/` | The Mandli list, one Mandli, the shared-expense form, the account screen |
| `core/util/` | `Money`, `Dates` (periods, repeats), `Calc` (the keypad's calculator), `Csv`, `Currencies`, ids |
| `data/JsonFile.kt` | The storage layer: one value, one JSON file, a `StateFlow` in memory |
| `data/Ledger.kt` | The rules for changing sheets, categories and items |
| `data/Exchange.kt` | Backup, shared sheet, CSV out and in |
| `data/Compat.kt` | Reading a backup or the data file from any version: the normal way first, then entry by entry so one bad entry never costs the rest |
| `data/RatesRepository.kt`, `ImageStore.kt`, `Seed.kt` | Exchange rates; receipt pictures; default categories and sample data |
| `domain/Summaries.kt` | Pure sums: totals, day groups, filters, search, stats, trends, budget, who owes whom, the streak |
| `domain/Guess.kt` | Guessing the category and the way of paying from the words of a note |
| `domain/Habit.kt` | The tree's stages, gems, bringing a broken streak back, the words about today |
| `domain/Dashboard.kt` | The sums behind the home screen's charts |
| `domain/Splits.kt` | The sums of an equal split: heads (you, friends, people you pay for) and each friend's part |
| `domain/Insights.kt` | The "where could I save" rules, the text for Ask Gemini, the quick look used by home, widgets and the reminder |
| `platform/` | Android-only bits: app lock, launcher icon switch, printing, sharing, the alarm and notifications (`Reminders`, `Nudges`), automatic and one-tap backup (`AutoExport`), widgets (`Widgets`), the tree as a picture (`HabitArt`) |
| `ui/<screen>/` | One folder per group of screens |
| `ui/components/`, `ui/theme/`, `ui/icons/` | The design system |
| `ui/nav/` | Routes (one key per screen), the `Navigator`, snackbar messages |
| `ui/KharchaRoot.kt` | Theme, the welcome (`ui/onboarding`: intro pages, sign in or skip, first sheet), lock, and the list of every screen |

Two more source folders sit beside `main`: `app/src/test` (plain tests that need no phone:
old backups and the split sums, run by the cloud build before the APK is made) and
`app/src/androidTest` (the walkthrough robot, section 8).

Icons are Material Symbols Rounded as vector drawables, listed in `ui/icons/Ic.kt`. To add one,
drop its outline and filled XML in `res/drawable` (without the `android:tint` line) and add its
name to the enum. Category icons are stored by name in the data file, so never rename or remove
an entry. `ui/icons/IconGroups.kt` decides which icons the category picker offers.

The launcher icon is chosen with `activity-alias` entries in the manifest (one per icon, one
enabled at a time); `MainActivity` has no launcher entry of its own.

## 7. Data rules

Three JSON files in the app's private folder, each wrapped by a `JsonFile`:

| File | Holds |
|---|---|
| `kharcha.json` | `AppData`: sheets, categories, items, friends, goals, "nothing spent" days |
| `settings.json` | `Settings` |
| `rates.json` | `Rates`: downloaded and hand-set exchange rates |

Pictures are JPEG files in `images/` beside them.

- **Saving is safe.** A change is applied in memory at once and written a moment later: to a
  new file first, which then replaces the old one, with the previous file kept as `.bak`.
- **The files must stay readable forever.** Every new field needs a default. Never rename or
  remove a field or an enum entry. `KharchaJson` ignores unknown fields, so an older app can
  open a newer file.
- **Old backups are a promise.** `app/src/test/resources/backups/` holds copies of the
  `kharcha.json` that earlier versions wrote. `BackupCompatTest` opens them all on every build.
  Never edit or delete one. When `Models.kt` changes, add a new copy written the new way and a
  test for it.
- **One bad entry never costs the rest.** `data/Compat.kt` reads a file the normal way first.
  If that fails it reads each sheet, item, friend and goal by itself and leaves out only the
  ones it cannot understand. The data file on the phone is read with the same safety net, and
  the unreadable original is kept beside it as `.unreadable`. A file that is not a Kharcha file
  at all is refused, so it can never be offered as a "replace everything".
- **Money is whole minor units** (paise, cents) in a `Long`, with its currency code. Never
  floating point. `Money` knows how many decimals each currency has.
- **An item keeps its own exchange rate** (`Item.rate`: sheet-currency units per one unit of the
  item's currency), frozen when it is saved, so old totals do not move when rates change.
  Changing a sheet's currency re-prices its items and is refused if a rate is missing.
- **Deleting is soft.** `deletedAt` marks a thing as in the trash. Only "Empty trash", or 30
  days passing, removes it and its pictures.
- **A transfer is two items** (an expense in one sheet, an income in the other) sharing a
  `transferId`. They are always saved, changed and deleted together. Stats and trends leave
  transfers out; a sheet's balance counts them.
- **Pending items** are listed under "Pending" and left out of every total.
- **Two views of money.** `totals()` is the cash view: what really left or reached the pocket.
  `spendTotals()` and `Item.own()` are the spending view: what something cost YOU. Sheet
  balances use the cash view; stats, trends, budgets and insights use the spending view.
- **Split bills.** On an expense you paid, `splits` lists what each friend owes back; your own
  share is the rest. The cash view counts the full amount, the spending view only your share.
- **People you pay for** (`Item.covered`, a count) shared the bill but are not in Friends: a
  parent, a guest. An equal split divides by every head (`domain/Splits.kt`: you + friends +
  covered), each friend owes one part, and the covered parts stay inside your own share. Nobody
  owes for them and they have no name or balance. With typed amounts `covered` is 0, because
  whatever is not typed is already yours. Sums are rounded down, so the spare paisa is yours.
- **A bill a friend paid** has `payer` set and its amount is your share. It counts as spending
  but is left out of the cash view, because nothing has left your pocket yet.
- **Settling up** is an item with `settles` set (income = they paid you, expense = you paid
  them). It moves the cash balance and nothing else: like a transfer, it is not spending or
  income. `Item.isMovement` is true for both transfers and settle-ups.
- **A loan** is a `settles` item with `loan = true`: an expense is money you gave a friend, an
  income is money they gave you. The sums are exactly those of a repayment (it moves the cash
  balance and the friend's balance, and is neither spending nor income); only the words differ
  ("Lent to Rahul"). It is made from a friend's page ("I gave money", "I got money") or on the
  item form ("Lent to a friend"), which is also how an old "pending" item becomes a loan.
- **The typed sum** (`Item.expr`) is kept only when the amount was a sum ("20×5÷2"), with any
  dangling last key removed. The form shows it again only if it still comes to the saved amount.
- **Guesses are never stored.** `domain/Guess.kt` works the category and the way of paying out
  from the note each time: your history first, then category names, then a built-in word list.
  The form stops guessing a field once it has been picked by hand, and never guesses over a
  saved item.
- **Gems** earned are counted, not stored: 5 for every day logged and 15 more for every 7 days
  logged. Only `gemsSpent` and `repairedDays` (days bought back, 20 gems each, within 3 days)
  are stored. A bought-back day keeps the streak whole but earns no gems.
- **Who owes whom** is never stored. `AppData.dues()` works it out from items every time:
  plus their share of bills you paid, minus your share of bills they paid, adjusted by
  repayments, per currency.
- **The streak** is not stored either. A day counts when an item was created on it
  (`Item.createdAt`) or it is listed in `noSpendDays`. `AppData.streak()` counts back from today.
- **Goals** only keep count (`Goal.deposits`). They do not move money between sheets.
- **Repeats**: exactly one item per chain carries the `repeat` rule. When the app opens,
  `Ledger.materializeRepeats` writes the copies that came due and hands the rule to the newest.
- **Ids are random UUIDs** made on the phone, except the default categories, which have fixed
  ids so two fresh installs can merge without duplicates.
- **Merge** (`Ledger.merge`): for anything both sides have, the one with the later `editedAt`
  wins. This is the only "sync" there is.
- **Time** is UTC milliseconds. "Today" and "this month" are worked out in the phone's timezone.
- **A Mandli is not in the files.** It lives in Firestore: `mandlis/{id}` (name, currency, code,
  `memberIds`, `members`: uid to name and UPI address), `mandlis/{id}/entries/{id}` (one
  `MandliEntry`) and `invites/{code}` (which Mandli a join code opens). Backups, CSV and the
  trash know nothing about it. `firestore.rules` at the repo root says who may read and write:
  members only, an entry can be changed only by whoever added it, and anybody who knows the code may add themselves and nobody else. The owner
  pastes that file into Firebase Console; nothing deploys it. Change the rules and `Cloud.kt`
  together.
- **A Mandli entry is an expense or a payment, with one sum for both.** `paidBy` is credited with
  what the `shares` add up to and each person in `shares` is debited their share. A payment
  (`settle = true`) has one share: the receiver. Balances always add up to zero.
- **Equal shares must be the same on every phone**: the spare paise go one each to the first
  people in id order (`equalShares`). Never round per phone.
- **Only the person who added a Mandli entry can change or delete it** (owner's rule of
  2026-12-15: a flatmate deleted his expense). `MandliEntry.by` is who added it. The rules refuse
  an update by anyone else and refuse erasing outright; the app shows other people's expenses
  read-only and lets only the recorder take back a "paid" mark. Keep the rule and the screens in step.
- **Deleting a Mandli entry is soft** (`deleted = true`), so "Undo" works and other phones hide it.
  Leaving a Mandli removes you from `memberIds` but keeps your name in `members`, so old expenses
  still read right. Deleting the account also blanks that name to "Former member".
- **`Settings.myUpi`** is the owner's own UPI address. It stays on the phone until he is in a
  Mandli; then it is copied into that Mandli's `members` so the others can pay him.
- **A Kharcha file** (backup or shared sheet) is a ZIP with `kharcha.json` (`KharchaFile`,
  `format = 1`) and an `images/` folder.

## 8. Build and test

- **Never try to compile locally.** The owner's machine has no JDK or Android SDK.
- **Two channels** (`docs/RELEASE.md` is the owner's guide; keep it in step with the workflows):

  | Channel | Build type | App id | Name | Signed with | Built |
  |---|---|---|---|---|---|
  | Dev | `dev` (a copy of `release`) | `com.yumelabs.kharcha.dev` | Kharcha Dev, amber icon (`app/src/dev/res`) | preview key | every merge to `main` that changes the app |
  | Stable | `release` | `com.yumelabs.kharcha` | Kharcha | Play upload key | a tag `vX.Y.Z` |

  The `debug` build type is only for the walkthrough robot. It is not a channel.
- **Workflows** (every action is pinned to a commit):
  - `ci.yml`, on every pull request and push to `main`: runs the tests and `:app:assembleDev`
    when anything but docs changed; `Check` is the one status to wait for; on `main` the APK
    replaces the rolling `dev` release
    (https://github.com/nayan-dey/expenses/releases/download/dev/kharcha-dev.apk).
  - `release.yml`, on a tag `vX.Y.Z` (or by hand for an existing tag, with a Play track): refuses
    a commit that is not on `main` and a run without the four `KHARCHA_*` keystore secrets; runs
    the tests; builds the APK and AAB; makes the GitHub release `Kharcha vX.Y.Z` as a draft and
    publishes it once the files are attached; uploads the AAB to Play with
    `r0adkll/upload-google-play` only if `PLAY_SERVICE_ACCOUNT_JSON` is set.
  - `walkthrough.yml`: see below.
- **Versions** come from `.github/scripts/version.sh`: code `1000 + commits on main`, name from the
  tag (Stable) or `next patch-dev.<commit>` (Dev). A stable tag must be on a newer commit than the
  one before it, or Play refuses the code.
- **Where Play stands** (2026-12-11): the upload key exists and its four secrets are saved.
  `PLAY_SERVICE_ACCOUNT_JSON` is not saved. The app is **not created in Play Console yet**: the
  owner does that and the first upload by hand (`docs/RELEASE.md`, Step 2; answers in
  `docs/PLAY_LISTING.md`). The privacy policy page is `PRIVACY.md`; store pictures were made outside the repo on 2026-12-15.
- **Mandli runs on the owner's Firebase project `kharcha-193ab`** (made 2026-12-15, steps in
  `docs/MANDLI_SETUP.md`). `app/google-services.json` is in the repo (it is not a secret). It has
  two apps: `com.yumelabs.kharcha` (preview and upload SHA-1s) and `com.yumelabs.kharcha.dev`
  (preview SHA-1). So Dev, Stable and `debug` builds all have Mandli on. Play's own app-signing
  SHA-1 is not added yet: a build installed from Play cannot sign in until it is.
- The walkthrough also uploads its `debug` APK (`kharcha-debug-apk` artifact): the only build
  with the stable app id that is signed with the preview key, used to try Mandli before a release.
- **`docs/PLAY_LISTING.md` must stay true.** A new permission, or anything sent off the phone,
  changes the data safety answers and the privacy policy: fix them in the same change.
- The old rolling `preview` release (builds 0.1.x, id `com.kharcha.app`, preview key) is retired.
  It is a different app to Android than Stable (different id): back up there, restore in Stable.
- Before any APK is built, the workflow runs the plain tests in `app/src/test`
  (`./gradlew :app:testDebugUnitTest`): old backups must open and the split sums must be right.
  If one fails, nothing is published. Fix the code, not the saved backup.
- To see the screens, start the walkthrough by hand on your branch
  (`gh workflow run walkthrough.yml --ref <branch>`), or put `[shots]` in the pull request's title
  or body so the squash commit carries it. It takes about half an hour. `.github/workflows/walkthrough.yml` runs `app/src/androidTest/.../WalkthroughTest.kt` on a
  cloud emulator and uploads screenshots as the `kharcha-walkthrough` artifact
  (`gh run download <run id> -R nayan-dey/expenses`).
- The walkthrough uses UI Automator (tap by on-screen text). Do not wait for the app to go
  "idle": the turning hero shape never stops, so that wait would hang.
- When a screen or its wording changes, update the matching step in `WalkthroughTest.kt`.
- The robot finds a thing, then taps it; if the screen redraws in between, the tap is retried
  (`tap` in the test). The home screen is long now, so `goHome` scrolls it back to the top.
- The app lock needs the `USE_BIOMETRIC` permission in the manifest. Without it Android throws
  instead of showing its unlock sheet (this crashed the app once). `Biometrics.ask` can no
  longer crash: every failure ends in `onResult(false)` or `onBroken`.
- A build that compiles is not a screen that works. Say which screens were actually seen.
- The signing key in `keystore/` is a throwaway so Dev builds install over each other. Its
  password is in the build file, the repo was public until 2026-12-11, and it is not a Play key.
- Do not commit screenshots or exports of the owner's real data.

## 9. The iOS app, as a reference (behaviour only)

What was learned from the owner's screenshots. Use it to understand what is expected, not how
it should look.

- Home lists sheets (name, total, last edited, item count), with search and a + button.
- A sheet shows a summary card (currency, period, total, expense, income), a list tab and a
  "Pending" tab, then items grouped by day with a daily total.
- The item form: Expense / Income / Transfer, amount with a calculator keypad, currency, notes,
  merchant, category with suggestion chips, sheet, date, time, pending, repeat, image.
- Periods: As of today, This year, This month, This week, Today, Custom.
- Settings: Pro, Sync (iCloud), Categories, Export, Import, Trash, Appearance, App icon, Sort
  sheets by, Print settings, Preferred currency, Privacy, Sensitive mode, About.
- Its sheet menu: Stats, Trends, Exchange rate, Select, Print, Export, Import, Edit sheet.

Where Kharcha differs on purpose: backup and merge instead of iCloud sync; a floating toolbar
instead of a bottom search bar; budgets, an all-sheets total, a trash for items, duplicate, and
"last month" as a period are additions.

## 10. Open questions

Remove each one when it is answered, and record the answer in the right section.

1. **Google Play listing.** Before the app can be created in Play Console the owner must choose:
   the support email shown on the listing, and the store
   pictures (512 icon, 1024 × 500 feature graphic, phone screenshots), which are not made yet.
2. **Receipt scanning.** Not built: the usual on-device library (Google ML Kit) sends usage
   statistics to Google, which breaks the "nothing leaves the phone" rule. Decide whether that
   trade is acceptable or whether to go without.
3. **Sync of your own sheets.** The iOS app syncs through iCloud. Kharcha has backup, merge and
   shared-sheet files. Mandli now has a sign-in and a cloud database, but personal sheets were
   deliberately left out of it. Should they be offered as an opt-in cloud backup later?
11. **Mandli has never run signed in.** The Firebase project exists since 2026-12-15, but
    nothing about sign-in, joining, the QR scanner, offline sending or the security
    rules has been tried, on an emulator or a phone. The rules in particular need a real test:
    a member reading, a stranger refused, a join by code.
12. **Mandli ideas not built**: repeating house bills (rent, wifi), a category on shared
    expenses, "add my part to my Personal sheet", a notification when a flatmate adds something,
    receipt pictures on shared expenses, and a join link that opens the app directly.
13. **The privacy policy's contact** is the GitHub issues page. Play wants an email address on
    the listing; the same one should go in `PRIVACY.md`.
4. **CSV from the iOS app.** The importer matches column names loosely, but it has not been
   tried with a real export from the iOS app.
5. **UPI.** Payments could be logged automatically by reading bank SMS, but that needs a
   sensitive permission. Until the owner asks for it, UPI is a tag you set on the item.
7. **Smarter insights.** The rules in `domain/Insights.kt` are fixed sums. Which categories count
   as "essential" is a fixed list of the default category ids; it should become a per-category
   switch if the owner's own categories are judged wrongly.
9. **Reminders after an update.** `Settings.nudges` defaults to 6, so anyone who already had
   the daily reminder on gets six a day after updating. The owner asked for "5-6"; if that
   proves too many, the screen offers once, three times or six.
10. **Gem prices.** 5 a day, 15 a week, 20 to mend a day, 3 days at most: picked by the agent.
8. **Widgets follow the theme?** They use fixed brand colours. Following light and dark, or the
   chosen accent, needs separate layouts or Glance.
6. **Shrinking the APK.** R8 is off (`isMinifyEnabled = false`). Turn it on once the app has
   been used on real phones.

## 11. Change log

Newest first. One line per change to this file.

- 2026-12-16: the tour (`ui/onboarding/Tour.kt`, `Settings.tourSeen`).
- 2026-12-16: quick add: drag the + up for income (`ActionDock`), launcher shortcuts (`platform/Shortcuts.kt`).
- 2026-12-16: Mandli is called "Groups" on screen; the QR and code are on the group's page.
- 2026-12-16: Gullu the mascot removed everywhere (home, habit screen, intro, widgets,
  notifications); the week bars and the category ring moved up under the total. Sections 3 to 6.
- 2026-12-15: only the person who added a Mandli entry can change or delete it (`firestore.rules`,
  read-only view of other people's expenses). The owner must publish the new rules.
- 2026-12-15: `app/google-services.json` added (project `kharcha-193ab`, both app ids); the
  walkthrough uploads its debug APK; the first-sheet page was made shorter so it fits one screen.
- 2026-12-15: Mandli (shared groups in Firebase), Google sign-in with "Skip", intro pages, account
  screen, `firestore.rules`, `docs/MANDLI_SETUP.md`; the privacy policy and the Play answers now
  describe the sign-in. The "no account, no server" rule became "for your own money" with Mandli as
  the one exception. Sections 3, 4, 6, 7, 8 and 10 updated.
- 2026-11-17: Third batch: the typed sum is kept (`Item.expr`), category and "paid with" are
  guessed (`domain/Guess.kt`), loans (`Item.loan`), the eye in every top bar with a fingerprint
  to show amounts, one-tap backup, Google Sans and Poppins, the app lock crash fixed
  (`USE_BIOMETRIC`), Gullu the mascot, gems and streak rescue (`domain/Habit.kt`), reminders up
  to six a day, wide and large widgets, the home dashboard (`domain/Dashboard.kt`), and the
  "everything is unlocked" card removed from Settings. Sections 3 to 8 and 10 updated.
- 2026-11-17: Split bills can include people you pay for (`Item.covered`) and can be typed by
  hand ("Equally" or "Type amounts"). Old backups are now guarded: `data/Compat.kt`, saved
  copies under `app/src/test/resources/backups`, `BackupCompatTest` in the cloud build.
  Sections 3, 4, 6, 7 and 8 updated.
- 2026-11-14: Second batch built: friends and splits, paid-with, insights, Ask Gemini, streak
  tree, goals, reminder, automatic backup, widgets, look options. Sections 3 to 7 and 10 updated.
- 2026-11-14: File created with the first version of the app. Second batch of features (friends,
  widgets, reminders, insights, streak, goals, auto-export) recorded as planned.
- 2026-12-11: Dev and Stable channels, pull-request workflow, release workflow with Play upload,
  private upload key, `CONTRIBUTING.md`, `docs/RELEASE.md`, `docs/PLAY_LISTING.md`. Repo made
  private. Name Kharcha, Google Play account Yume Labs.
- 2026-12-11: app id changed to `com.yumelabs.kharcha` (Play refused `com.kharcha.app`); the release
  `v1.0.0` built with the old id was deleted and cut again.
- 2026-12-11: repo made public for downloads; `kharcha.apk` added to stable releases as a
  fixed-name file; `PRIVACY.md` published (the same text as in `docs/PLAY_LISTING.md`: keep the
  two in step).
