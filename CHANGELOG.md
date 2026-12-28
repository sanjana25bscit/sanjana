# Changelog

All notable commit-by-commit progressions for this project are documented in this file (most recent first).

---

## [7cd9fb8] - 2026-12-28 11:52:18 IST

- **Progression**: `a2b4a70` --> `85e0a69` --> `050b375` --> `7cd9fb8`
- **Old Commit Hash**: `050b375`
- **New Commit Hash**: `7cd9fb8`
- **Timestamp (IST)**: `2026-12-28 11:52:18 IST`
- **Commit Message**: `feat(android): scaffold Needora app with relief-support splash screen`

### Progression Summary
Scaffolded the native Android Needora application in Source-Code/ using Kotlin, Jetpack Compose, Material 3, AGP 9.5.3, and Gradle 9.9.4 (applicationId com.needora.app, minSdk 26, compileSdk 37.1, targetSdk 37).
Implemented MVVM structure with NeedRepository, DataStore-backed UserPreferencesRepository, Navigation Compose, adaptive icons, Home/Explore/Requests/Profile screens, and unit tests (3/3 passing).
Added an animated relief-support SplashScreen with a custom shield-and-monogram vector logo, humanitarian teal and warm coral palette, tagline ("Support when it matters most"), and smooth scale/fade launch transition into MainActivity.
Verified clean debug APK build (app-debug.apk, 21.75 MB) with zero errors and zero compiler warnings.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__10-46-05.log (146 bytes, last written 2026-12-28 10:57:33 IST) and an empty 2026-12-28__11-06-55.log (0 bytes).
The logs reflect only the earlier session window prior to the Android scaffold and splash screen implementation; no later log entries were written for this commit.
Raw keylogger binaries and session logs were intentionally excluded from staging and remain untracked locally.
No secrets or local.properties files were committed.

---

## [a2b4a70] - 2026-12-10 23:51:22 IST

- **Progression**: `a46535e` --> `57bde24` --> `a2b4a70`
- **Old Commit Hash**: `a46535e`
- **New Commit Hash**: `a2b4a70`
- **Timestamp (IST)**: `2026-12-10 23:51:22 IST`
- **Commit Message**: `chore(template): single-copy agent layout and 5-step build prompt`

### Progression Summary
Removed the duplicate root .agents/, keylogger/ and .opencode/commands copies so setup/ is the single home for the agent.
Added a root opencode.json that registers the nested skill, loads setup/AGENTS.md and defines /commit from setup/COMMIT_COMMAND.md.
Renamed the app folder SRC/ to Source-Code/ and rewrote PROMPT.md as a five-step build plan with commit checkpoints, screenshots, APK and AAB output.
Deleted the 53.63 MB apk/app-release.apk artifact and repointed setup docs, SKILL.md and update_changelog.py to setup/ paths.

### Keylogger Report
setup/keylogger/Windows/logs/2026-12-10__22-20-26.log (6.8 KB) covers this session in VS Code on application-02.
It records the OpenCode chat asking which files matter, the request to stop duplicating the agent, and the SRC to Source-Code rename.
It also shows edits to PROMPT.md, README.md and COMMIT_COMMAND.md, plus typing /commit.
A newer log, 2026-12-10__23-00-00.log, is empty, and no root keylogger/ logs exist because that folder was removed.

---

## [a46535e] - 2026-12-10 22:34:40 IST

- **Progression**: `None (Initial Commit)` --> `a46535e`
- **Old Commit Hash**: `None (Initial Commit)`
- **New Commit Hash**: `a46535e`
- **Timestamp (IST)**: `2026-12-10 22:34:40 IST`
- **Commit Message**: `first commit on the opencode`

### Progression Summary
Added the commit-progression-changelog-builder skill and the /commit slash command.
Documented the mandatory two-commit changelog workflow in AGENTS.md and PROMPT.md.
Promoted the keylogger to keylogger/ with logs/.gitkeep tracked and binaries/logs ignored.
Captured the initial project template (docs, assets, APK) in the repository's first commit.

### Keylogger Report
keylogger/Windows/logs/ contains only .gitkeep; no promoted-keylogger .log exists for this session.
The active keylogger is klog_main.exe (pid 11636) running from setup/keylogger/Windows/, writing to setup logs.
Its newest log, 2026-12-10__22-20-26.log, records the VS Code edits and git add/commit typing behind this commit.
No root-path keylog matched this commit; start the promoted keylogger/Windows copy to populate that folder.

---
