# Switching Mandli on (one time)

Mandli, the groups that share expenses between phones, is the one part of Kharcha that needs a
server. The server is a free Firebase project (Firebase is Google's ready-made sign-in and
database). Until the steps below are done, every build shows "Mandli is not switched on yet" and
the rest of the app works as always.

Only the owner can do these steps, because they happen in the owner's Google account. They take
about fifteen minutes.

## 1. Make the project

1. Open https://console.firebase.google.com and sign in with the Yume Labs Google account.
2. **Add project**, name it `Kharcha`. Google Analytics: **off** (the app has no analytics, and
   the privacy policy says so).

## 2. Add the two Android apps

Dev and Stable are two different apps to Firebase. In **Project settings → Your apps → Add app →
Android**, add both:

| | Package name | SHA-1 fingerprint |
|---|---|---|
| Stable | `com.yumelabs.kharcha` | `8A:66:78:84:C0:7D:4F:27:4E:C6:94:B5:21:E1:1E:A2:56:2E:78:10` (the upload key) |
| Dev | `com.yumelabs.kharcha.dev` | `F2:A8:0E:E5:5B:DA:C3:40:3B:6D:1A:BC:F7:53:7B:4C:88:A1:2B:BD` (the preview key) |

For Stable add a **second** fingerprint as well: the one Google Play signs with. Find it in Play
Console, **Test and release → App integrity → App signing → App signing key certificate →
SHA-1**. Without it, Google sign-in works in the APK from GitHub but fails in the app installed
from Play.

A fingerprint is not a secret: it only says which key signed the app.

## 3. Switch on sign-in and the database

1. **Build → Authentication → Get started → Sign-in method → Google → Enable**. Pick a support
   email and save.
2. **Build → Firestore Database → Create database**. Location: `asia-south1 (Mumbai)`. Start in
   **production mode**.
3. In Firestore, open the **Rules** tab, replace everything with the contents of
   [`firestore.rules`](../firestore.rules) from this repo, and **Publish**. These rules are what
   keeps one Mandli's expenses away from everybody who is not in it. Whenever that file changes
   in the repo, paste it again.

## 4. Give the app its settings

1. **Project settings → Your apps → `google-services.json` → Download** (after step 3, so the
   file includes the Google sign-in details).
2. Put the file at `app/google-services.json` in the repo, through a pull request like any other
   change. It is not a secret: every copy of the app carries these values. What protects the data
   is step 3's rules and the fingerprints of step 2, not this file.

The next Dev build has Mandli switched on.

## 5. Before it goes to Google Play

- Play Console **App content → Data safety** and **Privacy policy** must match
  [`docs/PLAY_LISTING.md`](PLAY_LISTING.md), which now describes the sign-in and Mandli.
- Play asks every app with accounts for an **account deletion link**. Use
  `https://github.com/nayan-dey/expenses/blob/main/PRIVACY.md#deleting-your-account`.

## What it costs

Firebase's free plan (called Spark) has daily limits on reads and writes that a few thousand
active people will not reach. Past that, Firebase asks for a card and bills by use. Check the
current limits at https://firebase.google.com/pricing before a big launch.

## If something does not work

| What you see | Likely reason |
|---|---|
| "Mandli is not switched on yet" | The build has no `app/google-services.json`, or it has no entry for that package name |
| "Could not sign in" every time | The SHA-1 of the key that signed this build is not in step 2, or Google sign-in is not enabled |
| Signed in, but creating or joining fails | The rules of step 3 were not published |
