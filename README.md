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

EcoHabits turns everyday green intentions into a daily habit. Pick a challenge
from mobility, energy, consumption or nutrition, commit to 3–30 days, and tick
off each day on a calendar. Points, CO₂ savings and streaks are calculated from
your actual check-ins — not from a counter that can drift out of sync.

The app is **local-first**: no account, no backend, no tracking. Everything lives
in a Room database on the device.

> This repository is a ground-up cleanup of a university group project. The
> original submission was a collection of Kotlin files with no build setup and a
> number of compile-time and state-management problems. The feature set is
> preserved, but the codebase has been restructured, repaired and simplified for
> use as a portfolio project. See [What changed](#what-changed) for the details.

## Features

- **16 starter challenges** across four categories, plus user-created challenges
- **Flexible commitments** — choose 3, 7, 14 or 30 days
- **Day-by-day calendar** with retroactive check-ins; missed days are derived automatically
- **Derived progress** — points, CO₂ savings, active days and streaks are always computed from stored check-ins
- **Statistics** with overall completion, per-category progress and unlockable achievements
- **Daily reminder** using WorkManager, with the Android 13+ notification permission flow
- **Home customisation** — hide finished or running challenges from Home and undo it from a snackbar
- **Material 3 UI** with light/dark themes, edge-to-edge layout and a branded splash screen
- **Offline only** — Room database, no network permission, no analytics

## Screenshots

| Discover & challenge | Statistics | Profile |
|---|---|---|
| <img src="docs/screenshots/challenge.png" width="240" alt="Challenge detail" /> | <img src="docs/screenshots/stats.png" width="240" alt="Statistics" /> | <img src="docs/screenshots/profile.png" width="240" alt="Profile" /> |

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.1 |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| State | ViewModel, Kotlin Coroutines, StateFlow / Flow |
| Persistence | Room 2.7 with KSP, hand-written schema export |
| Background work | WorkManager (unique periodic work for reminders) |
| Build | Gradle 8.10, AGP 8.7, version catalog (`libs.versions.toml`) |
| Tests | JUnit 4, pure Kotlin domain tests |
| SDK | compile/target 35, min 26 |

## Architecture

```
┌────────────────────────────── Compose UI ───────────────────────────────┐
│ Home · Discover · Category · Challenge · Progress · Statistics · Profile │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │ UI events / StateFlow
┌───────────────────────────────────▼─────────────────────────────────────┐
│ ViewModels — one per screen, no Android framework logic                 │
└───────────────────────────────────┬─────────────────────────────────────┘
                                    │ suspend calls / Flow
┌───────────────────────────────────▼─────────────────────────────────────┐
│ Repositories — transactions, day toggles, profile, reminder sync        │
└───────────────┬───────────────────────────────────────┬─────────────────┘
                │                                       │
     Room (challenges, day_progress,          WorkManager (daily reminder)
           user_profile)                             + notification channel
                                    │
┌───────────────────────────────────▼─────────────────────────────────────┐
│ Domain — models, ChallengeProgress, StatsCalculator, StreakCalculator    │
│ Pure Kotlin, no Android dependencies, covered by unit tests              │
└─────────────────────────────────────────────────────────────────────────┘
```

A small manual dependency graph (`di/AppContainer`) wires the database,
repositories and reminder scheduler at application start. This keeps the wiring
visible in one file and avoids annotation-processing overhead for a project of
this size.

### Key design decisions

- **Only completed days are stored.** A day in the challenge window that is in
  the past and has no row is *missed*. No background job has to sweep the
  database, and the calendar can be reconstructed for any month.
- **Statistics are derived, never mutated.** The user table stores a name and
  reminder preferences only. Points, CO₂ and streaks come from the challenge and
  check-in rows, so completing a challenge twice or editing data cannot award
  points twice.
- **Durations are integers.** The original code parsed strings such as
  `"7 Tage"` in three different places. `durationDays: Int` removes that class of
  bug and makes date arithmetic deterministic.
- **Dates are `java.time` values.** Challenges store timestamps; check-ins store
  an epoch day. Calendar logic uses `LocalDate`, not `SimpleDateFormat` plus
  string keys.
- **Multi-table writes are transactional.** Starting, completing, abandoning or
  resetting a challenge touches both tables and runs inside
  `RoomDatabase.withTransaction`.
- **One-shot UI events use a `Channel`** (e.g. profile confirmations); persistent
  state uses `StateFlow`.
- **Manual dependency injection.** `AppContainer` is constructed by
  `EcoHabitsApplication`; ViewModels are created by small `viewModelFactory`
  initializers.

### Data model

| Table | Purpose |
|---|---|
| `challenges` | Title, description, category, points, `durationDays`, status, timestamps, Home visibility |
| `day_progress` | One row per completed day: `(challengeId, epochDay)` primary key, cascade delete |
| `user_profile` | Single local profile: name, reminder enabled, reminder hour/minute |

The exported Room schema is committed under
[`app/schemas/`](app/schemas/), so future migrations have a baseline.

## Project structure

```
app/src/main/java/com/ecohabits/
├─ MainActivity.kt              // splash API, edge-to-edge, Compose entry point
├─ EcoHabitsApplication.kt      // container + first-run seeding + reminder sync
├─ di/AppContainer.kt
├─ domain/
│  ├─ model/                    // Challenge, Category, ChallengeProgress, UserStats...
│  ├─ StatsCalculator.kt        // pure aggregation
│  └─ StreakCalculator.kt       // pure streak logic
├─ data/
│  ├─ local/                    // Room entities, DAOs, converters, database
│  ├─ repository/               // ChallengeRepository, UserRepository
│  ├─ seed/                     // starter catalogue
│  └─ reminder/                 // WorkManager worker, scheduler, notification channel
└─ ui/
   ├─ EcoHabitsApp.kt           // NavHost
   ├─ navigation/Routes.kt
   ├─ theme/                    // colours, typography, category styling
   ├─ components/               // cards, dialogs, progress ring, shared layout
   ├─ preview/                  // @Preview composables for Android Studio
   └─ screens/                  // home, catalog, challenge, progress, stats, profile
```

## Getting started

### Requirements

- JDK 17
- Android Studio (or the Android SDK with platform 35)
- An emulator or device running Android 8.0 (API 26) or newer

### Build and run

```bash
git clone <your-fork-url>
cd EcoHabits
./gradlew assembleDebug
```

Open the project in Android Studio and run the `app` configuration, or install
the APK directly:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

`local.properties` (SDK path) is intentionally ignored by Git. Android Studio
creates it automatically; for command-line builds without Studio, either set
`ANDROID_HOME` to your SDK path or create `local.properties` with
`sdk.dir=/path/to/Android/Sdk`.

### Checks

```bash
./gradlew testDebugUnitTest   # 19 pure-Kotlin domain tests
./gradlew lintDebug           # Android lint
./gradlew assembleRelease     # R8 + resource shrinking (unsigned APK)
```

## Testing

The tests focus on the logic that is easiest to get wrong and hardest to verify
by clicking around:

- `ChallengeProgressTest` — day states, completed/missed/open counts, toggle
  eligibility, CO₂ calculation, completion, clamping after the end date.
- `StreakCalculatorTest` — current and longest streaks, gaps, the "grace day"
  after midnight, empty history.
- `StatsCalculatorTest` — points, completion percentages, active-day counts,
  per-category aggregation and achievement thresholds.

The repository and UI layers are deliberately thin; most behaviour is a pure
function of the domain model, which keeps the test suite fast and deterministic.

## What changed

The original submission was a source dump of 45 Kotlin files with no Gradle
files, manifest or resources. This version rebuilds the project around a
conventional single-module Android structure and fixes the following concrete
issues:

**Build and correctness**

- Added Gradle Kotlin DSL, version catalog, manifest, resources, themes,
  launcher/splash assets, ProGuard rules and a CI workflow.
- Removed invalid `import AppState` (a declaration in the default package), the
  conflicting `ErrorScreen` overloads and the `Long`/`String` mismatch in
  `ChallengeProgressDao`.
- Removed hard-coded `R.drawable.*` references that did not exist in the
  submission and replaced them with vector assets and emoji category markers.
- Moved `NotificationFrequency` out of a screen file; profile settings now live
  in the data layer and are actually scheduled.
- Renamed the package from `com.example.ecohabits` to `com.ecohabits`.

**State and data**

- Deleted the mutable global `ProgressRepositoryHolder`; progress is now scoped
  to the navigation entry through a real ViewModel.
- Removed the `remember { ProgressViewModel(...) }` misuse that leaked
  coroutines outside the ViewModel store.
- Removed two competing seed paths (one inside a Flow mapper, one in
  `MainActivity`) that could insert sample data twice. Seeding is one idempotent
  transaction at startup.
- Fixed entity mapping that reset `isVisibleOnHome` on every update, causing
  "hidden" challenges to reappear.
- Made points/CO₂/streak derived. The old repository awarded points on every
  update of an already-completed challenge.
- Replaced three duration-string parsers and `SimpleDateFormat` keys with
  `durationDays` and `LocalDate`/epoch-day values.
- Added database transactions for multi-table operations.

**UI and lifecycle**

- Replaced the artificial 2.5-second splash delay with the AndroidX
  SplashScreen API.
- Removed the app-wide `CoroutineScope` and the `while (true)` polling loop that
  re-marked missed days every five minutes.
- Replaced the nested `LazyVerticalGrid` inside a `verticalScroll` column (which
  is unsupported and caused measurement issues) with a deterministic 6×7
  calendar grid.
- Removed duplicate card components and the unused/duplicated screen helpers.
- Moved every user-facing string into `strings.xml` and translated the UI to
  English for a broader portfolio audience.
- Added a real notification channel, WorkManager scheduling and the Android 13
  permission request; the old notification screen only wrote a flag to the
  database.

The result is roughly **40% fewer lines** than the original, while adding real
reminders, a custom-challenge flow, tests, lint and CI. More importantly, there
is no global mutable state and the parts that can silently drift — dates, points,
streaks — are pure functions with tests around them.

## Notes and limitations

- CO₂ values are **illustrative per-category estimates** (kg per day), not a
  verified carbon calculator. The UI labels them as estimates.
- Daily reminders use WorkManager's periodic scheduler and are therefore
  approximate, subject to Doze and battery optimisations.
- The UI is English-only; all strings are externalised so a translation can be
  dropped into `values-xx/strings.xml`.
- Data is stored locally and included in Android's normal backup rules. There is
  no account, sync or sharing feature.
- The release build is unsigned in this repository; configure your own signing
  key before publishing.

## License

[MIT](LICENSE)
