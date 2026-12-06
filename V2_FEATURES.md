# FPSBooster V2

Android app version 2.0, minimum Android 7.0 (API 24), designed to remain compatible with Android 8.1 / OPPO CPH1809.

## V2 tools
- Power Saver shortcut to Android battery settings
- Balanced profile informational selection (uses Android's default performance policy)
- Pro Gamer profile: background-process cleanup request and optional Do Not Disturb Game Mode
- Free Fire / Free Fire MAX launch shortcut
- RAM usage and battery percentage/temperature dashboard
- Best-effort network reachability/ping test (may be blocked by Android or carrier)
- Draggable Red Core floating in-game panel (requires Android 'Display over other apps' permission)
- Floating panel shows battery percentage/temperature, free RAM and display refresh rate; real game FPS/CPU/GPU metrics are not exposed to normal apps
- Floating panel boost and display-settings controls
- Display/touch settings shortcut
- Screenshot and screen recording guidance through Android Quick Settings
- Existing installed-app list and safe background app management
- Display, battery, and developer settings shortcuts

## Honest platform limitations
A normal non-root Android app cannot directly set CPU/GPU clocks, unlock game FPS, alter touch sampling, change game graphics, or reliably read a game's real FPS. V2 does not claim to perform those privileged operations. Screenshot and recording are controlled by Android's system UI.

Build artifact is produced by the GitHub Actions workflow on the v2 branch.
