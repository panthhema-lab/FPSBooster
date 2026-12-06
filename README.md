# FPS Booster v1.2 (Android Game Assistant)

## Features
- Installed-app list; apps categorized as games when Android reports the game category
- **Boost Now** sends background-process cleanup requests for eligible apps and skips protected/system packages
- **Game Mode** uses Android Do Not Disturb priority mode after the user grants DND access
- RAM availability display
- Shortcuts to Display, Battery Saver and Developer Options

## Compatibility
- Minimum Android: 7.0 (API 24)
- Tested build target: Android 8.1 (OPPO CPH1809) is supported by the minimum SDK
- Build uses JDK 17, Android SDK 34 and Gradle 8.7

## Important performance note
This is a system-settings and background-process assistant, not a guaranteed FPS unlocker. A normal non-root Android app cannot directly set GPU clocks, CPU governor, game-internal FPS, or bypass a game's frame-rate limits. Android/OEM may ignore process cleanup requests, and reclaimed RAM is not guaranteed to improve FPS. No game files are modified.

## Get the APK without a PC
GitHub Actions builds a debug APK whenever code is pushed to `main`.

1. Open the repository: https://github.com/panthhema-lab/FPSBooster
2. Tap **Actions** → **Build APK** and open the latest successful run.
3. Under **Artifacts**, download `FPSBooster-v1.2-debug-apk`.
4. Extract the ZIP and install `app-debug.apk` on your Android phone.
5. If Android asks, allow your browser/file manager to install unknown apps for this install.

You can also open **Actions → Build APK → Run workflow** to start a build manually.

## Permissions
- `KILL_BACKGROUND_PROCESSES`: Android permission for requesting background-process cleanup
- `ACCESS_NOTIFICATION_POLICY`: user-granted DND access for Game Mode
- `QUERY_ALL_PACKAGES`: used to list installed apps for personal/sideload use; Google Play restricts this permission, so review it before Play Store publishing

## Build locally
1. Open the repository in Android Studio.
2. Sync Gradle.
3. Connect an Android device or start an emulator.
4. Run the `app` configuration.

## Project structure
```
FPSBooster/
├── .github/workflows/build-apk.yml
├── app/
│   └── src/main/
│       ├── java/com/boosterapp/fps/
│       │   ├── MainActivity.kt
│       │   ├── BoosterUtils.kt
│       │   ├── AppInfo.kt
│       │   └── AppListAdapter.kt
│       ├── res/layout/
│       ├── res/values/
│       └── AndroidManifest.xml
├── build.gradle.kts
└── settings.gradle.kts
```
