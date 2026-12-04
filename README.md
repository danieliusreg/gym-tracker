# Gym Tracker

A focused, offline workout logger for Android, built with Kotlin and Jetpack Compose.
It started as a university coursework project (Vilnius Tech, group MKDf-23/2). Version 2.0 is a redesign aimed at everyday use: it fixes data loss, adds per-set logging and history, and reworks the interface.

## Screenshots

<p align="center">
  <img src="docs/screenshots/home-dark.png" width="170" alt="Home screen, dark theme">
  <img src="docs/screenshots/workout-dark.png" width="170" alt="Active workout, dark theme">
  <img src="docs/screenshots/progress-dark.png" width="170" alt="Progress screen, dark theme">
  <img src="docs/screenshots/profile-dark.png" width="170" alt="Profile screen, dark theme">
</p>

<p align="center">
  <img src="docs/screenshots/home-light.png" width="170" alt="Home screen, light theme">
  <img src="docs/screenshots/progress-light.png" width="170" alt="Progress screen, light theme">
</p>

<sub>Actual app screenshots captured by the author during manual testing, with example workout data recorded at different stages. Additional Lithuanian screenshots are available in <a href="docs/screenshots/lt">the Lithuanian gallery</a>.</sub>

## Features

- **Workout logging**: add exercises and log each set as weight × reps, then tick it off when it's done. Adding a set copies the previous one. Each exercise shows what you lifted last time, and recently used exercise names are suggested.
- **Safe by default**: every change is saved to a local database as you type. A workout in progress survives screen rotation, language changes and the app being closed. You confirm before finishing or discarding a workout, and removing an exercise can be undone.
- **Validation**: weight from 0 to 1000 kg (comma or dot, up to 2 decimals, 0 for body-weight exercises) and reps from 1 to 999. Errors appear next to the field they belong to.
- **Weekly goal**: weeks run Monday to Sunday and are counted from actual workout dates. The week card shows progress towards the goal and which days you trained.
- **Progress**: an 8-week bar chart (volume or number of workouts), a week streak, and history grouped by month. Each workout has a detail page with every set, and a workout can be deleted.
- **Volume**: the sum of weight × reps for completed sets.
- **Profile and settings**: profile photo, name, weekly goal (1–7), theme (system / light / dark) and language (Lithuanian / English). All of these are saved.
- **About the author**: business card, CV and portfolio links, a contact form that opens your email app, a list of saved portfolio projects, and the privacy policy.
- **Layout**: bottom navigation on phones and a navigation rail in landscape or on wide screens. Content width is limited for readability.
- **Accessibility**: 48 dp touch targets, content descriptions, WCAG AA text contrast in both themes, and proper Lithuanian plural forms.

No account, dedicated backend, cloud sync or ads. Workout data is stored locally. External portfolio images and links may require internet access; the contact form opens an external email app.

## Tech stack

| Area | Choice |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3 |
| Persistence | Room (workouts → exercises → sets), SharedPreferences (settings, portfolio) |
| State | ViewModel + Kotlin Flow |
| Navigation | Navigation Compose |
| Images | Coil 3 (portfolio images) |
| Language switching | AppCompat per-app locales |
| Build | Gradle 9.6, AGP 9.4, KSP, compile/target SDK 37, min SDK 24 |

### Project structure

```
app/src/main/java/com/example/sporto_programele/
├── GymTrackerApp.kt        # Application + small dependency container
├── MainActivity.kt
├── data/                   # Room database, repositories, settings
├── domain/                 # Pure Kotlin: models, volume, weeks, input rules, formatting
└── ui/
    ├── components/         # Shared cards, buttons, week card, dialogs, helpers
    ├── navigation/         # Bottom bar / rail and routes
    ├── home/  workout/  progress/  profile/
    └── theme/              # Colours, type scale, shapes, spacing
```

## Design

- Graphite dark theme and light-grey light theme with one green accent: `#34D27A` in dark, `#15803D` in light (both pass WCAG AA).
- Flat surfaces with hairline borders instead of shadows, 12 dp corners, a 4 dp spacing grid, and one type scale with tabular figures for numbers.
- Dynamic colour is off, so the app looks the same on every device.
- Launcher icon: a green dumbbell on graphite, as an adaptive icon with a monochrome layer for Android 13+ themed icons.
- Icons are [Material Symbols](https://fonts.google.com/icons) (Apache License 2.0), converted to vector drawables.

## Running

1. Open the project root in Android Studio and let Gradle sync. This needs the Android SDK 37 platform and a recent JDK; the Gradle wrapper is included.
2. Run the `app` configuration on a device or emulator with Android 7.0 (API 24) or newer.

From the command line:

```bash
./gradlew assembleDebug             # build
./gradlew testDebugUnitTest         # JVM unit tests
./gradlew connectedDebugAndroidTest # database and preferences tests (needs a device/emulator)
```

## Tests

- **Reported build results:** debug and release builds passed, 21 JVM unit tests passed, and lint reported zero errors in the development environment (with the Foojay resolver temporarily disabled locally, not in the committed project).
- **Manual review:** the author ran the app on a phone and captured the screenshots above, demonstrating workout logging, history, both themes and both languages. Full device testing, including the 9 instrumented tests, has not yet been confirmed.

- **Unit tests (JVM)**: volume of completed sets; Monday-based weeks, including the daylight-saving change; chart date labels; week streak; weight and reps parsing and input filters; number formatting; "last time" values.
- **Instrumented tests**: Room repository behaviour (only one active workout, set copying, finishing, undo, cascade delete); data surviving a reopened database; persisted settings; reading portfolio data saved by version 1.1. These use separate database and preferences files, so running them never touches real app data.

## Upgrading from 1.1

The application ID, the portfolio storage key and the profile photo file are unchanged, so an update keeps existing portfolio entries, the photo and the language choice. Version 1.1 kept workouts only in memory, so there was no saved workout history to migrate.

## AI assistance

The 2.0 redesign was developed with the help of an AI assistant (Claude by Anthropic): code analysis, architecture, implementation, tests and this README. Design direction, requirements and review are by the author. Changes are submitted through a pull request for manual review and approval.

## Author

Danielius Regesas, multimedia design student at Vilnius Gediminas Technical University (VILNIUS TECH)
Portfolio: [danieliusregesas.vercel.app](https://danieliusregesas.vercel.app) · Privacy policy: [danieliusreg.github.io/gymtracker-privacy](https://danieliusreg.github.io/gymtracker-privacy/)
