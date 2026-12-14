# EcoHabits

**Small habits. Real impact.** A local-first Android habit tracker for sustainable living.

![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?logo=sqlite&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

<p align="center">
  <img src="docs/screenshots/home.png" width="220" alt="Home screen" />
  <img src="docs/screenshots/discover.png" width="220" alt="Discover screen" />
  <img src="docs/screenshots/progress.png" width="220" alt="Progress screen" />
  <img src="docs/screenshots/completion.png" width="220" alt="Completion dialog" />
</p>
<p align="center">
  <img src="docs/screenshots/challenge.png" width="220" alt="Challenge detail" />
  <img src="docs/screenshots/stats.png" width="220" alt="Statistics" />
  <img src="docs/screenshots/profile.png" width="220" alt="Profile" />
</p>

EcoHabits turns everyday green intentions into a daily habit. Pick a challenge
from mobility, energy, consumption or nutrition, commit to 3–30 days, and tick
off each day on a calendar. Points, CO₂ savings and streaks are always derived
from your actual check-ins.

The app is **local-first**: no account, no backend, no tracking. Everything lives
in a Room database on the device.

> This repository is a cleaned-up version of a university group project. The
> original was a 45-file Kotlin source dump with no build setup; the feature set
> is preserved but the codebase has been restructured and repaired. See
> [Refactoring highlights](#refactoring-highlights).

## Features

- **16 starter challenges** across four categories, plus custom challenges
- **Flexible commitments** — 3, 7, 14 or 30 days
- **Calendar check-ins** with retroactive days; missed days are derived automatically
- **Statistics** with completion, per-category progress and achievements
- **Daily reminder** via WorkManager, including the Android 13+ permission flow
- **Home customisation** with hide/restore and snackbar undo
- **Material 3 UI** with light/dark themes, edge-to-edge layout and splash screen
- **Offline only** — Room database, no network permission, no analytics

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.1 |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| State | ViewModel, Coroutines, StateFlow / Flow |
| Persistence | Room 2.7 with KSP and exported schema |
| Background work | WorkManager (unique periodic reminder) |
| Build | Gradle 8.10, AGP 8.7, version catalog |
| SDK / tests | compile/target 35, min 26; JUnit 4 |

## Architecture

```text
Compose screens
      ↓ StateFlow / events
ViewModels
      ↓ Flow / suspend functions
Repositories ──► Room (challenges, day_progress, user_profile)
      │
      └─────────► WorkManager (daily reminder)

Domain (ChallengeProgress, StatsCalculator, StreakCalculator) is pure Kotlin.
```

A small manual dependency graph (`di/AppContainer`) wires the database,
repositories and reminder scheduler at startup.

### Data model

| Table | Purpose |
|---|---|
| `challenges` | Title, description, category, points, duration, status and timestamps |
| `day_progress` | One row per completed day: `(challengeId, epochDay)`, cascade delete |
| `user_profile` | Single local profile: name and reminder settings |

The exported schema is committed under [`app/schemas/`](app/schemas/).

## Project structure

```text
app/src/main/java/com/ecohabits/
├─ domain/     pure models, stats and streak calculators
├─ data/       Room, repositories, seed data, reminder worker
└─ ui/         Compose screens, navigation, components, theme
```

## Getting started

Requires JDK 17, Android SDK 35 and a device/emulator running API 26+.

```bash
git clone https://github.com/Immortal9927/EcoHabits_uni_project.git
cd EcoHabits_uni_project
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or open the project in Android Studio and run the `app` configuration.
If Studio's bundled JDK is newer than Gradle 8.10 supports, set the Gradle JDK
to 17 or 21 under **Settings → Build, Execution, Deployment → Build Tools → Gradle**.
`local.properties` is ignored by Git; Android Studio creates it automatically.
For command-line builds, set `ANDROID_HOME` or add `sdk.dir` to `local.properties`.

```bash
./gradlew testDebugUnitTest   # 19 domain tests
./gradlew lintDebug
./gradlew assembleRelease     # R8 + resource shrinking, unsigned
```

## Tests

Nineteen JUnit tests cover the logic easiest to get wrong: day states and
completion, streak gaps and grace days, points, category aggregation and
achievement thresholds. Most behaviour is a pure function of the domain model,
so the repository and UI layers stay thin.

## Refactoring highlights

- Added the missing Gradle setup, manifest, resources, themes, launcher assets and CI.
- Fixed compile blockers: invalid default-package import, conflicting screen
  signatures, a `Long`/`String` DAO mismatch and missing drawables.
- Removed the mutable global `ProgressRepositoryHolder` and a leaked
  `remember { ViewModel }`; progress now lives in a properly scoped ViewModel.
- Replaced two competing seed paths with one idempotent startup transaction.
- Fixed double-awarded points and an entity mapping that reset Home visibility.
- Replaced duration strings and `SimpleDateFormat` keys with `durationDays`,
  `LocalDate` and epoch-day values.
- Added transactions for multi-table writes and real WorkManager reminders.
- Replaced the fake splash delay, infinite polling loop and nested lazy grid;
  all user-facing strings are externalised.
- Result: roughly 40% fewer lines than the original, with tests and lint.

## Limitations

- CO₂ values are illustrative per-category estimates, not a verified calculator.
- Reminders are approximate (WorkManager) and subject to Doze and battery settings.
- The UI is English-only; strings are ready for `values-xx/` translations.
- Data is local only; the release build is unsigned and there is no sync.

## License

[MIT](LICENSE)
