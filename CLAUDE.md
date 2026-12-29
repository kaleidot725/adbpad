# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Compile all JVM targets
./gradlew :app:compileKotlinJvm

# Run desktop application
./gradlew :app:run

# Run with hot reload (development)
./gradlew :app:runHot

# Run all tests (including PulsePlatform Konsist convention tests)
./gradlew allTests

# Lint check / format
./gradlew ktlintCheck
./gradlew ktlintFormat

# Package installers
./gradlew :app:packageDmg   # macOS
./gradlew :app:packageMsi   # Windows
```

## Module Structure (PulsePlatform v4.7.0)

```
:app                    → Entry point (Main.kt, AdbPadApp.kt), Navigation 3, Koin DI modules, PulsePlatformConventionTest
:feature:main           → MainHost, MainContainer, MainContent + TopContent
:feature:command        → CommandHost, CommandContainer, CommandContent
:feature:text           → TextCommandHost, TextCommandContainer, TextCommandContent
:feature:screenshot     → ScreenshotHost, ScreenshotContainer, ScreenshotContent
:feature:newdisplay     → ScrcpyNewDisplayHost, ScrcpyNewDisplayContainer, ScrcpyNewDisplayContent
:feature:appmanager     → AppManagerHost, AppManagerContainer, AppManagerContent
:feature:setting        → SettingHost, SettingContainer, SettingContent
:feature:devicesetting  → DeviceSettingsHost, DeviceSettingsContainer, DeviceSettingsContent
:core:domain            → Framework/platform/text-free models, repository interfaces (Flow/StateFlow/Result<V, AdbPadError>), multi-step use cases
:core:data              → dadb 2.0.0 AdbClient, JSON persistence (*FileCreator), repository implementations
:core:ui                → Unified UI layer: theme/ (AdbPadTheme, UserColor), strings/ (AppStrings, LocalAppStrings), and reusable components split by kind
:core:util              → Shared utilities (ClipBoardUtils)
```

Dependency direction:
- `:app` → `:feature:*`, `:core:data`, `:core:domain`, `:core:ui`, `:core:util`
- `:feature:*` → `:core:domain`, `:core:ui`, `:core:util` (features never depend on each other or `:core:data`)
- `:core:data` → `:core:domain`
- `:core:ui` → `:core:domain`
- `:core:domain` → nothing

## Architecture: PulsePlatform v4.7.0 (MVI + Navigation 3 + Konsist)

Each feature follows the PulsePlatform desktop layout:

- **`*Host.kt`** — feature root composable creating ViewModels (`rememberPulseViewModel`) and Container (`rememberPulseContainer`) and wrapping contents in `PulseHost`
- **`*Container.kt`** — `PulseContainer<Broadcast, Unicast>` coordinating contents within the feature
- **`*Contracts.kt`** — `PulseBroadcast` / `PulseUnicast` (at feature root) and `PulseState` / `PulseAction` / `PulseEvent` (beside each `PulseViewModel`)
- **`content/<name>/*Content.kt`** — binds a `PulseViewModel` via `PulseContent`
- **`content/<name>/*ViewModel.kt`** — `PulseViewModel<State, Action, Event, Broadcast, Unicast>` (no `var` properties; store state in `PulseState` or use `AtomicReference` for `Job`)
- **`section/` & `component/`** — pure stateless composables taking data and callbacks only, one public composable per file with a matching `@Preview` named `<Name>_Preview`

Architectural conventions are enforced automatically via `PulsePlatformConventionTest` (`:app:jvmTest`), which runs:
- `assertPulseMviConventions()`
- `assertPulseDomainConventions()`
- `assertPulseModuleConventions()`
- `assertPulseKoinConventions()`
- `assertPulseResourceConventions()`

## ADB Communication (`dadb`)

All ADB communication is implemented in `:core:data` via `AdbClient` using `dev.mobile:dadb:2.0.0` (`AdbServer.createDadb`), supporting custom ADB server ports, device listing (`host:devices`), shell execution, raw stream capture (`exec:screencap -p`), sync `push`/`pull`, APK installation (`dadb.install`), and ADB server start/restart.

## Dependency Injection (Koin)

All Koin modules are declared exclusively in `:app` (`app/src/jvmMain/kotlin/jp/kaleidot725/adbpad/di/`):
- `dataModule` — `AdbClient`, file creators, and repository implementations
- `domainModule` — domain use cases
- `featureModule` — feature ViewModels and Containers

## Key Conventions

- Standard Kotlin Multiplatform source sets: `src/jvmMain/kotlin/` and `src/jvmTest/kotlin/`
- `AdbPadTheme` and `UserColor` live in `:core:ui` (`jp.kaleidot725.adbpad.ui.theme`)
- `AppStrings` and `LocalAppStrings` live in `:core:ui` (`jp.kaleidot725.adbpad.ui.strings`) with English, Japanese, Chinese, and Turkish translations
- Island Theme rule: do not set `background(colorScheme.background)` inside `ThreePaneLayout` / `HorizontalPaneLayout` / `VerticalPaneLayout` slots
