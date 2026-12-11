# Contributing to Kharcha

Short version: make a branch, open a pull request, wait for the green **Check**, squash merge.
Nobody pushes to `main` directly, including the owner and AI agents.

## How a change moves

```
branch  →  pull request  →  Check is green  →  squash merge  →  Dev build  →  Stable tag  →  Google Play
```

1. **Branch** from an up-to-date `main`. Name it for what it does:
   `feat/…` (something new), `fix/…` (a bug), `chore/…` (build, tooling, clean-up), `docs/…`.
   Example: `fix/split-last-rupee`.
2. **Pull request.** One problem per pull request: if you notice a second thing, it gets its own
   branch. The title is a conventional commit in plain language, because it becomes the one commit
   on `main`:

   ```
   fix(friends): a typed split keeps the last rupee
   feat(widgets): a widget for this week's spending
   chore(ci): the walkthrough runs on a newer emulator
   ```

   The part in brackets says where: `items`, `sheets`, `friends`, `habit`, `widgets`, `home`,
   `settings`, `data`, `ci`, `docs`. Fill in the template: Problem, Change, Verification, Risk.
3. **Check.** GitHub runs the tests (old backups must still open) and builds the Dev app. The one
   status that matters is called `Check`. If it is red, open it, read why, fix it on the same branch.
4. **Squash merge** when `Check` is green. The branch is deleted automatically.
5. **Dev build.** A few minutes after the merge, the new Dev app is on the `dev` release.
6. **Stable.** Only when the owner says so (see below).

## The two channels

They install next to each other on one phone and keep separate data.

| Channel | What it is | Signed with | Download |
|---|---|---|---|
| **Dev** ("Kharcha Dev", amber icon, `com.yumelabs.kharcha.dev`) | The newest `main`, rebuilt on every merge that changes the app | the preview key in the repo | [`dev` release](https://github.com/nayan-dey/expenses/releases/tag/dev) |
| **Stable** ("Kharcha", `com.yumelabs.kharcha`) | A release the owner chose; the build that goes to Google Play | the Play upload key (a GitHub secret) | [latest release](https://github.com/nayan-dey/expenses/releases/latest) |

The repo is public, so the links work without signing in. The newest Stable APK is always at
https://github.com/nayan-dey/expenses/releases/latest/download/kharcha.apk. `docs/RELEASE.md` has the details.

## Cutting a stable release

1. The owner says so. Nobody else decides this.
2. Install the Dev build of the commit and use it.
3. Tag that commit and push the tag:

   ```
   git tag v1.0.1 <commit>
   git push origin v1.0.1
   ```

GitHub then builds the signed app and publishes the release "Kharcha v1.0.1".

## Building

Nothing is compiled on the owner's laptop: it has no JDK and no Android SDK, and that is a rule.
GitHub builds everything. On a machine that does have JDK 21 and the Android SDK:

```
./gradlew :app:testDebugUnitTest      # the tests
./gradlew :app:assembleDev            # the Dev app
```

`AGENTS.md` describes the code: the layout, the data rules, the design system, and what is and is
not built yet.
