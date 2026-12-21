# Backlog

Personal gaming library and journal. The primary project is now a **native Android application** built with Kotlin and Jetpack Compose.

## Android build

The repository builds a debug APK automatically through GitHub Actions.

1. Open the **Actions** tab.
2. Select **Build Backlog Android APK**.
3. Open the latest successful run.
4. Under **Artifacts**, download **Backlog-debug-apk**.
5. Extract the ZIP and install `app-debug.apk` on your Android device.

The APK is currently an early development build. It contains a local game library with status tracking and personal notes. More features are being ported from the original project specification.

## Technology

- Kotlin and Jetpack Compose for the native interface.
- SQLite for on-device game records.
- No account or cloud service required for core use.
- GitHub Actions for APK builds; no Android Studio or local build setup is required for testing.

## Previous PWA implementation

The earlier HTML/CSS/JavaScript PWA is preserved on the `pwa-reference` branch. The current `main` branch is the native Android project.

## Development status

This is an early foundation, not a feature-complete release. Progress tracking, journal, gallery, maps, price history, collections, image handling, and JSON backup/restore still need to be implemented and tested. Do not rely on it as the only copy of important gaming data yet.
