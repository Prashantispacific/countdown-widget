# Countdown App (`dev.countdown.clean`)

Clean, 100% offline Android (Kotlin + Jetpack Compose + Material 3) countdown and home-screen widget app.

## Build & Deploy

- **Gradle executable** (not on `PATH`):
  `C:\Users\prash\.gradle\wrapper\dists\gradle-8.14.3-all\10utluxaxniiv4wxiphsi49nj\gradle-8.14.3\bin\gradle.bat`
- **Build APK** (use `--offline` once dependencies are cached to avoid network stalls):
  ```powershell
  & "C:\Users\prash\.gradle\wrapper\dists\gradle-8.14.3-all\10utluxaxniiv4wxiphsi49nj\gradle-8.14.3\bin\gradle.bat" -p "D:\DEV\Coundown Widget\countdown-app" assembleDebug --offline --no-daemon --no-watch-fs --console=plain
  ```
- **Install & launch on connected phone**:
  ```powershell
  $adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
  & $adb install -r "D:\DEV\Coundown Widget\countdown-app\app\build\outputs\apk\debug\app-debug.apk"
  & $adb shell am start -n dev.countdown.clean/.MainActivity
  ```
- **AGP / SDK note**: Project uses AGP `8.5.2` with `compileSdk = 35` (`gradle.properties` sets `preferIPv4Stack=true` and HTTP timeouts).

## Architecture & Invariants

- **Offline & privacy-first**: Keep `AndroidManifest.xml` free of `INTERNET`, `AD_ID`, billing, or analytics permissions. Use `SQLiteOpenHelper` (`CountdownDatabaseHelper`) and `org.json` (`BackupManager`) instead of heavy external dependencies.
- **Minimalist UI & typography**:
  - Use `tnum` (`fontFeatureSettings = "tnum"`) on live-ticking countdown digits to prevent horizontal jitter.
  - All 6 `FontStyle` options (`LIGHT`, `CONDENSED`, `BOLD`, `SERIF`, `MONO`, `CASUAL`) map to `systemFamily` strings shared by both Compose (`rememberComposeFontFamily`) and `WidgetRenderer` (`Typeface.create`). Preserve `FontStyle.fromStored` for migrating legacy `"SANS"`/`"DISPLAY"` values.
- **Responsive widgets**:
  - `widget_countdown_layout.xml` uses `scaleType="fitCenter"` so `Circle` widgets stay circular and never stretch into ovals.
  - `WidgetRenderer` renders `Circle` as a 1:1 square bitmap (capped at `720px` for `RemoteViews` Binder limits) and adapts `Card` layouts across compact, wide, and standard dimensions using orientation-aware `AppWidgetManager` options.
