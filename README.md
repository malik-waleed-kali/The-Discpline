# Personal Discipline Assistant

Offline-first native Android application built with Kotlin, Jetpack Compose, Material Design 3, MVVM, Room, DataStore Preferences, Navigation Compose, WorkManager, and AlarmManager.

## Architecture

- **Data Layer (`data/local`, `data/model`, `data/repository`)**: Room SQLite database as single source of truth (16 normalized entities with unique constraints protecting against duplicate daily occurrences and prayers), DataStore for user settings, atomic `withTransaction` repository sync across Tasks ↔ Prayers ↔ Gym ↔ Habits.
- **Domain Layer (`domain/`)**:
  - `DateUtil`: API 24+ timezone-aware ISO date and scheduling helpers.
  - `TaskStatusEngine`: Stored vs calculated display states (`Due Now`, `Overdue`, `Upcoming`, `Pending`, `Completed`, `Skipped`, `Missed`), manual override preservation, routine mode filtering (`Normal Day`, `Light Day`, `Recovery Day`).
  - `PrayerCalculator`: Offline astronomical estimator (MWL, ISNA, Karachi, Umm al-Qura, Egyptian) — only applied on explicit user confirmation.
  - `AnalyticsEngine`: Daily/Weekly/Monthly metrics, streak calculation respecting schedules/paused/skipped days, offline data-driven Discipline Assistant, optional progressive overload suggestions.
  - `BackupManager`: Versioned Moshi JSON export/import with schema validation, duplicate title detection, corrupt-file handling, and restore preview.
- **Notifications & Widget (`notifications/`, `widget/`)**: Native notification channels, `Mark Done` / `Snooze 10m` actions, deduplicated IDs, boot/timezone receiver, hourly WorkManager overdue sweep, and a Room-backed home-screen widget.
- **UI Layer (`ui/`)**: Custom deep navy/slate/teal theme (`Light`, `Dark`, `Follow System`), bundled Google Fonts (`Plus Jakarta Sans`, `Inter`, `JetBrains Mono`), 5 bottom tabs (`Today`, `Prayers`, `Gym`, `Insights`, `Calendar`) plus secondary screens (`Onboarding`, `Planning`, `Focus Mode`, `Habits & Streaks`, `Settings`).

## Key Fidelity Choices

- **Exact 26 default routine tasks** pre-seeded verbatim; only explicitly supplied times (`Wake Up — 4:00 AM`, `Sleep — 9:00 PM`) and duration (`Afternoon Sleep — 1.5 hours or more`) are pre-filled.
- **Exact 7-day gym split** pre-seeded (`Day 1 (A)` through `Day 7`) with **zero invented exercises**; users add exercises individually or paste via bulk import (`Name | Muscle | Sets | Min-Max | RestSec`).
- **Offline-first privacy**: Zero account required, zero cloud sync required, optional device-lock gate via `KeyguardManager`.

## Current Limitations

- Exact alarm delivery times depend on Android OEM battery optimization and `SCHEDULE_EXACT_ALARM` permission state.
- Drag-and-drop task reordering uses accessible Move Up / Move Down buttons inside each expanded task card for reliable one-handed and TalkBack usability.
- The home-screen widget displays live progress, next task, upcoming prayer, and quick completion; full launcher placement requires user action on the home screen.
