# Countdown

A minimalist, privacy-first **Countdown & Home Screen Widget** app for Android built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

Designed for clarity, calm typography, and zero distractions — **100% offline** with no ads, no analytics, and no `INTERNET` permission.

---

## Features

- **Minimalist Editorial UI**
  - Clean, distraction-free home screen with live ticking countdowns (`tnum` tabular numerals), search, sort, list/grid toggle, and undoable delete.
  - System, Light, Dark, AMOLED Black, and Android 12+ Material You dynamic color themes.
- **5 Customizable Home Screen Widget Styles**
  - **Card**, **Ring**, **Halo** (24 orbital ticks), **Capsule**, and **Minimal**.
  - Hybrid `RemoteViews` architecture with native `TextView` vector typography that scales cleanly from `1x1` to `4x4`.
  - One-tap **Pin Widget** directly from the editor or Home menu.
- **6 Expressive Font Styles**
  - **Light**, **Tall** (Condensed), **Bold**, **Serif**, **Mono**, and **Casual** — applied consistently across the app and home screen widgets.
- **10 Color-Theory Palettes**
  - High-contrast curated palettes (*Focus, Sage, Coral, Golden, Lavender, Oceanic, Obsidian, Nordic, Sand, Matcha*) crafted for OLED and daylight legibility.
- **Smart Time & Recurrence**
  - Countdown & Count-Up modes, `One-time`, `Daily`, `Weekly`, `Monthly`, and `Yearly` recurrence with DST-safe `java.time` rollover.
- **Calendar Import & Local Backups**
  - Optional on-demand `READ_CALENDAR` import of upcoming events.
  - Local **JSON Export & Import** via Android's Storage Access Framework (no account required).
- **Reminders & Reliability**
  - Local notification reminders (`At event time`, `15m`, `1h`, `1d`, `1w` before) and midnight widget refresh with `BOOT_COMPLETED`, `TIMEZONE_CHANGED`, and `DATE_CHANGED` receivers.
- **Production Ready**
  - In-app **Privacy Policy**, **Terms & Conditions**, **Open Source Licenses**, live **Permissions Overview**, and **Clear All Data** safeguard.

---

## Privacy & Permissions

Countdown does **not** request `android.permission.INTERNET`. All events, styles, and widget bindings stay strictly in your device's private SQLite database.

| Permission | Purpose |
| :--- | :--- |
| `POST_NOTIFICATIONS` | Optional; requested when enabling event reminders (Android 13+) |
| `READ_CALENDAR` | Optional; requested only when tapping *Import from Calendar* |
| `USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` | Accurate local reminder notifications and midnight widget ticks |
| `RECEIVE_BOOT_COMPLETED` | Reschedules widgets and reminders after device reboot |
| `VIBRATE` | Notification alert vibration |

---

## Tech Stack

- **Language**: Kotlin 2.0.21
- **UI**: Jetpack Compose + Material 3 (`compose-bom:2024.10.01`)
- **Widgets**: Hybrid `AppWidgetProvider` + `RemoteViews` + `Canvas`
- **Storage**: Local `SQLiteOpenHelper` + `SharedPreferences` + `org.json`
- **Min / Target SDK**: Android 8.0 (`minSdk 26`) / Android 15 (`targetSdk 35`)

---

## Download (APK)

Pre-built APK releases are published directly on GitHub Releases:

- **Latest Release (`v1.0.0`)**: [countdown-v1.0.0.apk](https://github.com/Prashantispacific/countdown-widget/releases/tag/v1.0.0)
- **All Releases**: https://github.com/Prashantispacific/countdown-widget/releases

---

## Build from Source

```bash
# Clone the repository
git clone https://github.com/Prashantispacific/countdown-widget.git
cd countdown-widget

# Build debug APK
./gradlew assembleDebug
```

*(Ensure `ANDROID_HOME` or `local.properties` points to your Android SDK with API 35.)*

---

## License

This project is licensed under the **MIT License** — Copyright (c) 2026 Prashant. See the [LICENSE](LICENSE) file for the full license text.

- **Third-Party Libraries**: Built with AndroidX, Jetpack Compose, Material Components for Android, and the Kotlin Standard Library (licensed under the Apache License, Version 2.0).
- **Engineering Log**: See [ACTIVITY_LOG.md](ACTIVITY_LOG.md) for the development and troubleshooting thread.
