🌍 NEEDORA — Community Relief & Support

Smart Relief Management • Priority Assessment • Disaster Preparedness

<p align="center">
  <strong>Organize Relief. Prioritize Needs. Support Communities.</strong>
</p><p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-brightgreen?style=for-the-badge&logo=android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-purple?style=for-the-badge&logo=kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose" />
  <img src="https://img.shields.io/badge/Database-Room-orange?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Repository-GitHub-black?style=for-the-badge&logo=github" />
</p>---

🌟 Overview

NEEDORA (Community Relief & Support) is an Android application designed to organize relief requests, support transparent priority assessment, and improve disaster preparedness awareness.

The application provides a structured platform where users can submit relief requests, review request information, understand priority levels, and explore disaster preparedness resources.

Our goal is to make relief request management more organized, transparent, and accessible.

---

🎯 Problem Statement

During disaster situations, unorganized relief requests and incomplete information can make it difficult to understand community needs and identify which requests require attention.

💡 Our Solution

NEEDORA provides a centralized mobile platform that helps users and relief coordinators:

- 📋 Submit and organize relief requests.
- 🔍 Identify missing request information.
- ⭐ Assess requests using priority criteria.
- 📊 View categorized relief requests.
- ✅ Track request status and progress.
- 📚 Explore disaster preparedness guides and quizzes.

---

✨ Key Features

Feature| Description
🚀 Splash & Onboarding| Relief-themed launch screen and onboarding experience.
🔐 User Access| Sign in, registration, and guest modes with local form validation.
🏠 Dashboard| Relief summary cards, quick actions, and recent activities.
📋 Relief Request Submission| Submit requests with requester details, location, category, description, budget, and urgency guidance.
⭐ Priority Assessment| High, Medium, and Low priority labels with configurable weighted criteria.
🔍 Request Management| Search, category filters, sorting, and request details.
👥 Human Review| Authorized review controls for request assessment and status management.
📈 Status Tracking| Track requests through Pending, Under Review, Approved, and Completed stages.
📚 Learning Resources| Disaster preparedness guides and checklists.
🧠 Interactive Quizzes| Multiple-choice quizzes with answer review and saved history.
💾 Offline-First Storage| Local Room database and DataStore preferences.
🌗 User Experience| Five-tab navigation with light and dark themes.

Feature availability and behavior are based on the current application implementation.

---

🏗️ System Architecture

The following diagram illustrates the main conceptual modules of NEEDORA.

flowchart TD
    A["🌍 NEEDORA Application"] --> B["📱 User Interface"]
    B --> C["🏠 Home Dashboard"]
    B --> D["📋 Relief Requests"]
    B --> E["📚 Learning Resources"]
    B --> F["👤 User Profile"]

    D --> G["🔍 Request Validation"]
    G --> H["⭐ Priority Assessment"]
    H --> I["📊 Relief Request Board"]
    I --> J["👥 Human Review"]
    J --> K["✅ Status Management"]

    C --> L["💾 Local Data Storage"]
    K --> L
    E --> M["🧠 Quizzes & Checklists"]
    M --> L

---

🔄 Application Workflow

flowchart TD
    A(["🚀 Launch Application"]) --> B["Splash Screen"]
    B --> C["Onboarding"]
    C --> D{"Login / Register / Guest"}
    D --> E["🏠 Home Dashboard"]

    E --> F["📋 Submit Relief Request"]
    F --> G["🔍 Validate Request"]
    G --> H["⭐ Priority Assessment"]
    H --> I["📊 Relief Request Board"]
    I --> J["👥 Human Review"]
    J --> K["✅ Update Request Status"]

    E --> L["📚 Learning & Preparedness"]
    L --> M["Guides, Checklists & Quizzes"]

    K --> N["💾 Save Local Progress"]
    M --> N

---

👥 Target End Users

- Community Members: Submit relief requests and provide relevant information.
- Relief Coordinators: Organize and review submitted requests.
- Authorized Reviewers: Assess requests and manage request status.
- Disaster Preparedness Learners: Explore preparedness guides, checklists, and quizzes.

---

📱 Application Screenshots

Screenshots of the actual NEEDORA application will be added here.

<!-- Upload actual screenshots to the repository and add their image paths below. --><!-- Example: ![NEEDORA Home](docs/screenshots/home.png) -->---

🛠️ Technology Stack

Technology| Purpose
Kotlin| Android application programming language
Jetpack Compose| Modern Android UI toolkit
Material 3| UI components and design system
Room Database| Local structured data storage
DataStore Preferences| Local preference storage
Android Studio / VS Code| Development environment
Git| Version control
GitHub| Source code hosting and collaboration

---

💾 Data Storage & Permissions

NEEDORA uses offline-first local storage.

- Room Database stores application records such as requests, activities, quiz results, bookmarks, progress entries, and notifications.
- DataStore Preferences supports local preferences.
- Connectivity status is used to communicate offline/online capability.
- The current implementation does not connect to a remote authentication server.
- The INTERNET permission is intentionally omitted in the current implementation.

---

🚀 Getting Started

Prerequisites

- Android Studio or compatible development environment.
- Android SDK.
- JDK compatible with the project Gradle configuration.
- Git.

1. Clone Repository

git clone YOUR_REPOSITORY_URL

2. Open the Project

Open the cloned project in Android Studio and allow Gradle synchronization to finish.

3. Run Application

On Windows:

.\gradlew.bat assembleDebug

You can also select an Android emulator or connected Android device in Android Studio and run the application.

4. Build Release APK

.\gradlew.bat assembleRelease

The generated APK location depends on the project module and build configuration. Check the relevant module's "build/outputs/apk/" directory.

---

📌 Application Highlights

- Organized relief request submission.
- Transparent priority assessment support.
- Human-reviewed request management.
- Local offline-first data storage.
- Disaster preparedness learning resources.
- Interactive quizzes and progress tracking.

Note: NEEDORA supports relief request organization and preparedness awareness. Priority assessments are advisory and do not replace official emergency response decisions.

---

🔮 Future Enhancements

- 🌐 Secure remote synchronization.
- 🔔 Improved notification support.
- 📊 Advanced relief request analytics.
- 🗺️ Location-based relief coordination.
- 🌍 Multilingual accessibility.
- 📡 Improved connectivity and offline synchronization.

---

👩‍💻 Developer

Sanjana K

B.Sc. Information Technology

GitHub: "@sanjana25bscit" (https://github.com/sanjana25bscit)

---

🤝 Contribution

Suggestions and contributions that improve relief request organization, accessibility, and disaster preparedness awareness are welcome.

---

📄 License

License information will be added when a project license is selected.

---

<p align="center">
  <strong>🌍 NEEDORA</strong>
  <br/>
  <i>Organize Relief. Prioritize Needs. Support Communities.</i>
  <br/><br/>
  ⭐ Building a more organized and prepared community.
</p>
