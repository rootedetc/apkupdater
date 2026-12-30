# Changelog

All notable changes to **APKUpdater TV** (`com.apkupdater.tv`) are documented in this file.

## [3.0.3-tv.3] - 2026-12-30

### Added
- **GitHub self-update tracking**: Added `GitHubApp("com.apkupdater.tv", "rootedetc", "apkupdater")` so APKUpdaterTV checks `rootedetc/apkupdater` releases for its own updates.

### Changed
- **Renamed to APKUpdaterTV**: Updated the app name, TV shell title, and search helper text in the UI. Added a link to the fork's GitHub repository on the About page and kept the upstream repository link separately.
- **Preserved existing settings**: Hardcoded the `KryptoPrefs` namespace to `"APKUpdater"` so renaming `app_name` does not reset preferences on upgrade.

## [3.0.3-tv.2] - 2026-12-30

### Upstream sync
- Merged upstream `rumboalla/apkupdater` `3.x` through `0.0.604-ci` (`69b6fcd`):
  - **New source**: Google Play (Alpha) via `gplayapi:3.5.8` (with updated Aurora Store auth User-Agent, retry/backoff for `429`/`502–504`, token validation, and failure cooldown).
  - **New GitHub & GitLab updates**: Added new GitHub app sources and GitLab release link handling.
  - **Download progress**: Added live download progress tracking (`AppInstallProgress`).
  - **New installer & logs**: Added Experimental New Installer toggle and Copy App Logs action.
  - **Toolchain & dependencies**: Upgraded to Gradle `9.4.0`, AGP `9.1.0`, Kotlin Compose plugin `2.3.10`, Compose BOM `2026.02.01`, `compileSdk`/`targetSdk` `36`, `minSdk` `23`, Coil 3 (`3.4.0`), and Koin `4.1.1`.
  - **Translations**: Synced upstream localization updates (Arabic, Czech, French, German, Hungarian, Indonesian, Japanese, Korean, Malay, Russian, Simplified/Traditional Chinese, Tamil, Turkmen, Turkish).

### Added
- **Grouped Updates UI on TV**: Displays **1 row per app** across matched sources instead of duplicate rows per source, sorted newest-first using semantic version comparison and `versionCode` tie-breaking.
- **Matched source count & picker**: Rows display a `N sources` pill when multiple sources match. Two actions per row:
  - **Update**: 1-click installs from the newest-version source.
  - **Menu**: Opens a D-pad-friendly **Choose source** dialog showing every matched source (with a **Newest** badge), plus **Skip this version** and **Cancel**.
- **TV Settings additions**: Added toggles for **Play (Alpha)** and **Use Experimental New Installer**, and a row for **Copy App Logs**.
- **Determinate download progress**: `TvUpdating` now renders download percentage and progress ring when total size is available.

### Fixed
- **Smooth whole-row D-pad scrolling (`TvRowList`)**: Replaced competing `onRowFocused` / `scrollToItem` / post-scroll snap logic with a custom row-aware `BringIntoViewSpec` via `LocalBringIntoViewSpec`. Fixes Android TV's default `PivotBringIntoViewSpec` slicing rows and jumping during scrolling, including mixed-height rows (`56dp` rows and `118dp` `TvLinkRow` items) in Settings and About.
- **1080p TV row spacing**: Tuned `TvDims` (`RowHeight = 90dp`, `RowGap = 8dp`, `Icon = 56dp`, `ScreenTop = 22dp`, `ScreenBottom = 16dp`) and header padding so **4 full rows** fit cleanly on 1920×1080 @ 320dpi without leaving a large blank band at the bottom.
- **Updates rail badge count**: Now counts unique `packageName`s on TV to match the grouped header subtitle.
- **TV shell launch focus**: Removed unused `initialFocus` / `initialRoute` parameters in `TvShell.kt` and migrated badge observation to `Badger`.
- **MainScreen**: Added missing `MaterialTheme` import and updated Koin imports for `4.1.1`.

### Known notes
- Google Play (Alpha) depends on the public `auroraoss.com/api/auth` dispenser, which may intermittently return Cloudflare `429` / `502` rate limits or errors; failures are caught gracefully and do not block other sources.

## [3.0.3-tv.1] - 2026-10-25

- Initial Android TV fork based on `rumboalla/apkupdater` tag `3.0.3`.
- Rebuilt TV surface for 10-foot D-pad navigation: permanent left rail, flat rows with whole-row viewport framing, Apps inclusion filters, Search field with D-pad escape, Settings with switches/stepper/cycle rows, and About sub-page.
- Side-by-side package ID `com.apkupdater.tv` (`versionCode` `5201`).
