# Google Play listing: the answers

What to type in Play Console for Kharcha (`com.yumelabs.kharcha`). Each answer was checked against the
code on 2026-12-11. If the app starts doing something new (a new permission, anything sent off the
phone), fix the answer here and in Play Console in the same change.

## Store listing

- **App name** (30): `Kharcha`
- **Short description** (80): `A private money tracker. No ads, no sign-up needed. Split bills with your flatmates.`
- **Category**: Finance. **Tags**: budgeting, expense tracker.
- **Contact email**: the Yume Labs support address (public on the listing).
- **Full description** (4000):

```
Kharcha is a money tracker that keeps your own records on your phone. There is no sign-up, no ads
and nothing to buy. Sign in with Google only if you want a Mandli, a group that shares expenses.

WRITE IT DOWN FAST
• Expenses, income and transfers, typed on a keypad that also adds, subtracts, multiplies and divides
• The category and how you paid are picked for you from what you type
• Receipt pictures, pending items and items that repeat

SHEETS FOR EVERYTHING
• Separate sheets for yourself, a trip or a shared flat, each in its own currency
• Pay in another currency and it is converted for you

SEE WHERE IT GOES
• A dashboard with the last seven days, this month by category and how you paid
• Stats, trends and a monthly budget for each sheet
• Insights: where the week went and what a small change would save

MANDLI: SHARE THE HOUSE BILLS
• Make a group for your flat or a trip and invite the others with a code or a QR
• Everyone adds what they paid and picks who it is split between
• See who pays whom in the fewest payments, pay by UPI, send the month to the group chat
• Works with no network: what you add is sent when the network is back

FRIENDS
• Split a bill equally or type each share
• See who owes whom, settle up, keep money you lent apart from spending

A DAILY HABIT
• Gullu the mascot, a streak that grows into a tree, gems that rescue a missed day
• Reminders through the day, saving goals and four home-screen widgets

YOURS
• Light, dark or pure black, six colours, six typefaces
• App lock, amounts hidden with one tap, blocked screenshots
• Back up everything to one file, export and import CSV, share a sheet with another phone

Your own sheets never leave your phone unless you share them yourself. Kharcha goes online only
to download currency exchange rates, which you can switch off, and for Mandli if you use it.
```

## App content (the "Set up your app" tasks)

| Task | Answer |
|---|---|
| Privacy policy | The web address of the page with the text below |
| App access | All or some functionality is restricted: Mandli needs a Google sign-in. Give Google's reviewers a test Google account, or say that any Google account works |
| Ads | No, the app does not contain ads |
| Content rating | Category: Utility, productivity, communication or other. Answer No to every question (no violence, no user-to-user communication, no purchases, no location sharing). Expected rating: Everyone / 3+ |
| Target audience | 18 and over (it is a finance tool; not aimed at children) |
| News app | No |
| Data safety | See below |
| Government app | No |
| Financial features | Tick the budgeting or expense-tracking option if the form lists one; otherwise "none". The app gives no loans and no investment advice, moves no money and connects to no bank (paying a friend back only opens your own UPI app) |
| Health | None |
| Advertising ID | The app does not use an advertising ID |

### Data safety

- Does the app collect or share any of the required user data types? **Yes** (since Mandli; it was
  "No" before).
- Is all of it encrypted in transit? **Yes.** Can users ask for their data to be deleted? **Yes**:
  in the app under Settings, Account, Delete my account, and through the link
  `https://github.com/nayan-dey/expenses/blob/main/PRIVACY.md#deleting-your-account`.
- Collected, all of it **optional** (only after "Continue with Google"), **not shared** with other
  companies, used for **App functionality** and **Account management** only:

  | Data type | What it is |
  |---|---|
  | Personal info: Name | The Google account's name, shown to the members of your Mandlis |
  | Personal info: Email address | Kept with the sign-in; not shown to other members |
  | Personal info: User IDs | The sign-in's id |
  | Financial info: Other financial info | Expenses and payments written in a Mandli, and the UPI address if the user shares one |

- Not collected: location, contacts, photos, messages, device ids, purchase history, anything from
  the user's own sheets. No analytics, no crash reporting, no ads.
- The exchange-rate download sends nothing about the user.

### Permissions, if Google asks

| Permission | Why |
|---|---|
| Internet | Download currency exchange rates (can be switched off), and Mandli for people who sign in |
| Notifications | The optional reminders through the day |
| Run at start-up | Set the reminder alarm again after the phone restarts |
| Biometric | Show Android's own unlock sheet for the app lock. The app never sees a fingerprint |

## Privacy policy (put this on a public web page)

```
Kharcha privacy policy

Last updated: 15 December 2026

Kharcha is made by Yume Labs. This page says what the app does with your information.

Short version: your own records stay on your phone and we never receive them. There is one
optional online part, Mandli, for groups that share expenses. It needs a Google sign-in, and what
you put in a Mandli is stored online so its other members can see it.

What the app stores on your phone

Everything you enter for yourself (items, amounts, notes, sheets, categories, friends, goals,
receipt pictures and settings) is saved in the app's own storage on your phone. Nobody else can
read it, and it is never sent to us or to anybody else.

Mandli and the Google sign-in (optional)

You can use Kharcha without ever signing in. If you choose "Continue with Google", the app
receives your name and email address from Google and an id for your account. If you then make or
join a Mandli (a group that shares expenses), these are stored on Google's Firebase servers:

- your name, and the UPI address if you choose to share one, which the other members of your
  Mandlis can see;
- your email address, which is kept with the sign-in and is not shown to other members;
- the Mandlis you are in and every expense and payment written in them (amount, note, date, who
  paid, who it was split between), which all members of that Mandli can see.

This is used only to make Mandli work. It is not used for advertising, it is not sold, and it is
not shared with anybody outside the Mandli. It is sent over an encrypted connection. Scanning a QR
code to join uses the scanner built into Google Play services.

What else the app sends

The app downloads public currency exchange rates from fawazahmed0/exchange-api (served by
jsDelivr) and, if that fails, from open.er-api.com. This is a plain download that says nothing
about you. Those services see your phone's internet address, as any website does. You can switch
rates off in Settings.

No ads, no analytics, no tracking

The app contains no advertising, no analytics and no crash-reporting tools.

Backups and files you share

You can back up to a file, export CSV files and share a sheet. Those files go only where you send
them. If Android's own device backup is switched on, Google keeps a copy of the app's data in your
Google account under Google's terms; you can switch that off in your phone's settings.

App lock

If you turn on the app lock, Android checks your fingerprint, face or PIN. The app only learns
whether the check passed.

Deleting your data

What is on your phone: use Settings, Backup, Erase everything, or uninstall the app.

Deleting your account

In the app: Settings, Account, Delete my account. You leave every Mandli, your name there is
replaced by "Former member", your UPI address is removed and the sign-in is deleted. Expenses you
added to a Mandli stay, because they are the other members' records too, but they no longer carry
your name. If you cannot open the app, ask us at the contact below and we will delete the account
for you.

Children

Kharcha is not aimed at children under 13.

Changes

If this policy changes, the new text is published on this page with a new date.

Contact

<the Yume Labs support email address>
```
