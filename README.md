# Nikhil Game Booster V2

A REDMAGIC-inspired gaming dashboard concept branded for Nikhil Game Booster V2, based on the existing FPSBooster Android project.

## Current functions
- Installed-app/game list
- Boost Now requests Android background-process cleanup for eligible apps
- Game Mode uses Android Do Not Disturb after user permission
- RAM availability display
- Shortcuts to Display, Battery Saver and Developer Options

## V2 dashboard sections
- Game Space Center feature overview
- GPU tuning / Energy Cube overview
- Display, split-view, X Gravity controller and shoulder-trigger overview
- Updated Nikhil V2 name, dashboard styling and launcher icon

## Compatibility and honest limitations
- Minimum Android: 7.0 (API 24); OPPO CPH1809 / Android 8.1 meets the minimum SDK
- Build uses JDK 17, Android SDK 34 and Gradle 8.7
- This is a non-root Android app. The new Game Space / GPU / X Gravity / trigger items are currently UI roadmap/overview sections, not device-level implementations. REDMAGIC-only hardware features, GPU clock changes, game FPS unlocking, system-wide touch remapping and external display modes require OEM/system support or privileged APIs that a normal app cannot grant itself.
- Boost requests do not guarantee improved FPS; Android or the OEM may ignore process cleanup. No game files are modified.

## Build APK from phone
1. Open this repository on GitHub.
2. Go to **Actions** and select **Build Nikhil Game Booster V2 APK**.
3. Open the latest successful run and download the `Nikhil-Game-Booster-V2-debug-apk` artifact.
4. Extract the ZIP and install `app-debug.apk`. Android may ask you to allow your file manager/browser to install this APK.

The workflow runs on pushes to the `nikhil-game-booster-v2` branch and can also be started manually.

## Permissions
- `KILL_BACKGROUND_PROCESSES`: request background process cleanup
- `ACCESS_NOTIFICATION_POLICY`: user-granted DND access for Game Mode
- `QUERY_ALL_PACKAGES`: list installed apps for personal/sideload use; review before Play Store publishing

## Project
Native Kotlin Android app. Package ID remains `com.boosterapp.fps` to preserve the existing app identity; the visible app name and launcher mark are updated for V2.
