# Google Play listing: the answers

What to type in Play Console for Kharcha (`com.yumelabs.kharcha`). Each answer was checked against the
code on 2026-12-11. If the app starts doing something new (a new permission, anything sent off the
phone), fix the answer here and in Play Console in the same change.

## Store listing

- **App name** (30): `Kharcha`
- **Short description** (80): `A private money tracker. No account, no ads, everything stays on your phone.`
- **Category**: Finance. **Tags**: budgeting, expense tracker.
- **Contact email**: the Yume Labs support address (public on the listing).
- **Full description** (4000):

```
Kharcha is a money tracker that keeps everything on your phone. There is no account to make, no
server, no ads and nothing to buy.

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

The only thing Kharcha goes online for is downloading currency exchange rates, and you can switch
that off. Nothing you write ever leaves your phone unless you share it yourself.
```

## App content (the "Set up your app" tasks)

| Task | Answer |
|---|---|
| Privacy policy | The web address of the page with the text below |
| App access | All functionality is available without special access (no sign-in) |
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

- Does the app collect or share any of the required user data types? **No.**
- Why: everything typed is stored in files on the phone. The app has no account, no analytics, no
  crash reporting and no ads. The one network request downloads public currency rates and sends
  nothing about the user (it is a plain download; like any download, the server sees the phone's
  internet address).
- Is data encrypted in transit? Not applicable (nothing is sent). Can users ask for deletion? Not
  applicable: uninstalling the app, or **Settings → Backup → Erase everything**, removes it all.

### Permissions, if Google asks

| Permission | Why |
|---|---|
| Internet | Download currency exchange rates. Can be switched off in the app |
| Notifications | The optional reminders through the day |
| Run at start-up | Set the reminder alarm again after the phone restarts |
| Biometric | Show Android's own unlock sheet for the app lock. The app never sees a fingerprint |

## Privacy policy (put this on a public web page)

```
Kharcha privacy policy

Last updated: 11 December 2026

Kharcha is made by Yume Labs. This page says what the app does with your information.

Short version: what you write in Kharcha stays on your phone. We do not have a server, we do not
have accounts, and we never receive your data.

What the app stores
Everything you enter (items, amounts, notes, sheets, categories, friends, goals, receipt pictures
and settings) is saved in the app's own storage on your phone. Nobody else can read it, and it is
never sent to us or to anybody else.

What the app sends
Nothing about you. The app goes online for one thing: downloading public currency exchange rates
from fawazahmed0/exchange-api (served by jsDelivr) and, if that fails, from open.er-api.com. This is a plain download. Those services see your phone's internet address, as
any website does. You can switch rates off in Settings.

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
Use Settings, Backup, Erase everything, or uninstall the app. Because we hold nothing, there is nothing
for us to delete.

Children
Kharcha is not aimed at children under 13.

Changes
If this policy changes, the new text is published on this page with a new date.

Contact
<the Yume Labs support email address>
```
