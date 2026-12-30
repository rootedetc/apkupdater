# APKUpdaterTV

An Android TV fork of [APKUpdater](https://github.com/rumboalla/apkupdater) designed for a D-pad remote and a TV screen. It checks for updates and installs apps from eight sources while keeping the TV interface simple, readable, and easy to navigate.

| | |
| --- | --- |
| Package | `com.apkupdater.tv` |
| Version | `3.0.3-tv.3` (versionCode `5203`) |
| Android | Android 6.0+ (min SDK 23, target SDK 36) |
| Repository | [rootedetc/apkupdater](https://github.com/rootedetc/apkupdater) |
| License | GPL-3.0 |

## Features

- **Made for Android TV:** Left navigation rail (`Updates`, `Apps`, `Search`, `Settings`), large text, and full D-pad navigation. (On non-TV devices, the phone layout remains the default unless you turn on **Android TV UI** in Settings.)
- **Eight update sources:** APKMirror, GitHub, F-Droid (Main), F-Droid (Izzy), Aptoide, APKPure, GitLab, and Google Play (Alpha).
- **Grouped updates:** Each app appears once even when multiple sources have an update. The newest version is picked automatically, and a source count pill shows when alternatives are available.
- **Per-app actions:** Update directly, choose a different source, or skip a specific version.
- **Live download progress:** Shows progress while downloading an update.
- **App filtering:** Browse installed apps with quick filters for **System**, **Store**, and **Disabled** apps, and ignore or include any app.
- **Search:** Find and install apps across your enabled sources.
- **Scheduled checks:** Optional background checks (Daily, 3-Day, or Weekly) with a configurable hour.
- **GitHub self-updates:** Checks [`rootedetc/apkupdater`](https://github.com/rootedetc/apkupdater/releases) releases so APKUpdaterTV can update itself.
- **Root and installer options:** Supports direct installs, optional **Root Install** on rooted devices, and an **Use Experimental New Installer** toggle in Settings.

## Screenshots

| Updates | Apps |
| --- | --- |
| ![Updates screen](docs/screenshots/updates-list.png) | ![Apps screen](docs/screenshots/apps.png) |
| **Search** | **Settings** |
| ![Search screen](docs/screenshots/search.png) | ![Settings screen](docs/screenshots/settings.png) |

*Shown from an earlier TV build (`3.0.3-tv.1`); newer builds use the APKUpdaterTV name and grouped update rows.*

## Install

Download the latest APK from [Releases](https://github.com/rootedetc/apkupdater/releases) and open it on your TV, or install it over ADB:

```bash
adb connect <TV_IP>:5555
adb install -r apkupdater-tv-3.0.3-tv.3.apk
```

### Enable unknown sources

To install updates, Android TV needs permission for APKUpdaterTV to install APKs. On first run, the app opens **Install unknown apps** so you can allow it. You can also turn this on later in Android TV **Settings → Apps → Special app access → Install unknown apps**.

### Side-by-side install

APKUpdaterTV uses the package name `com.apkupdater.tv`, so it installs alongside upstream APKUpdater (`com.apkupdater` / `com.apkupdater.ci`) instead of replacing it. You can keep both installed or uninstall the one you don't need.

## First-Run Setup

1. **Updates:** Opens here by default. Press right to reach **Check for updates**, then navigate down into the list.
2. **Settings → Sources:** Turn on the sources you want to check (for example, GitHub, F-Droid, APKMirror, or Play).
3. **Settings → Scheduled checks:** Off by default. Enable it, pick an hour, and choose a frequency (**Daily**, **3-Day**, or **Weekly**).

## Updating Apps

- **One-click update:** Focus an app row and select **Update** to install the newest available version.
- **Choose a source or skip:** Open the row's menu button to pick a specific source (the newest one is labeled **Newest**) or choose **Skip this version**.
- **Updating APKUpdaterTV itself:** Because it tracks [`rootedetc/apkupdater`](https://github.com/rootedetc/apkupdater/releases), new TV releases appear in the **Updates** tab.

## Notes & Troubleshooting

- **Google Play (Alpha):** Relies on the public Aurora Store auth dispenser (`auroraoss.com/api/auth`), which can occasionally return rate limits or temporary errors. If it fails, other sources still work normally.
- **No search results:** Make sure you typed at least three characters and that the sources you expect are enabled in **Settings → Sources**.
- **Root Install:** Only works on rooted devices.
- **Diagnostics:** Use **Copy App Logs** in **Settings** if you need logs for a bug report.

## Building from Source

Requires JDK 17 and the Android SDK (platform 36, build-tools 36.0.0):

```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/com.apkupdater.tv-release.apk
```

Release signing is read from `local.properties` (`keystore.file`, `keystore.password`, `keystore.keyalias`, `keystore.keypassword`). Without it, Gradle falls back to the debug keystore.

## Upstream & Contributing

- **Upstream project:** [rumboalla/apkupdater](https://github.com/rumboalla/apkupdater) — full credit for the core updater engine, sources, and phone UI.
- **Bug reports & PRs:** Report TV-specific issues in [`rootedetc/apkupdater`](https://github.com/rootedetc/apkupdater/issues); report core updater issues upstream. Translations for the added `tv_*` strings are welcome.
- **Release history:** See [CHANGELOG.md](CHANGELOG.md).

## License

GPL-3.0. Copyright © 2016–2024 rumboalla; TV fork modifications © 2026 APKUpdaterTV contributors. See [LICENSE](LICENSE).
