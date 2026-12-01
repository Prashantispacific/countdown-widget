# Activity & Troubleshooting Log

A chronological engineering thread documenting the challenges encountered while building, polishing, and shipping **Countdown** (`dev.countdown.clean`), along with the root causes and fixes applied.

---

## Thread 1: Gradle Dependency Downloads Stalling & Offline Test Runner Failure
- **Difficulty**: Initial Gradle runs stalled on `0`-byte temp downloads (`gradle_download*.bin`) when resolving Android Gradle Plugin `8.7.3` and Compose dependencies over 8 parallel worker threads, and `testDebugUnitTest` later failed when `repo.maven.apache.org` became unreachable (`No such host is known`).
- **Root Cause**: Concurrent HTTP workers and IPv6/keep-alive stalls on Windows JDK 17, plus `8.7.3` not being cached locally (unlike `8.5.2`).
- **Fix**:
  1. Switched `com.android.application` in `build.gradle.kts` to the locally cached `8.5.2`.
  2. Added `-Djava.net.preferIPv4Stack=true`, `-Dorg.gradle.internal.http.connectionTimeout=15000`, and `-Dorg.gradle.internal.http.socketTimeout=15000` to `gradle.properties`.
  3. Ran builds with `--max-workers=2 --no-watch-fs`, then used `assembleDebug --offline` once all app dependencies were cached.

---

## Thread 2: Cluttered UI & Chip Walls on First Device Install
- **Difficulty**: First live screenshots on device (`10BF1B1GK9005KQ`) showed 5 icons crammed into the `HomeScreen` top bar and `EditorScreen` overwhelmed by stacked `FilterChip` groups (`Category`, `Repeat`, `Reminder`, `Widget Style`, `Typography`) where the live preview scrolled out of view.
- **Root Cause**: Exposing every configuration option simultaneously as flat `FlowRow` chips without grouping or visual hierarchy.
- **Fix**:
  1. Simplified `HomeScreen` to **Search** + **More (⋮)** overflow menu + **+ New** Extended FAB, hiding category filter chips unless more than 3 events exist.
  2. Redesigned `EditorScreen` with a **sticky live preview** at the top, a **2-tab switcher** (**Details** | **Style & Widget**) using `AnimatedContent`, single-line dropdown rows for Category/Repeat/Reminder, and a sticky bottom bar (**Pin Widget** | **Save**).

---

## Thread 3: Typography, Minimalism & Editorial Depth
- **Difficulty**: Default Roboto headings and `Sans`/`Display` font options looked too similar and heavy; cards had badge/icon clutter and ticking seconds caused slight horizontal jitter.
- **Root Cause**: `FontStyle.SANS` and `DISPLAY` both mapped to `FontFamily.SansSerif`, and standard proportional numerals shift width as digits change.
- **Fix**:
  1. Replaced `FontStyle` with **6 distinct system typefaces** (`Light`, `Tall`, `Bold`, `Serif`, `Mono`, `Casual`) applied in both Compose UI and `WidgetRenderer`.
  2. Applied `fontFeatureSettings = "tnum"` (tabular numerals), `2.dp` hairline progress bars, and removed per-card badges and inline pin/delete icons.
  3. Added an artistic header (`Canvas` orbital-ring emblem, tracked date eyebrow, two-tone `Count` + *`downs`* title, ambient radial aura) and top-lit glass rim gradients (`Brush.linearGradient`) on cards.

---

## Thread 4: Translucent Surface Text Contrast Bug
- **Difficulty**: After introducing semi-transparent `surfaceVariant.copy(alpha = 0.50f)` cards in `EditorScreen` and `Scaffold(containerColor = Color.Transparent)` in `HomeScreen`, labels (`Date`, `Time`, `Category`, `Count Up Mode`, `No countdowns yet`) rendered in dark black text on a dark background.
- **Root Cause**: Material 3's `Surface` derives `LocalContentColor` via `contentColorFor(color)`; semi-transparent `Color.copy(alpha = ...)` does not match the theme's opaque `surfaceVariant` token and falls back to `Color.Black`.
- **Fix**: Explicitly set `contentColor = MaterialTheme.colorScheme.onSurface` on all translucent `Surface` containers in `EditorScreen.kt` and `contentColor = MaterialTheme.colorScheme.onBackground` on `HomeScreen.kt`'s `Scaffold`.

---

## Thread 5: Home Screen Widget Responsiveness, Text Clipping & Gap Issues
- **Difficulty**:
  1. **Soft/distorted text**: Rasterizing all widget text into a `~352x352` / `~440x440` `Bitmap` with `fitXY` made text look soft and stretched rings on resize.
  2. **Poor hierarchy**: Having the event title (`EndSem End`) inside the circle squeezed the day count (`13`) down to the same visual weight as the title.
  3. **Bottom digit clipping**: Using `wrap_content` + `autoSizeTextType="uniform"` clipped the bottom of `13`.
  4. **Excess gap**: Using `layout_weight="1"` on `FrameLayout` left empty space between the ring and `EndSem End` on tall cells.
  5. **`1x1` small resize overflow**: Fixed `44dp` height + `14dp` padding overflowed `1x1` cells, pushing `DAYS LEFT` and `EndSem End` outside the ring.
- **Root Cause**: Mixing rasterized text bitmaps with `RemoteViews` layout constraints that didn't scale proportionally across `1x1`–`4x4` cells.
- **Fix**:
  1. Switched to **Hybrid Native `RemoteViews`**: `WidgetRenderer` draws only the crisp high-DPI ring/halo/card background, while native `TextView`s render razor-sharp vector text on top.
  2. Moved the event title **outside below the ring** in `widget_circle_layout.xml`, making the day count the centered hero inside the ring.
  3. Wrapped the `1:1` ring tightly with `android:adjustViewBounds="true"` (reserving `20dp` for the title) to eliminate the ring-to-title gap.
  4. Replaced fixed `dp` heights with dynamic proportional `sp` sizing in `CountdownWidgetProvider.kt` (`ringDp = min(widthDp, heightDp - 20)`, scaling `numberSp` `17sp–40sp`, `unitSp` `7.5sp–9.5sp`, and switching to compact `"DAYS"` on `1x1` cells).

---

## Thread 6: Production Readiness & Open-Source Shipping
- **Difficulty**: Needed legal/compliance pages, safe data management, and a clean standalone GitHub release without requiring `INTERNET` permission.
- **Fix**:
  1. Added in-app **Privacy Policy**, **Terms & Conditions**, and **Open Source Licenses** (`LegalDialog.kt`), plus **Clear All Countdowns** confirmation, **Permissions & Battery** status, and **App Version** in `SettingsScreen.kt`.
  2. Added an **Open Source Code** row opening `https://github.com/Prashantispacific/countdown-widget` via `Intent.ACTION_VIEW` (zero `INTERNET` permission required).
  3. Initialized a clean repo with `README.md`, `LICENSE` (MIT), `.gitignore`, pushed `main`, tagged `v1.0.0`, and published the GitHub Release.
