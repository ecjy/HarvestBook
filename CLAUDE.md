# HarvestBook — Project Context

## What this is

An Android app that tracks reading time across Kindle, Libby, Kobo, and other ebook apps using UsageStatsManager. Detects foreground sessions, prompts for book attribution with smart defaults (last book read in that app), stores all data locally in Room. Plan is to ship to Google Play Store eventually. v2 (sideload-only) will add an AccessibilityService for auto page tracking.

## Stack

- Kotlin + Jetpack Compose
- Room (SQLite) for persistence
- WorkManager for periodic jobs
- Foreground service for real-time session detection
- Minimum SDK 26 (Android 8.0), target SDK 35
- Single Activity + multiple Compose screens

## Architecture (target)

Multi-module structure to be set up incrementally:

- `:app` — entry, navigation, theme
- `:core:database` — Room entities, DAOs
- `:core:domain` — pure Kotlin models and use cases (no `android.*` imports, JVM-testable)
- `:core:tracking` — UsageStatsManager wrapper, foreground service
- `:feature:onboarding`, `:feature:today`, `:feature:library`, `:feature:stats`

## Build commands

- Build + install on device: **the human clicks Run in Android Studio** — do not suggest `gradlew.bat installDebug`
- Run unit tests: `gradlew.bat test`
- Tail logs filtered to this app: `adb logcat -s "HarvestBook:*"`

## Conventions

- Keep `:core:domain` pure Kotlin so it's JVM-unit-testable
- Use `kotlinx.coroutines` + `Flow` for reactive UI from Room
- One feature module per top-level screen
- Log tag: `"HarvestBook"` everywhere

## Things the human does, not Claude Code

- Approves new Gradle dependencies before they're added
- Runs the app on physical phone (Samsung S24 Ultra) by clicking **Run in Android Studio**
- Uses Android Studio when Layout Inspector or step debugging is needed
- Reviews diffs before commit

## Current state

Hello World app verified running on physical device. Default Compose template still in place. Ready to begin v1 build.
