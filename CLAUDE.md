# Tickstreak (habit tracker)

Native Android app in Kotlin and Jetpack Compose. This file only points to things; read each source when the task needs it, not upfront.

## Where to look

- **App behavior, validation, edge cases:** `specs/habit-tracker-design.md`
- **Any UI work:** `specs/Habit Tracker — Design System & Screens.html`.
- **Fonts:** `specs/Fonts/` (Inter, Manrope)

If the two specs disagree, the Markdown wins for behavior and the HTML wins for looks.

## Which skill to use

Load the matching skill before writing or reviewing that kind of code:

- Architecture, package structure: `android-module-structure`
- ViewModels, screen state (MVI): `android-presentation-mvi`
- Composables, theme: `android-compose-ui`
- Data layer: `android-data-layer`
- Dependency injection (Koin): `android-di-koin`
- Navigation: `navigation-3`
- Errors, `Result` types: `android-error-handling`
- Tests: `android-testing`

Use any other available skill when it fits the task. If a skill listed here is missing, say so instead of guessing its contents.

## Rules

- **Single module, layered packages.** Use the same package structure as the `android-module-structure` skill (core, feature, etc.), but as packages within `:app`, not separate modules.
- **Test changed logic.** Add or update unit tests whenever you add or change logic (ViewModels, domain, data). CI requires 70% coverage of changed lines, not counting composables, themes and DI.
- **Lazy mockup loading.** When building UI, read the HTML mockup file for that specific screen only; do not read the entire file upfront.
- **Git hygiene.** `git add` every new file immediately after creating it. Create meaningful, modular commits at logical checkpoints; don't batch everything into one giant commit.

## CI

- **Before every push:** `git add` your changes, then run `./scripts/ci-local.sh`. It runs the same script as the required PR checks and ends with a table of each problem and the command to reproduce it.
- **After a merge:** CI also runs `./scripts/ci-local.sh release` (minified build and size report) and `./scripts/ci-local.sh instrumented` on emulators. Run `release` yourself after adding a library or using reflection or serialization, since R8 problems only show up there.
- **Formatting:** `./gradlew spotlessApply` fixes most of it.
- **Failed PR:** `gh run view <run-id> --log-failed` shows the same table.
- **Fix the cause; never weaken a check to make it pass.** Do not delete or disable tests, add suppressions, regenerate `app/lint-baseline.xml`, or loosen `config/detekt/detekt.yml`, `.editorconfig` or anything in `scripts/ci*` or `.github/`. If a check itself is wrong, say so and ask.
- **Guardrails:** deleting or renaming a test, adding a suppression, or changing a check's configuration fails the PR. If it is really needed, explain why in the PR and ask the owner for the `guardrail-override` label. Never apply that label yourself.
- **Dependencies:** exact versions only. After changing one, run `./gradlew :app:dependencies --write-locks` and commit `app/gradle.lockfile`.

## Releases

Only the owner releases. In a PR, raise `versionCode` and `versionName` in `app/build.gradle.kts`. After it is merged, the owner pushes a tag matching `versionName` (for example `v1.1`) on `main` and approves the `release` environment; `.github/workflows/release.yml` then signs and publishes to GitHub Releases. Agents never create tags or handle signing keys.
