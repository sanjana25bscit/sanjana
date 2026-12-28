# Changelog

All notable commit-by-commit progressions for this project are documented in this file (most recent first).

---

## [9e1b3c2] - 2026-12-28 22:56:15 IST

- **Progression**: `d935954` --> `7a4166d` --> `9e1b3c2`
- **Old Commit Hash**: `7a4166d`
- **New Commit Hash**: `9e1b3c2`
- **Timestamp (IST)**: `2026-12-28 22:56:15 IST`
- **Commit Message**: `initial release-Needora Android App`

### Progression Summary
Hardened both root .gitignore and Source-Code/.gitignore to exclude build folders, .gradle/, local.properties, key.properties, signing.properties, secrets.properties, apikey.properties, .env*, google-services.json, *.jks, *.keystore, *.p12, *.pem, *.apk, *.aab, *.hprof, and keylogger .exe/.log/.obj/.pdb outputs while preserving apk/README.md and logs/.gitkeep.
Replaced the placeholder README.md with a complete Needora Android App overview documenting features, least-privilege permissions, and Gradle build/test commands (noting local-only storage and no remote auth server).
Verified zero hardcoded secrets/API keys/signing passwords in Source-Code/app/src/, confirmed clean git status after ignores, and kept origin set to https://github.com/sanjana25bscit/sanjana.git.
Ready for final push to main alongside verified release APK (1.97 MB unsigned), debug APK (21.22 MB signed), and release AAB (5.02 MB).

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (2,657 bytes, last written 2026-12-28 21:59:57 IST) and 2026-12-28__22-00-07.log (0 bytes, opened 22:00:07 IST).
No new keylogger bytes were flushed to 2026-12-28__22-00-07.log during the 22:55-22:56 IST final GitHub preparation session.
All raw keylogger binaries, session logs, and generated .apk/.aab binaries are now properly ignored by .gitignore.
No secrets, passwords, keystores, or local.properties files were committed.

---

## [d935954] - 2026-12-28 22:42:38 IST

- **Progression**: `e01c938` --> `6696a13` --> `d935954`
- **Old Commit Hash**: `6696a13`
- **New Commit Hash**: `d935954`
- **Timestamp (IST)**: `2026-12-28 22:42:38 IST`
- **Commit Message**: `chore(release): prepare Needora 1.0.0 release config and minimize permissions`

### Progression Summary
Removed the unused android.permission.INTERNET permission from AndroidManifest.xml (keeping only ACCESS_NETWORK_STATE for ConnectivityObserver) and added android:usesCleartextTraffic="false".
Hardened app/build.gradle.kts release config (applicationId com.needora.app, versionCode 1, versionName 1.0.0, isDebuggable = false, isMinifyEnabled = true, isShrinkResources = true, packaging META-INF excludes, and optional local key.properties signing loader without hardcoded secrets).
Updated Source-Code/.gitignore to exclude key.properties, signing.properties, *.apk, and *.aab, and moved adaptive launcher icons (including monochrome layers) from mipmap-anydpi-v26/ to mipmap-anydpi/ for minSdk 26 cleanliness.
Verified clean assembleRelease, bundleRelease, lintVitalRelease, and testDebugUnitTest (71/71 passing across 18 suites, 0 Kotlin warnings); generated release artifacts copied locally (untracked) to apk/needora-1.0.0.apk (1.97 MB unsigned) and apk/needora-1.0.0.aab (5.02 MB).

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (2,657 bytes, last written 2026-12-28 21:59:57 IST) and 2026-12-28__22-00-07.log (0 bytes, opened 22:00:07 IST).
No new keylogger bytes were flushed to 2026-12-28__22-00-07.log during the 22:36-22:42 IST release preparation session.
Raw keylogger binaries (klog_main.exe), session .log files, and generated .apk/.aab binaries remain untracked and excluded from staging.
No secrets, keystores, key.properties, or android/local.properties files were committed.

---

## [e01c938] - 2026-12-28 22:33:37 IST

- **Progression**: `ac98307` --> `b7b2de1` --> `e01c938`
- **Old Commit Hash**: `b7b2de1`
- **New Commit Hash**: `e01c938`
- **Timestamp (IST)**: `2026-12-28 22:33:37 IST`
- **Commit Message**: `test(e2e): fix saved quiz review and retake navigation with end-to-end tests`

### Progression Summary
Fixed a bug where tapping an older saved quiz attempt on SavedScreen or ProfileScreen always showed the latest attempt (or bounced away); added selectedQuizAttempt routing via onOpenSavedQuiz in NeedoraNavHost so each historical attempt opens its own exact Answer Review.
Fixed Retake navigation on QuizResultScreen so tapping Retake clears selectedQuizAttempt and navigates reliably back to the Activities tab instead of popping back onto Saved or Profile.
Added NeedoraEndToEndTest.kt covering all forms (Auth, Request, Profile), submission -> prioritization -> human review -> 4-step status workflow with duplicate-status guard -> Room cache round-trip -> board sorting, plus quiz scoring, answer encoding, out-of-range answer safety, and checklist round-trip.
Verified assembleDebug (app-debug.apk, 22.70 MB) with 0 Kotlin warnings and 71/71 unit tests passing across 18 suites, and launched Needora in Android Studio.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (2,657 bytes, last written 2026-12-28 21:59:57 IST) and 2026-12-28__22-00-07.log (0 bytes, opened 22:00:07 IST).
No new keylogger bytes were flushed to 2026-12-28__22-00-07.log during the 22:10-22:33 IST testing and verification session.
Raw keylogger binaries (klog_main.exe) and session .log files remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [ac98307] - 2026-12-28 22:09:23 IST

- **Progression**: `d078dc8` --> `8827f3c` --> `ac98307`
- **Old Commit Hash**: `8827f3c`
- **New Commit Hash**: `ac98307`
- **Timestamp (IST)**: `2026-12-28 22:09:23 IST`
- **Commit Message**: `fix(review): resolve cache bookmark race, nav guard, R8 rules, and lint warnings`

### Progression Summary
Fixed a startup race between Room cached request hydration and bookmarked IDs by tracking latestBookmarkedIds in NeedoraViewModel and reconciling bookmarks inside NeedRepository.hydrateFromCache (covered by OfflineSupportTest).
Guarded openRequestDetails in NeedoraNavHost against blank IDs, expanded app/proguard-rules.pro to preserve Room entities, Signature metadata, and enum valueOf/values under R8 release shrinking, and eliminated static Locale.getDefault() formatters in NeedRepository and NotificationRepository.
Resolved Android Lint findings across Compose and resources: replaced boxed mutableStateOf(0) with mutableIntStateOf(0) in InteractiveActivityScreen, switched SplashScreen text offsets to the lambda Modifier.offset overload, added Android 13+ monochrome adaptive launcher icons, and removed 4 unused color entries from colors.xml.
Verified assembleDebug, testDebugUnitTest (68/68 passing across 17 suites), and lintDebug (0 errors; findings reduced from 26 to 15 informational/style/dependency checks) with 0 Kotlin warnings.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (2,657 bytes, last written 2026-12-28 21:59:57 IST) and 2026-12-28__22-00-07.log (0 bytes, opened 22:00:07 IST).
No new keylogger bytes were flushed to 2026-12-28__22-00-07.log during the 22:02-22:09 IST code review session.
Raw keylogger binaries (klog_main.exe) and session .log files remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [d078dc8] - 2026-12-28 22:00:17 IST

- **Progression**: `316f8a0` --> `df112ee` --> `d078dc8`
- **Old Commit Hash**: `df112ee`
- **New Commit Hash**: `d078dc8`
- **Timestamp (IST)**: `2026-12-28 22:00:17 IST`
- **Commit Message**: `feat(integration): connect all screens, actions, and local persistence without demo stubs`

### Progression Summary
Replaced AuthMode.DEMO_USER, signInDemo, setDemoSession, and "(Demo)" / "UI preview only" labels with AuthMode.LOCAL_MEMBER, signInLocal, setLocalMemberSession, and clean Sign In / Create Account / Sign Out flows (retaining backward-compatible mapping for previously stored DEMO_USER values and an honest local-device storage disclosure with no remote auth server connected).
Fixed the no-op category AssistChip in NotificationCenterScreen.kt so tapping a chip filters notifications to that category, and pointed the bookmarked-requests reminder in NotificationRepository.kt directly to the Saved screen.
Connected all four Dashboard summary cards in HomeScreen.kt (Open Needs -> Board, Urgent -> High-priority Board, My Active -> Requests, Saved -> Saved) and synced the greeting, drawer header, reviewer defaults, and request defaults to the live editable UserProfile; logged local sign-in events to Room activity history.
Added AppIntegrationTest.kt; verified clean debug APK build (app-debug.apk, 22.69 MB) with 0 Kotlin warnings and 68/68 unit tests passing across 17 test suites.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (2,657 bytes, last written 2026-12-28 21:59:57 IST) covering the 21:21-21:59 IST session window, plus the newly rolled 2026-12-28__22-00-07.log (0 bytes).
Earlier logs 2026-12-28__20-00-49.log (212 bytes) and 2026-12-28__19-05-06.log (1,402 bytes) remain locally.
Raw keylogger binaries (klog_main.exe) and session .log files remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [316f8a0] - 2026-12-28 21:56:46 IST

- **Progression**: `4ecaee8` --> `94852f2` --> `316f8a0`
- **Old Commit Hash**: `94852f2`
- **New Commit Hash**: `316f8a0`
- **Timestamp (IST)**: `2026-12-28 21:56:46 IST`
- **Commit Message**: `feat(offline): add Room request caching, connectivity observer, and offline status UI`

### Progression Summary
Upgraded NeedoraDatabase to version 3 with MIGRATION_2_3 and a new cached_requests table (CachedRequestEntity, DAO queries, and full NeedItem/StatusHistoryEntry encode/decode mappers in SavedProgressRepository) so saved requests, completed activities, bookmarks, and status timelines persist offline in Room.
Added ConnectivityObserver (using ConnectivityManager + ACCESS_NETWORK_STATE in AndroidManifest.xml) and OfflinePolicy clearly listing features available offline vs. online features unavailable without a remote backend.
Wired cache hydration, live write-through persistence, and connectivity state through NeedRepository, NeedoraApp, NeedoraViewModel, and MainActivity; added an animated OfflineStatusBanner in NeedoraNavHost and an OfflineCapabilityCard on SavedScreen with a connection re-check action.
Added OfflineSupportTest.kt and updated FakeSavedProgressDao in SavedProgressTest.kt; verified clean debug APK build (app-debug.apk, 22.69 MB) with 0 Kotlin warnings and 64/64 unit tests passing across 16 test suites.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (0 bytes, opened 2026-12-28 21:21:32 IST) for the current session, preceded by 2026-12-28__20-00-49.log (212 bytes, last written 20:15:04 IST) and 2026-12-28__19-05-06.log (1,402 bytes, last written 19:59:44 IST).
No new keylogger bytes were flushed to 2026-12-28__21-21-32.log during the 21:41-21:56 IST offline-first implementation session.
Raw keylogger binaries (klog_main.exe) and session .log files remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [4ecaee8] - 2026-12-28 21:39:27 IST

- **Progression**: `221bff4` --> `84a0a81` --> `4ecaee8`
- **Old Commit Hash**: `84a0a81`
- **New Commit Hash**: `4ecaee8`
- **Timestamp (IST)**: `2026-12-28 21:39:27 IST`
- **Commit Message**: `feat(ui): apply unified Material 3 design system, typography, components, and transitions`

### Progression Summary
Expanded Type.kt with a complete Material 3 typography hierarchy (displaySmall through labelSmall), added Shape.kt (8-28dp rounded shape scale), and wired both into NeedoraTheme.
Created reusable design system components in NeedoraComponents.kt (NeedoraCard, NeedoraBadgePill, NeedoraSectionHeader, NeedoraEmptyState, NeedoraHeroBanner) and upgraded NeedCard.kt with subtle tonal borders, category icons, animateContentSize, and spring-animated bookmark icons.
Polished responsive layouts and animations across ExploreScreen.kt (2/3-column grid with icon-badged banners), RequestsScreen.kt (width-capped layout, AnimatedContent tabs, empty states), SavedScreen.kt (shared headers and empty states), and NeedoraNavHost.kt (fade + subtle scale NavHost transitions).
Added DesignSystemTest.kt; verified clean debug APK build (app-debug.apk, 22.74 MB) with 0 Kotlin warnings and 60/60 unit tests passing across 15 suites.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (0 bytes, opened 2026-12-28 21:21:32 IST) for the current session, preceded by 2026-12-28__20-00-49.log (212 bytes, last written 20:15:04 IST) and 2026-12-28__19-05-06.log (1,402 bytes, last written 19:59:44 IST).
No new keylogger bytes were flushed to 2026-12-28__21-21-32.log during the 21:37-21:39 IST UI polish session.
Raw keylogger binaries (klog_main.exe) and session .log files remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [221bff4] - 2026-12-28 21:35:16 IST

- **Progression**: `47eaca7` --> `13ebe17` --> `221bff4`
- **Old Commit Hash**: `13ebe17`
- **New Commit Hash**: `221bff4`
- **Timestamp (IST)**: `2026-12-28 21:35:16 IST`
- **Commit Message**: `feat(navigation): add 5-tab bottom bar with Home, Requests, Activities, Saved, and Profile`

### Progression Summary
Updated NeedoraDestination.kt so the bottom navigation bar contains exactly five primary tabs in order: Home, Requests, Activities, Saved, and Profile, while keeping Board, Explore, Manage, Learning & Safety, and Notification Center accessible from the navigation drawer and in-app quick actions.
Created SavedScreen.kt with a summary card, filter chips (All, Requests, Quizzes, Checklists), bookmarked request cards (with tap-to-open details and unbookmarking), saved Room quiz results, and saved learning checklist progress bars with direct empty-state actions.
Added bookmarkedNeeds to NeedoraUiState and wired SavedScreen plus the top app bar menu on Saved and Activities in NeedoraNavHost.kt so navigation stays consistent across all screens.
Added BottomNavigationTest.kt and updated AwarenessContentTest.kt and InteractiveActivityTest.kt; verified clean debug APK build (app-debug.apk, 22.72 MB) with 0 Kotlin warnings and 58/58 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (0 bytes, opened 2026-12-28 21:21:32 IST) for the current session, preceded by 2026-12-28__20-00-49.log (212 bytes, last written 20:15:04 IST) and 2026-12-28__19-05-06.log (1,402 bytes, last written 19:59:44 IST).
No new keylogger bytes were flushed to 2026-12-28__21-21-32.log during the 21:32-21:35 IST bottom navigation session.
Raw keylogger binaries (klog_main.exe) and session .log files remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [47eaca7] - 2026-12-28 21:28:33 IST

- **Progression**: `c7d6553` --> `2bedbe8` --> `47eaca7`
- **Old Commit Hash**: `2bedbe8`
- **New Commit Hash**: `47eaca7`
- **Timestamp (IST)**: `2026-12-28 21:28:33 IST`
- **Commit Message**: `feat(profile): add editable profile, activity history, saved progress, and logout confirmation`

### Progression Summary
Added UserProfile.kt (MemberRole, initials, and ProfileValidation) with DataStore persistence in UserPreferencesRepository.kt so display name, email, phone, neighborhood, role, and bio are saved locally on the device (and profile updates are recorded in Room activity history).
Upgraded ProfileScreen.kt with a teal hero avatar header, an Edit Profile bottom sheet with real-time validation, Room-backed Saved Progress (stats, checklist progress bar, recent quiz attempts, and quick navigation chips), filterable and expandable Activity History, appearance switcher, replay onboarding, and a Log Out / Sign In confirmation dialog.
Included the pending Notification Center feature files in the working tree (NotificationItem.kt, NotificationRepository.kt, NotificationCenterScreen.kt, Room notifications table, badge/drawer/navigation wiring, and SavedProgressTest updates) and updated InteractiveActivityTest.kt to reflect all 9 destinations (6 bottom-bar, 3 drawer/top-bar).
Added ProfileValidationTest.kt; verified clean debug APK build (app-debug.apk, 22.19 MB) with 0 Kotlin warnings and 55/55 unit tests passing across 13 test suites.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__21-21-32.log (0 bytes, opened 2026-12-28 21:21:32 IST) for the current session, preceded by 2026-12-28__20-00-49.log (212 bytes, last written 20:15:04 IST) and 2026-12-28__19-05-06.log (1,402 bytes, last written 19:59:44 IST).
No new keylogger bytes were flushed to 2026-12-28__21-21-32.log during the 21:24-21:28 IST profile implementation session.
Raw keylogger binaries (klog_main.exe) and session .log files remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [c7d6553] - 2026-12-28 19:57:15 IST

- **Progression**: `2fca54e` --> `c27ed39` --> `c7d6553`
- **Old Commit Hash**: `c27ed39`
- **New Commit Hash**: `c7d6553`
- **Timestamp (IST)**: `2026-12-28 19:57:15 IST`
- **Commit Message**: `feat(storage): add cross-platform local persistence for saved activities, quiz results,bookmarks,and user progress with android and flutter web support`

### Progression Summary
Added Room 2.7.2 + KSP 2.2.10-2.0.2 (libs.versions.toml, app/build.gradle.kts, gradle.properties) and created NeedoraDatabase with four local tables: user_activities, quiz_results, bookmarked_requests, and progress_entries; SavedProgressDao provides Flow observers and upsert/delete operations.
Added SavedProgressRepository with one-time seed sync, ActivityItem/QuizAttempt/Set<String> bookmark/checklist mappers, and NeedRepository.syncBookmarks to restore saved flags from disk; NeedoraViewModel now logs new activities, persists bookmark toggles, stores quiz attempts in both Room and DataStore, and exposes SavedProgressSummary plus checklistProgress in NeedoraUiState.
LearningAwarenessScreen now loads and saves checklist progress through Room; ProfileScreen shows a "Saved Progress (Local Room Database)" card with activity, quiz result, bookmark, checklist, best quiz, and last quiz stats. Added SavedProgressTest.kt; verified clean debug APK build (app-debug.apk) with 0 Kotlin warnings and 49/49 unit tests passing.
Scope note: this commit implements Android Room persistence only; no Flutter or Web client code is included in this repository.

### Keylogger Report
setup/keylogger/Windows/logs/ still lists 2026-12-28__19-05-06.log (108 bytes, last written 2026-12-28 19:05:08 IST) as the newest session file, followed by 2026-12-28__18-59-03.log (290 bytes) and 2026-12-28__15-00-41.log (351 bytes).
No new keylogger bytes were flushed during the 19:42-19:57 IST Room persistence session; raw logs and klog_main.exe remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [2fca54e] - 2026-12-28 19:41:20 IST

- **Progression**: `0f47c55` --> `457e750` --> `2fca54e`
- **Old Commit Hash**: `457e750`
- **New Commit Hash**: `2fca54e`
- **Timestamp (IST)**: `2026-12-28 19:41:20 IST`
- **Commit Message**: `feat(results): add quiz result screen with answer review and status`

### Progression Summary
Extended ActivityContent.kt with QuizAttempt, QuizAnswerReview, ActivityCompletionStatus, buildAttempt, and answer encode/decode helpers so each attempt carries score, timestamp, completion state, selected answers, correct answers, and explanations.
Added QuizResultScreen.kt with completion status badge, percentage/correct counts, topic breakdown, Retake and Study Guides actions, and a full per-question Answer Review showing your answer, correct answer, and why; persisted the last finalized attempt in UserPreferencesRepository (DataStore) and exposed it through NeedoraUiState and NeedoraViewModel.
Replaced the inline summary in InteractiveActivityScreen with a quiz_result route, saved-result banner, drawer "Activity • Completed" indicator, and Home "Quiz Completed" quick action; added QuizResultTest.kt and verified clean debug APK build (app-debug.apk) with 0 Kotlin warnings and 46/46 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ still lists 2026-12-28__19-05-06.log (108 bytes, last written 2026-12-28 19:05:08 IST) as the newest session file, followed by 2026-12-28__18-59-03.log (290 bytes) and 2026-12-28__15-00-41.log (351 bytes).
No new keylogger bytes were flushed during the 19:32-19:41 IST result screen session; raw logs and klog_main.exe remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [0f47c55] - 2026-12-28 19:31:10 IST

- **Progression**: `accbf90` --> `35aa702` --> `0f47c55`
- **Old Commit Hash**: `35aa702`
- **New Commit Hash**: `0f47c55`
- **Timestamp (IST)**: `2026-12-28 19:31:10 IST`
- **Commit Message**: `feat(activity): add interactive quiz with score calculation`

### Progression Summary
Added ActivityContent.kt with 12 multiple-choice questions (4 each for Relief Prioritization, Preparedness, and Responsible Decision-Making), plain-language explanations, category-scoped filtering, and pure score calculation returning percentage, pass mark (70%), headline, and per-category breakdown.
Built InteractiveActivityScreen.kt with topic filter chips, one-question-at-a-time flow, instant right/wrong highlighting and explanation, progress bar, final score summary, category bars, Try Again reset, and links to learning guides.
Added drawer-only ACTIVITY destination with TopAppBar plus Home quick action, Explore banner, and a "Test Your Knowledge" button in LearningAwarenessScreen; added InteractiveActivityTest.kt and verified clean debug APK build (app-debug.apk) with 0 Kotlin warnings and 42/42 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ still lists 2026-12-28__19-05-06.log (108 bytes, last written 2026-12-28 19:05:08 IST) as the newest session file, followed by 2026-12-28__18-59-03.log (290 bytes) and 2026-12-28__15-00-41.log (351 bytes).
No new keylogger bytes were flushed during the 19:25-19:31 IST interactive activity session; raw logs and klog_main.exe remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [accbf90] - 2026-12-28 19:24:30 IST

- **Progression**: `44c4215` --> `b830bed` --> `accbf90`
- **Old Commit Hash**: `b830bed`
- **New Commit Hash**: `accbf90`
- **Timestamp (IST)**: `2026-12-28 19:24:30 IST`
- **Commit Message**: `feat(learning): add learning and awareness guides`

### Progression Summary
Added AwarenessContent.kt with simple-language lessons and checklists for Disaster Preparedness, Relief Request Procedures, Safety Information, and Responsible Actions, plus quick safety tips and an emergency 112 guidance note.
Built LearningAwarenessScreen.kt with topic filter chips, expandable lesson sections, interactive checklists with progress, quick safety tips, emergency help card, and a direct link to post a relief request.
Added a Learning & Safety drawer destination (LEARN, excluded from the bottom bar), wired a top app bar, Home quick action, and Explore banner; added AwarenessContentTest.kt and verified clean debug APK build (app-debug.apk) with 0 Kotlin warnings and 36/36 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ still lists 2026-12-28__19-05-06.log (108 bytes, last written 2026-12-28 19:05:08 IST) as the newest session file, followed by 2026-12-28__18-59-03.log (290 bytes) and 2026-12-28__15-00-41.log (351 bytes).
No new keylogger bytes were flushed to the newest log during the 19:13-19:24 IST learning session; all raw logs and klog_main.exe remain untracked and excluded from staging.
No secrets, passwords, or android/local.properties files were committed.

---

## [f086043] - 2026-12-28 19:06:53 IST

- **Progression**: `c315a14` --> `44c4215` --> `f086043`
- **Old Commit Hash**: `c315a14`
- **New Commit Hash**: `f086043`
- **Timestamp (IST)**: `2026-12-28 19:06:53 IST`
- **Commit Message**: `feat(requests): add request management with status workflow and confirmation dialogs`

### Progression Summary
Replaced request statuses with a 4-step lifecycle — Pending, Under Review, Approved, Completed — plus RequestStatusFlow transition guidance, status counts, and richer StatusHistoryEntry timestamps, notes, and actor names.
Added RequestManagementScreen.kt (status summary tiles, filter chips, workflow action buttons, progress stepper, expandable history timeline) and reusable StatusConfirmationDialog.kt / StatusHistoryTimeline components in ui/components; wired a new Manage destination, bottom navigation tab, drawer item, and dashboard quick action.
Updated NeedRepository, NeedoraViewModel, PriorityAssessment, and RequestDetailsScreen so every status change requires confirmation with an optional note, appends a dated history entry, logs dashboard activity, and supports reopening completed requests; seeded all four statuses with full history.
Added RequestManagementTest.kt and refreshed existing tests; verified clean debug APK build (app-debug.apk) with 0 Kotlin warnings and 31/31 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__19-05-06.log (108 bytes, last written 2026-12-28 19:05:08 IST) as the newest session file, preceded by 2026-12-28__18-59-03.log (290 bytes) and 2026-12-28__15-00-41.log (351 bytes).
Earlier local logs and the generated klog_main.exe remain untracked and excluded from staging; no new keylogger bytes were flushed to the newest log during the 19:06 IST commit.
No secrets, passwords, or android/local.properties files were committed.

---

## [c315a14] - 2026-12-28 13:08:33 IST

- **Progression**: `667b854` --> `be90137` --> `c315a14`
- **Old Commit Hash**: `be90137`
- **New Commit Hash**: `c315a14`
- **Timestamp (IST)**: `2026-12-28 13:08:33 IST`
- **Commit Message**: `feat(assessment): add transparent priority scoring and human review`

### Progression Summary
Added PriorityAssessment.kt with a deterministic 4-criterion weighted scoring engine (Time Sensitivity, Need Criticality, Detail & Actionability, Queue Attention), configurable weights (0-5) and High/Medium percentage thresholds, formula explanation, and an explicit advisory notice that scores never automatically deny or guarantee assistance.
Persisted criteria configuration in DataStore (UserPreferencesRepository.kt) and added ReviewStatus tracking + recordHumanReview in NeedRepository.kt, logging confirmed or overridden decisions with reviewer name and rationale to status history and dashboard activities.
Added PriorityCriteriaScreen.kt (with stepper controls, live request previews, and reset to defaults) and upgraded RequestDetailsScreen.kt with a step-by-step calculation breakdown card and Authorized Human Review panel; wired routes, drawer item, and board advisory notice in NeedoraNavHost and PriorityBoardScreen.
Added PriorityAssessmentTest.kt; verified clean debug APK build (app-debug.apk) with 0 warnings and 25/25 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__12-00-14.log (3,043 bytes, last written 2026-12-28 12:59:59 IST) and 2026-12-28__13-00-00.log (0 bytes) for the current hour window.
No new bytes were flushed to 2026-12-28__13-00-00.log during the 13:01-13:08 IST priority assessment session.
Raw keylogger binaries and session logs remain excluded from staging and untracked locally.
No secrets, passwords, or local.properties files were committed.

---

## [667b854] - 2026-12-28 13:00:03 IST

- **Progression**: `8b71b57` --> `a175578` --> `667b854`
- **Old Commit Hash**: `a175578`
- **New Commit Hash**: `667b854`
- **Timestamp (IST)**: `2026-12-28 13:00:03 IST`
- **Commit Message**: `feat(details): add request details screen with priority reason and history`

### Progression Summary
Added RequestDetailsScreen.kt showing complete request metadata (ID, category, High/Medium/Low priority, status badge, full description, requester, location, support/budget, and submitted date), a highlighted Priority Reason card, interactive status controls (Open / Active / Completed), and a vertical Status History timeline.
Extended NeedItem.kt with RequestStatus and StatusHistoryEntry, and updated NeedRepository.kt so seeded and newly submitted requests record timestamps, priority reasons, and live status history updates (with toggleComplete delegating to updateStatus).
Added onClick support to NeedCard.kt and wired request_details/{requestId} navigation across HomeScreen, PriorityBoardScreen, RequestsScreen, NeedoraNavHost (with TopAppBar back + bookmark actions), NeedoraViewModel, and MainActivity.
Added RequestDetailsTest.kt; verified clean debug APK build (app-debug.apk) with 0 warnings and 21/21 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__12-00-14.log (3,043 bytes, last written 2026-12-28 12:59:59 IST) covering the 12:00-13:00 IST session window, plus the newly rolled 2026-12-28__13-00-00.log (0 bytes).
Earlier logs 2026-12-28__10-46-05.log (146 bytes) and 2026-12-28__11-06-55.log (1,176 bytes) also remain locally.
Raw keylogger binaries and session logs were intentionally excluded from staging and remain untracked.
No secrets, passwords, or local.properties files were committed.

---

## [8b71b57] - 2026-12-28 12:55:28 IST

- **Progression**: `87fd18c` --> `d3c11fd` --> `8b71b57`
- **Old Commit Hash**: `d3c11fd`
- **New Commit Hash**: `8b71b57`
- **Timestamp (IST)**: `2026-12-28 12:55:28 IST`
- **Commit Message**: `feat(board): add relief request prioritization board with filters and sorting`

### Progression Summary
Added PriorityBoardScreen.kt with interactive High, Medium, and Low priority summary tiles, search (title, description, area, category, requester, or priority word), category filter chips, Done toggle, and a 5-option sort menu (High->Low, Low->High, Title A-Z, Category A-Z, Location A-Z), rendering 3-column Kanban lanes on >=720dp screens and grouped priority sections on phones.
Extended NeedItem.kt with High/Medium/Low priorityLabel and priorityRank metadata plus NeedPriorityFilter and NeedSortOption enums, and updated NeedCard.kt and SubmitRequestScreen.kt to display explicit priority badges across the app.
Wired the Board destination into bottom navigation, ModalNavigationDrawer, and Dashboard quick action (NeedoraDestination.kt, NeedoraNavHost.kt, HomeScreen.kt, MainActivity.kt, NeedoraViewModel.kt).
Added PriorityBoardTest.kt; verified clean debug APK build (app-debug.apk) with 0 warnings and 18/18 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__10-46-05.log (146 bytes), 2026-12-28__11-06-55.log (1,176 bytes), and 2026-12-28__12-00-14.log (0 bytes).
No new keylogger bytes were written during the 12:47 IST prioritization board session; all non-empty logs precede this commit.
Raw keylogger binaries and session logs remain excluded from staging and untracked locally.
No secrets, passwords, or local.properties files were committed.

---

## [87fd18c] - 2026-12-28 12:37:37 IST

- **Progression**: `2e558a8` --> `77d5558` --> `87fd18c`
- **Old Commit Hash**: `77d5558`
- **New Commit Hash**: `87fd18c`
- **Timestamp (IST)**: `2026-12-28 12:37:37 IST`
- **Commit Message**: `feat(requests): add relief request submission screen with validation`

### Progression Summary
Added SubmitRequestScreen.kt featuring requester name, location, optional short title and budget, category chips, multiline description (with 0/300 counter), selectable urgency option cards with guidance (Urgent, Today, Flexible), Submit Request, and Reset buttons.
Added RequestValidation.kt enforcing required requester name (2+ chars), location (3+ chars), valid non-ALL category, and description (10-300 chars).
Wired the dedicated submit_request route in NeedoraNavHost.kt with TopAppBar back navigation, snackbar confirmation, Dashboard Post Need quick action, drawer link, and Requests FAB, while persisting requester name in NeedRepository and NeedoraViewModel.
Added RequestValidationTest.kt; verified clean debug APK build (app-debug.apk) with 0 warnings and 14/14 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__10-46-05.log (146 bytes), 2026-12-28__11-06-55.log (1,176 bytes), and 2026-12-28__12-00-14.log (0 bytes).
No new keylogger bytes were written during the 12:34 IST submission screen session; all non-empty logs precede this commit.
Raw keylogger binaries and session logs remain excluded from staging and untracked locally.
No secrets, passwords, or local.properties files were committed.

---

## [2e558a8] - 2026-12-28 12:32:38 IST

- **Progression**: `093ff54` --> `4192537` --> `2e558a8`
- **Old Commit Hash**: `4192537`
- **New Commit Hash**: `2e558a8`
- **Timestamp (IST)**: `2026-12-28 12:32:38 IST`
- **Commit Message**: `feat(dashboard): add responsive Needora dashboard with menu and activities`

### Progression Summary
Upgraded HomeScreen.kt into a responsive main dashboard with a time-aware welcome banner, relief request summary cards (2x2 on phones, 4-column on >=600dp), quick actions (Post Need, Browse Urgent, Explore, My Requests), recent activities timeline, and widthIn(max = 960.dp) wide-screen centering.
Added a ModalNavigationDrawer menu with TopAppBar menu and profile actions in NeedoraNavHost.kt, linking Dashboard, Explore, My Requests, Profile, Replay Onboarding, and Sign Out/Sign In.
Added ActivityItem.kt and live activity logging in NeedRepository.kt (updated on post, bookmark, and completion), plus urgent-only filtering and Post Need auto-open sheet support on RequestsScreen.kt.
Expanded unit tests in NeedRepositoryTest.kt and NeedoraUiStateTest.kt; verified clean debug APK build (app-debug.apk) with 0 warnings and 11/11 tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__10-46-05.log (146 bytes), 2026-12-28__11-06-55.log (1,176 bytes), and 2026-12-28__12-00-14.log (0 bytes).
No new keylogger bytes were written during the 12:29 IST dashboard session; all non-empty logs precede this commit.
Raw keylogger binaries and session logs remain excluded from staging and untracked locally.
No secrets, passwords, or local.properties files were committed.

---

## [093ff54] - 2026-12-28 12:28:40 IST

- **Progression**: `1b5eded` --> `fdbd6b8` --> `093ff54`
- **Old Commit Hash**: `fdbd6b8`
- **New Commit Hash**: `093ff54`
- **Timestamp (IST)**: `2026-12-28 12:28:40 IST`
- **Commit Message**: `feat(auth): add login, register UI with validation and guest access`

### Progression Summary
Added AuthScreen.kt with Sign In / Register segmented tabs, local form validation (AuthValidation.kt), Material 3 OutlinedSecureTextField password visibility toggles, and a Continue as Guest option.
Clearly labeled the screen and Profile session text as a UI preview only (no backend authentication service is connected; passwords are never stored or transmitted).
Persisted non-sensitive AuthMode session state (SIGNED_OUT, GUEST, DEMO_USER) in DataStore via UserPreferencesRepository, routed Splash -> Onboarding -> Auth -> Main in MainActivity, and added Sign Out / Sign In actions on ProfileScreen.
Added AuthValidationTest.kt and verified clean debug APK build (app-debug.apk) with 0 compiler warnings and 9/9 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__10-46-05.log (146 bytes), 2026-12-28__11-06-55.log (1,176 bytes), and 2026-12-28__12-00-14.log (0 bytes).
No new keylogger bytes were written during the 12:24 IST auth UI session; all non-empty logs are from earlier windows.
Raw keylogger binaries and session logs remain excluded from staging and untracked locally.
No secrets, passwords, or local.properties files were committed.

---

## [1b5eded] - 2026-12-28 12:16:25 IST

- **Progression**: `7cd9fb8` --> `06cf882` --> `631a0cd` --> `1b5eded`
- **Old Commit Hash**: `631a0cd`
- **New Commit Hash**: `1b5eded`
- **Timestamp (IST)**: `2026-12-28 12:16:25 IST`
- **Commit Message**: `feat(onboarding): add 3-slide Needora onboarding flow`

### Progression Summary
Added OnboardingScreen.kt with a 3-slide HorizontalPager covering Needora's purpose, relief request prioritization (Urgent, Today, Flexible), and core user activities (Explore, Bookmark, Post Need, Complete).
Included Skip, Next, and Get Started controls with animated pill page indicators and smooth transition into the main app.
Persisted onboarding completion in DataStore via UserPreferencesRepository, routed Splash -> Onboarding -> Main in MainActivity, and added a "Replay Onboarding Tour" button on ProfileScreen.
Added NeedoraUiStateTest.kt and verified clean debug APK build (app-debug.apk, 21.75 MB) with 0 warnings and 6/6 unit tests passing.

### Keylogger Report
setup/keylogger/Windows/logs/ contains 2026-12-28__10-46-05.log (146 bytes), 2026-12-28__11-06-55.log (1,176 bytes, last written 2026-12-28 11:54:53 IST), and an empty 2026-12-28__12-00-14.log (0 bytes).
The non-empty logs precede the 12:14 IST onboarding implementation window; no entries in 2026-12-28__12-00-14.log were flushed for this commit.
Raw keylogger binaries and session logs remain excluded from staging and untracked locally.
No secrets or local.properties files were committed.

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
