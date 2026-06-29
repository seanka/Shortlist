# Shortlist — Job Application Tracker

A cross-platform mobile application built with **Kotlin Multiplatform (KMP)** that helps users track job applications, manage recruiter contacts, schedule follow-ups intelligently, and leverage AI to draft professional messages and evaluate application health.

---

## Project Goals

- Build a real-world KMP project for portfolio purposes
- Share business logic across iOS and Android via a single KMP shared module
- Keep UI fully native: **SwiftUI** on iOS, **Jetpack Compose** on Android
- Integrate AI (Claude API or OpenAI) for follow-up drafting, health scoring, and interview prep
- Demonstrate clean MVVM architecture with clear platform/shared boundaries

---

## Repository Structure

This is a **monorepo**. All three components — shared logic, Android app, and iOS app — live in one repository. This is intentional and follows the canonical KMP project structure from JetBrains.

```
/Shortlist
  /shared             ← KMP shared module (pure Kotlin)
  /androidApp         ← Android app (Kotlin + Jetpack Compose)
  /iosApp             ← iOS app (Swift + SwiftUI)
  build.gradle.kts
  settings.gradle.kts
  README.md
```

> Do not split into multiple repositories. Shared module changes and platform ViewModel changes must stay in atomic commits.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Shared logic | Kotlin Multiplatform (KMP) |
| iOS UI | SwiftUI |
| Android UI | Jetpack Compose |
| Local database | SQLDelight |
| Networking (AI calls) | Ktor Client |
| Async / reactive | Kotlin Coroutines + StateFlow |
| iOS coroutine bridge | KMPNativeCoroutines |
| Architecture | MVVM |
| AI provider | Claude API (Anthropic) or OpenAI — TBD |

---

## Architecture

### Principle

ViewModels are **platform-native**. The KMP shared module exposes **use cases, repositories, domain models, and services**. ViewModels consume the shared module and expose state to the native UI layer.

```
┌─────────────────────────┐     ┌──────────────────────────────┐
│       iOS (SwiftUI)     │     │       Android (Compose)       │
│                         │     │                               │
│  ApplicationListView    │     │  ApplicationListScreen        │
│  ApplicationDetailView  │     │  ApplicationDetailScreen      │
│  AIComposeView          │     │  AIComposeScreen              │
│          ↕              │     │           ↕                   │
│  ApplicationViewModel   │     │  ApplicationViewModel         │
│  (ObservableObject)     │     │  (androidx.ViewModel)         │
│  AIViewModel            │     │  AIViewModel                  │
└──────────┬──────────────┘     └──────────────┬────────────────┘
           │                                   │
           └───────────────────┬───────────────┘
                               ↓
             ┌──────────────────────────────────┐
             │          KMP Shared Module       │
             │                                  │
             │  Use Cases                       │
             │    - AddApplicationUseCase        │
             │    - UpdateStatusUseCase          │
             │    - GetFollowUpsDueUseCase       │
             │    - DraftFollowUpMessageUseCase  │
             │    - ScoreApplicationHealthUseCase│
             │                                  │
             │  Repositories (interfaces + impl)│
             │    - ApplicationRepository        │
             │    - RecruiterRepository          │
             │    - FollowUpRepository           │
             │                                  │
             │  Services                        │
             │    - AIService (Ktor)             │
             │    - FollowUpRuleEngine           │
             │    - ReminderScheduler            │
             │                                  │
             │  Domain Models                   │
             │    - JobApplication               │
             │    - Recruiter                   │
             │    - FollowUpLog                 │
             │    - ApplicationStatus (enum)    │
             │                                  │
             │  Database                        │
             │    - SQLDelight schema + queries  │
             └──────────────────────────────────┘
```

---

## Domain Models

### JobApplication
```kotlin
data class JobApplication(
    val id: String,
    val companyName: String,
    val roleName: String,
    val platform: ApplicationPlatform,   // LinkedIn, Glassdoor, Referral, CompanyWebsite, Other
    val appliedAt: Long,                 // epoch milliseconds
    val status: ApplicationStatus,
    val recruiterId: String?,
    val jobDescriptionUrl: String?,
    val notes: String?,
    val followUpCount: Int,
    val lastFollowUpAt: Long?
)
```

### ApplicationStatus (enum)
```
Applied → HR Interview → User Interview → Manager Interview → CTO Interview → Offer → Rejected → Ghosted
```

### Recruiter
```kotlin
data class Recruiter(
    val id: String,
    val name: String,
    val email: String?,
    val linkedInUrl: String?,
    val company: String,
    val notes: String?
)
```

### FollowUpLog
```kotlin
data class FollowUpLog(
    val id: String,
    val applicationId: String,
    val sentAt: Long,
    val channel: FollowUpChannel,        // Email, LinkedIn, Phone
    val message: String?,
    val aiGenerated: Boolean
)
```

---

## Features

### Phase 1 — Core (MVP)

- [ ] Add a job application (company, role, platform, date)
- [ ] Attach recruiter contact (name, email, LinkedIn URL)
- [ ] View all applications in a list, sorted by date
- [ ] Update application status manually
- [ ] View application detail screen
- [ ] Edit and delete applications
- [ ] Local persistence via SQLDelight

### Phase 2 — Follow-up Intelligence

- [ ] Configurable follow-up rules (e.g. remind after 7 days of no response)
- [ ] Follow-up due list — applications that need attention today
- [ ] Log a follow-up action (channel, optional message, timestamp)
- [ ] Follow-up counter per application
- [ ] Escalation logic: nudge → follow-up → mark as ghosted automatically after threshold
- [ ] Push notifications (platform-native, triggered by shared ReminderScheduler)

### Phase 3 — AI Integration

- [ ] **Draft follow-up message** — given company, role, recruiter name, days elapsed, generate a professional follow-up email or LinkedIn message
- [ ] **Application health score** — AI evaluates the full pipeline (response rate, ghosted %, follow-up timing) and returns actionable feedback
- [ ] **Job description summarizer** — paste a JD, receive key requirements and an interview prep checklist
- [ ] **Interview prep assistant** — based on role and company, generate likely interview questions with suggested answers

---

## Follow-Up Rule Engine (Shared Module)

The `FollowUpRuleEngine` in the shared module is responsible for:

- Evaluating each application against configurable rules
- Returning a list of `FollowUpDue` objects with urgency levels
- Default rules:
  - No response after **7 days** → first follow-up nudge
  - No response after **14 days** → second follow-up
  - No response after **21 days** → mark as Ghosted candidate
- Rules are user-configurable (stored in SQLDelight preferences table)

---

## AI Service (Shared Module)

`AIService` lives in the shared KMP module and uses **Ktor** to call the AI provider API. Both platforms consume this through use cases — no duplication.

### Responsibilities
- `draftFollowUpMessage(application: JobApplication, recruiter: Recruiter?): String`
- `scoreApplicationHealth(applications: List<JobApplication>): HealthReport`
- `summarizeJobDescription(rawText: String): JDSummary`
- `generateInterviewQuestions(role: String, company: String): List<String>`

### API Provider
- Primary: **Claude API (Anthropic)** — `claude-sonnet-4-6` model
- Fallback: OpenAI — `gpt-4o`
- API key stored securely via platform-native secure storage (Keychain on iOS, EncryptedSharedPreferences on Android), injected into shared module at runtime

---

## Notification Strategy

Push notifications are **platform-native** but driven by shared logic:

- Shared `ReminderScheduler` computes which applications need follow-up and when
- iOS: `UNUserNotificationCenter` consumes scheduler output
- Android: `WorkManager` + `NotificationManager` consumes scheduler output
- Scheduler runs on app foreground and optionally on background fetch (iOS) / background work (Android)

---

## Screens

### iOS (SwiftUI)
| Screen | Description |
|---|---|
| `ApplicationListView` | Main list, filterable by status |
| `ApplicationDetailView` | Full detail, follow-up history, status controls |
| `AddEditApplicationView` | Form to add or edit an application |
| `RecruiterDetailView` | View/edit recruiter contact |
| `FollowUpDueView` | List of applications needing follow-up today |
| `AIComposeView` | AI-generated message with edit + copy/send options |
| `HealthReportView` | AI-generated pipeline health score and feedback |
| `SettingsView` | Follow-up rule configuration, AI provider config |

### Android (Jetpack Compose)
Mirror of iOS screens with equivalent names suffixed `Screen` instead of `View`.

---

## Build Instructions

### Prerequisites
- Android Studio Hedgehog or later
- Xcode 15 or later
- JDK 17
- Kotlin 1.9+
- CocoaPods (for iOS KMP framework integration)

### Setup
```bash
# Clone the repository
git clone https://github.com/your-username/Shortlist.git
cd Shortlist

# Generate KMP shared framework for iOS
./gradlew :shared:podPublishDebugXCFramework

# Open Android project
# Open in Android Studio

# Open iOS project
cd iosApp
pod install
open iosApp.xcworkspace
```

### Environment Variables
Create a `local.properties` file in the root (never commit this):
```
ANTHROPIC_API_KEY=your_key_here
OPENAI_API_KEY=your_key_here (optional fallback)
```

On iOS, keys are injected via a `Config.xcconfig` file (also gitignored).

---

## Project Initialization

This project was scaffolded using the official KMP wizard at [kmp.jetbrains.com](https://kmp.jetbrains.com) with the following options:
- Targets: Android + iOS
- iOS integration: CocoaPods
- UI: None (native UI per platform)
- Sample code: Disabled

---

## Development Phases & Priority

| Phase | Milestone | Status |
|---|---|---|
| 0 | Project scaffold + shared module setup | To Do |
| 1 | Domain models + SQLDelight schema | To Do |
| 2 | Repository layer (CRUD) | To Do |
| 3 | FollowUpRuleEngine (shared) | To Do |
| 4 | Native UI — both platforms (MVP screens) | To Do |
| 5 | Push notifications — both platforms | To Do |
| 6 | AI integration via Ktor + AIService | To Do |
| 7 | Health report + JD summarizer AI features | To Do |
| 8 | Polish, edge cases, App Store / Play Store prep | To Do |

---

## Notes for Claude Code

- Always implement shared logic in `/shared` first before touching platform code
- ViewModels must **never** be placed in the shared module — keep them platform-native
- All network calls (AI API) go through `AIService` in the shared module via Ktor
- Use `StateFlow` in shared use cases; wrap to `@Published` on iOS using KMPNativeCoroutines
- SQLDelight schema file lives at `/shared/src/commonMain/sqldelight/`
- Platform-specific implementations (e.g. secure storage, notification scheduling) use the `expect/actual` pattern
- Do not use any CMP (Compose Multiplatform) for UI — SwiftUI and Compose stay fully native
- Follow-up rule thresholds must be user-configurable, not hardcoded
- AI prompts should be defined as constants in the shared module, not scattered across ViewModels
