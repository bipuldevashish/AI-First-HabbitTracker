<div align="center">

<img src="docs/icon.svg" width="96" alt="Tickstreak icon">

# Tickstreak

A habit tracker for Android. Tick off today's habits, build streaks, and see how your month is going.

[![PR checks](https://github.com/bipuldevashish/AI-First-HabbitTracker/actions/workflows/pr.yml/badge.svg?branch=main)](https://github.com/bipuldevashish/AI-First-HabbitTracker/actions/workflows/pr.yml)
[![Main and nightly](https://github.com/bipuldevashish/AI-First-HabbitTracker/actions/workflows/main.yml/badge.svg?branch=main)](https://github.com/bipuldevashish/AI-First-HabbitTracker/actions/workflows/main.yml)
![Kotlin 2.5.0](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-34A853?logo=android&logoColor=white)

<img src="docs/screenshots/today.png" width="30%" alt="Today screen: five habits with streaks, three of them completed">
<img src="docs/screenshots/statistics.png" width="30%" alt="Statistics screen: weekly percentage, best streak, activity grid and streaks per habit">
<img src="docs/screenshots/new-habit.png" width="30%" alt="New Habit screen: icon picker, name and days of the week">

</div>

## Contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Getting started](#getting-started)
- [Testing and CI](#testing-and-ci)
- [Built with AI](#built-with-ai)
- [Contact](#contact)
- [License and credits](#license-and-credits)

## Features

- **Today:** the habits scheduled for today, with daily progress. One tap completes a habit or undoes it.
- **Flexible schedules:** pick any days of the week. Days off never break a streak.
- **Streaks:** the current and best streak for every habit.
- **Statistics:** this week's percentage and an activity grid for the last four weeks.
- **Create and edit:** 20 custom icons, with unsaved input kept if Android closes the app in the background.
- **Private:** no account, no ads, and no internet permission.

## Tech stack

| Area | Used here |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation 3 |
| State | ViewModel, Coroutines and Flow (MVI) |
| Database | Room |
| Dependency injection | Koin |
| Unit tests | JUnit 5, Turbine, AssertK |
| UI tests | Compose UI Test |
| Code quality | ktlint, detekt, Android Lint, Konsist, Kover |

## Architecture

The app is one Gradle module with clean architecture layers as packages. `presentation` and `data` both depend on `domain`, which is plain Kotlin with no Android code.

```mermaid
flowchart LR
    P["presentation<br/>Compose screens, ViewModels"] --> D["domain<br/>habits, streaks, progress"]
    A["data<br/>Room, system date"] --> D
```

```text
com.bipuldevashish.habittracker
├── core
│   ├── data            Room database and data sources
│   ├── designsystem    theme, icons and shared components
│   ├── domain          habit model, streak and progress rules
│   └── presentation    helpers shared by the screens
├── feature
│   ├── habiteditor     create and edit a habit
│   ├── stats           statistics
│   └── today           today's habits
└── navigation          connects the features
```

Some decisions behind the code:

- **Streaks are calculated, never stored.** They come from the completion history, so they can't get out of sync with it.
- **One direction for data.** Each screen draws a single state object and sends actions to its ViewModel. Room tells the ViewModel when something changes.
- **Failures are values.** Database errors are returned as a typed `Result`, so a screen can show a message and keep the user's input.
- **The date is observed.** Today's list updates at midnight or after a time zone change, even while the app is open.
- **Boundaries are tested.** Konsist tests fail the build if a layer or feature imports something it shouldn't.

## Getting started

You need a recent Android Studio that supports Android Gradle Plugin 9.5, and a device or emulator with Android 8.0 (API 26) or newer.

```bash
git clone https://github.com/bipuldevashish/AI-First-HabbitTracker.git
cd AI-First-HabbitTracker
./gradlew installDebug
```

Or open the folder in Android Studio and run the `app` configuration.

## Testing and CI

Unit tests cover the streak rules, ViewModels and data mapping. Emulator tests run the real screens and database together.

| Command | What it runs |
|---|---|
| `./scripts/ci-local.sh` | Everything a pull request must pass |
| `./scripts/ci-local.sh instrumented` | Tests on a connected device or emulator. This uninstalls the app from it. |
| `./scripts/ci-local.sh release` | A minified release build and a size report |

GitHub Actions calls the same script:

- **On every pull request:** formatting, static analysis, unit tests, 70% coverage of changed lines, a build and a secret scan.
- **After a merge and every night:** emulator tests on Android 8.0 and 16, and the minified release build.

## Built with AI

This project is also an experiment in building a full app with an AI coding agent, [Claude Code](https://claude.com/claude-code). What keeps the results consistent is in the repo:

- **[Specs](specs/habit-tracker-design.md)** describe the behavior, and an HTML mockup describes the look.
- **[CLAUDE.md](CLAUDE.md)** holds the project rules, and [skills](.claude/skills) hold the coding conventions for each layer.
- **[Guardrails](scripts/ci/guardrails.py)** fail a pull request that removes a test, adds a suppression or loosens a check.

Each feature was built on its own branch and merged through a pull request.

## Contact

Made by **Bipul Devashish**: [bipuldevashish@gmail.com](mailto:bipuldevashish@gmail.com) · [GitHub](https://github.com/bipuldevashish)

## License and credits

The code is available under the [MIT License](LICENSE).

[Inter](https://github.com/rsms/inter) and [Manrope](https://github.com/googlefonts/manrope) are used under the SIL Open Font License. The license texts are in [`specs/Fonts`](specs/Fonts).
