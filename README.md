# Needora — Community Relief & Support (Android)

**Needora** (`com.needora.app`, v1.0.0) is a native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room Database**, and **DataStore Preferences**.

## Key Features

- **Splash & Onboarding**: Relief-support themed animated launch screen and 3-slide onboarding tour.
- **Auth & Local Member Profile**: Sign In, Register, and Guest modes with on-device form validation and `OutlinedSecureTextField` password visibility. *(No remote authentication server is connected; passwords are never stored or transmitted.)*
- **Main Dashboard**: Time-aware welcome banner, clickable relief summary cards, quick actions, live recent activities, and drawer menu.
- **Relief Request Submission**: Validated form with requester name, location, category, description, budget, and urgency guidance (`Submit` & `Reset`).
- **Prioritization Board & Transparent Assessment**: Clear `High` / `Medium` / `Low` priority labels, search, category filters, multi-option sorting, configurable 4-criterion weighted scoring (`PriorityCriteriaScreen`), and authorized human-review controls. Advisory scores never automatically deny or guarantee assistance.
- **Request Details & Management**: Complete metadata, priority reason, submitted date, `Pending → Under Review → Approved → Completed` workflow with confirmation dialogs, and status history timelines.
- **Learning, Awareness & Quizzes**: Preparedness guides, checklists, interactive multiple-choice quizzes, detailed answer review, and saved history.
- **Offline-First Storage**: Room database v3 (`cached_requests`, `user_activities`, `quiz_results`, `bookmarked_requests`, `progress_entries`, `notifications`) with live connectivity status (`ConnectivityObserver`) and honest offline/online capability messaging.
- **Navigation & Design**: 5-tab bottom bar (**Home**, **Requests**, **Activities**, **Saved**, **Profile**) with Material 3 typography, shapes, animations, light/dark themes, and responsive layouts.

## Permissions (Least-Privilege)

- `android.permission.ACCESS_NETWORK_STATE` — used solely to detect offline status and display local Room data messaging.
- `android.permission.INTERNET` is intentionally omitted until a remote backend is connected.

## Build & Test

Run from `Source-Code/`:

```powershell
.\gradlew.bat testDebugUnitTest      # Run all 18 JVM unit test suites (71 tests)
.\gradlew.bat assembleDebug          # Build signed debug APK (ready to install)
.\gradlew.bat assembleRelease        # Build R8-minified release APK (add local key.properties to sign)
.\gradlew.bat bundleRelease          # Build R8-minified release AAB
```

> Never commit `local.properties`, `key.properties`, `*.jks`, `*.keystore`, API keys, passwords, or `.apk`/`.aab` release binaries.
