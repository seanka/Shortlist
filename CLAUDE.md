# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Current State

This repository currently contains only `README.md` — a detailed product/architecture spec. No code, build files, or KMP scaffold exist yet. The first task is scaffolding (see Development Phases below). Treat the README as the source of truth for intended structure and constraints.

## Project

Shortlist is a job application tracker built with **Kotlin Multiplatform (KMP)**. Business logic is shared across iOS and Android via one KMP shared module; UI is fully native (**SwiftUI** on iOS, **Jetpack Compose** on Android). It integrates an AI provider for follow-up drafting, application health scoring, JD summarizing, and interview prep.

## Repository Structure (intended)

Single **monorepo** following the canonical JetBrains KMP layout. Do not split into multiple repos.

```
/shared       ← KMP shared module (pure Kotlin: use cases, repositories, services, domain, DB)
/androidApp   ← Android app (Kotlin + Jetpack Compose)
/iosApp       ← iOS app (Swift + SwiftUI)
build.gradle.kts
settings.gradle.kts
```

Scaffold via the KMP wizard (kmp.jetbrains.com): Android + iOS targets, iOS integration via **CocoaPods**, UI = None (native per platform), sample code disabled.

## Architecture

The core boundary: **ViewModels are platform-native; everything below them is shared.**

- The shared module exposes **use cases, repositories, services, and domain models**.
- ViewModels (`ApplicationViewModel`, `AIViewModel`) live in `androidApp`/`iosApp`, consume the shared module, and expose state to the native UI. They must **never** be placed in the shared module.
- Use cases expose `StateFlow`; on iOS, wrap to `@Published` via **KMPNativeCoroutines**.
- Platform-specific capabilities (secure storage, notification scheduling) use the Kotlin **`expect`/`actual`** pattern.
- UI stays fully native — **do not use Compose Multiplatform (CMP)**.

### Shared module key components

- **Use cases**: `AddApplicationUseCase`, `UpdateStatusUseCase`, `GetFollowUpsDueUseCase`, `DraftFollowUpMessageUseCase`, `ScoreApplicationHealthUseCase`
- **Repositories** (interface + impl): `ApplicationRepository`, `RecruiterRepository`, `FollowUpRepository`
- **Services**: `AIService` (Ktor), `FollowUpRuleEngine`, `ReminderScheduler`
- **Domain models**: `JobApplication`, `Recruiter`, `FollowUpLog`, `ApplicationStatus` (enum: Applied → HR Interview → User Interview → Manager Interview → CTO Interview → Offer → Rejected → Ghosted)
- **Database**: SQLDelight schema + queries at `/shared/src/commonMain/sqldelight/`

### AI integration

- All AI/network calls go through `AIService` in the shared module via **Ktor** — no duplication across platforms; both platforms reach it through use cases.
- AI prompts are defined as **constants in the shared module**, not scattered across ViewModels.
- Primary provider: Claude API (Anthropic), model `claude-sonnet-4-6`. Fallback: OpenAI `gpt-4o`. (Provider choice is still TBD in the spec.)
- API keys are stored in platform-native secure storage (Keychain on iOS, EncryptedSharedPreferences on Android) and injected into the shared module at runtime.

### Follow-up rule engine

`FollowUpRuleEngine` evaluates applications against **user-configurable** rules (stored in a SQLDelight preferences table — thresholds must not be hardcoded) and returns `FollowUpDue` objects with urgency. Default thresholds: 7 days → first nudge, 14 days → second follow-up, 21 days → Ghosted candidate.

### Notifications

Push notifications are platform-native but driven by the shared `ReminderScheduler`: iOS uses `UNUserNotificationCenter`; Android uses `WorkManager` + `NotificationManager`. Scheduler runs on foreground and optionally on background fetch/work.

## Tech Stack

KMP shared logic · SwiftUI (iOS UI) · Jetpack Compose (Android UI) · SQLDelight (local DB) · Ktor Client (networking) · Kotlin Coroutines + StateFlow · KMPNativeCoroutines (iOS bridge) · MVVM.

## Build & Setup

Prerequisites: Android Studio Hedgehog+, Xcode 15+, JDK 17, Kotlin 1.9+, CocoaPods.

```bash
# Generate the KMP shared framework for iOS
./gradlew :shared:podPublishDebugXCFramework

# Android: open the project root in Android Studio

# iOS:
cd iosApp
pod install
open iosApp.xcworkspace
```

### Secrets (never commit)

- Root `local.properties`: `ANTHROPIC_API_KEY=...` and optionally `OPENAI_API_KEY=...`
- iOS: keys injected via a gitignored `Config.xcconfig`

## Working Conventions

- Implement shared logic in `/shared` first, then wire up platform code.
- Keep shared-module changes and the platform ViewModel changes that consume them in **atomic commits**.

## Development Phases

0 Scaffold + shared module → 1 Domain models + SQLDelight schema → 2 Repository CRUD → 3 FollowUpRuleEngine → 4 Native MVP UI (both platforms) → 5 Push notifications → 6 AI via Ktor/AIService → 7 Health report + JD summarizer → 8 Polish + store prep. All phases are currently To Do.
