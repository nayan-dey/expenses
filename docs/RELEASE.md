# Channels and releases

This page is for the owner. It explains the two channels of the app, how a change reaches each one,
how a stable release is cut, the one-time setup for Google Play, and how a build reaches real users
afterwards.

## The two channels

Both install side by side on one phone. Each keeps its own data.

| | Dev | Stable |
|---|---|---|
| Name on the phone | Kharcha Dev | Kharcha |
| Default icon | amber | iris (blue-violet) |
| App id | `com.yumelabs.kharcha.dev` | `com.yumelabs.kharcha` |
| Signed with | the preview key in the repo | the Play upload key |
| Built | on every merge to `main` that changes the app | when a tag `vX.Y.Z` is pushed |
| Download | [`dev` release](https://github.com/nayan-dey/expenses/releases/tag/dev): `kharcha-dev.apk` | [latest release](https://github.com/nayan-dey/expenses/releases/latest): `kharcha-vX.Y.Z.apk` and `kharcha-vX.Y.Z.aab` |

The repo is public: the links work without signing in. The newest Stable APK is always at
https://github.com/nayan-dey/expenses/releases/latest/download/kharcha.apk (each release also attaches it as `kharcha.apk`).

The code is the same in both. The one online part, Mandli, uses the same Firebase project in both
(`docs/MANDLI_SETUP.md`), so there is no "test" and "production" side:
the only difference is the name, the icon, the app id and the key.

**Moving your data between apps.** Dev and Stable do not see each other's data. In the app that
has the data: **Settings → Backup → Back up now** (the file lands in Downloads). In the other app:
**Settings → Backup → Restore** and pick that file.

**The old "Kharcha preview" app** (builds 0.1.x, from the retired
[`preview` release](https://github.com/nayan-dey/expenses/releases/tag/preview)) has the id
`com.kharcha.app`. That id turned out to be taken on Google Play by another developer, so Stable
and Dev use `com.yumelabs.kharcha`. The old app therefore stays on the phone as a separate, third app
and gets no more updates. Back up in it, restore in Stable, then uninstall the old one.

## How a change moves

1. A branch and a pull request. The **Check** status must be green (`.github/workflows/ci.yml`:
   it runs the tests and builds the Dev app, only when something that can change the app was touched).
2. Squash merge into `main`. A few minutes later the Dev app is on the `dev` release.
3. When you say so, a stable release is cut from a commit of `main`.

## Cutting a stable release

Only the owner decides this. Nobody, and no AI agent, tags a stable release without being told to.

1. Install the Dev build and use it. Its release notes name the commit it was built from.
2. Tag **that commit** `vX.Y.Z` and push the tag:

   ```
   git tag v1.0.1 <commit>
   git push origin v1.0.1
   ```

3. `.github/workflows/release.yml` starts. It refuses a tag whose commit is not on `main`, and it
   refuses to run without the four keystore secrets. It runs the tests, builds the APK and the app
   bundle (`.aab`, the file type Google Play wants) signed with the Play upload key, then makes the
   GitHub release **Kharcha vX.Y.Z**: first as a draft, public and marked latest only once both
   files are attached. The notes list the pull requests merged since the stable release before it.
4. If the secret `PLAY_SERVICE_ACCOUNT_JSON` is saved, the `.aab` is also uploaded to Google Play's
   **internal testing** track. Without it, nothing goes to Play and you upload the `.aab` to Play
   Console by hand.

The run ends with a summary on its page under the repo's **Actions** tab: the version, the upload
key fingerprint, and whether the app reached Google Play. A failed upload is shown in bold and the
run is marked red.

To run the release again for a tag that exists (for example after saving a secret): **Actions →
Release → Run workflow**, type the tag, pick a Play track. Google Play refuses a version code it
already holds, so a build that was uploaded once is refused the second time; that is expected.

## Version numbers

- **Version name.** Stable takes it from the tag: `v1.0.1` is `1.0.1`. Dev is the next patch after
  the newest stable tag and the commit: `1.0.2-dev.1a2b3c4`. Before the first stable tag exists,
  the next version counts as `1.0.0`.
- **Version code** (the number Android and Google Play compare) is `1000 + the number of commits on
  main up to the commit being built`. It is worked out in `.github/scripts/version.sh`.
  - It depends on the commit only, not on which workflow runs or how often.
  - `main` only moves forward (squash merges, never a forced push), so a newer commit always has a
    higher number. No ruleset is set on `main` to block a forced push, so this rests on the rule in `AGENTS.md`: never rewrite `main`.
  - For Google Play this means: a stable tag must be on a **newer commit** than the stable before
    it. The same commit cannot go to Play twice, and an older commit cannot follow a newer one.

## One-time setup

Secrets are saved in GitHub at **the repo → Settings → Secrets and variables → Actions**. A secret
can be written but never read back.

### Step 1: the upload key (done on 2026-12-11)

Google Play only accepts a build signed with the key it knows for that app, called the **upload
key**. For a new app, the key of the first upload becomes that key.

Kharcha's upload key was created on the owner's laptop and is saved in four secrets:
`KHARCHA_KEYSTORE_BASE64`, `KHARCHA_STORE_PASSWORD`, `KHARCHA_KEY_ALIAS`, `KHARCHA_KEY_PASSWORD`.
Its SHA-256 fingerprint is

```
7C:07:0B:10:78:AD:EC:1D:05:8E:6D:51:B3:01:9A:EC:95:C8:96:60:F3:7D:E0:D8:89:91:F8:90:BD:5B:CD:90
```

The only other copy is the folder `~/.kharcha-release` on that laptop (the key file and a
`README.txt` with its password). **Copy that folder into a password manager.** It is not in the
repo and must never be: `.gitignore` refuses key files.

If the key is ever lost, Google can register a new one: Play Console → the app → **Test and
release → App integrity → Play app signing → Request upload key reset**. To make the secret again
from a key file: `base64 -w0 kharcha-upload.p12`, paste the output as `KHARCHA_KEYSTORE_BASE64`.

### Step 2: create the app in Play Console (by hand, once)

Google does not let a robot create an app or make its first upload.

1. Sign in to Play Console with the Yume Labs account. **Home → Create app**.
2. App name `Kharcha`, default language English, **App**, **Free**. Accept the declarations.
3. Open **Dashboard** and work down "Set up your app". `docs/PLAY_LISTING.md` has an answer ready
   for each task: privacy policy, app access, ads, content rating, target audience, data safety,
   financial features, the category, the descriptions.
   - The privacy policy must be a web address anybody can open. The text is in
     `docs/PLAY_LISTING.md` and published as `PRIVACY.md`: use
     https://github.com/nayan-dey/expenses/blob/main/PRIVACY.md
   - The listing also needs pictures: the icon as a 512 × 512 PNG, a 1024 × 500 feature graphic,
     and at least two phone screenshots. These are not made yet.
4. **Test and release → Testing → Internal testing → Create new release.** When asked, let Google
   manage the app signing key (Play App Signing). Upload `kharcha-vX.Y.Z.aab` from the
   [latest release](https://github.com/nayan-dey/expenses/releases/latest). Add yourself as a tester
   under **Testers**, save, **Review release**, **Start roll-out**.
   - On **Create app** type the package name `com.yumelabs.kharcha` if Play Console asks for it. If it
     says that name is already used, stop and tell the developer: the id must change before
     anything is uploaded.
5. Check the key: **Test and release → App integrity → Play app signing → Settings → Upload key
   certificate**. Its SHA-256 must be the fingerprint in Step 1.

### Step 3: let GitHub upload to Google Play (1 secret, optional)

After Step 2, later releases can upload themselves. GitHub needs its own robot login to Google
Play, called a **service account**. One service account can serve Nindo and Kharcha.

1. Go to console.cloud.google.com, signed in with the Google account that owns the Play developer
   account. Create a project (any name), or pick an existing one.
2. Search for **Google Play Android Developer API**, open it and press **Enable**.
3. **IAM & Admin → Service accounts → Create service account**. It needs no Google Cloud roles.
4. Open it, then **Keys → Add key → Create new key → JSON**. A `.json` file downloads. This file is
   a password: anyone holding it can publish your apps.
5. Copy the service account's email address (it ends in `.iam.gserviceaccount.com`).
6. In Play Console: **Users and permissions → Invite new users**. Paste the address. Under **App
   permissions** add Kharcha with the release permissions (testing tracks and production).
   **Invite user**.
7. Save the whole content of the `.json` file as the secret `PLAY_SERVICE_ACCOUNT_JSON` in this
   repo. Then delete the file, or keep it in your password manager.

A new service account can take up to a day before Google Play accepts it. If the first upload fails
with a permission error, wait and run it again.

## From internal testing to everybody

A release from this repo lands on **Internal testing**: up to 100 testers you name, available
within minutes, no review. To go further, in Play Console open the release and **Promote release**
to Closed testing, Open testing or Production. Or run the Release workflow by hand with that track
(`alpha` is closed testing, `beta` is open testing).

**Google's testing rule.** If the developer account is a **personal** account created after 13
November 2023, a new app cannot go to Production until a **closed test with at least 12 testers
has run for 14 days in a row**, after which you apply for production access in the app's
Dashboard. An **organisation** account does not have this rule. Whether it applies shows on the
app's Dashboard: a task about closed testing and a button **Apply for production**. Nindo being
live does not lift it for a new app. Do not use fake testers.

The first review of a new app usually takes a few days.
