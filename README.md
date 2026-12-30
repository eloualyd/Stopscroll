cd /home/madhatter/StopScroll

echo '<p align="center">
  <img src="app/src/main/res/drawable/stopscroll_logo.jpg" alt="StopScroll Logo" width="120" style="border-radius: 50%;" />
</p>

<h1 align="center">StopScroll</h1>

<p align="center">
  A native Android app that stops endless short-form video scrolling while keeping normal social features, messaging, and banking apps working smoothly.
</p>

---

## Overview

StopScroll uses the Android Accessibility Service to detect and interrupt addictive short-form video feeds directly on your device—without modifying third-party apps or relying on screen-time timers.

### Core Philosophy
- **Block the feed, keep the communication.**
- On **Instagram**, the Reels tab is blocked immediately, while DMs work normally.
- If a friend sends you a Reel in a DM, StopScroll lets you watch **that single Reel** and automatically kicks you back the moment you try to scroll to the next one.
- **Stay out of the way of banking apps.** When a listed banking app opens (e.g., **L'\''bankalik**), StopScroll automatically disables its Accessibility Service and starts a lightweight one-shot watcher that re-enables it as soon as you leave.

---

## Features & App Support

| App | Package Name | Status | Behavior |
| :--- | :--- | :--- | :--- |
| **Instagram** | `com.instagram.android` | Active | Blocks Reels tab; allows 1 DM-shared Reel, blocks scrolling to the next |
| **Facebook** | `com.facebook.katana` | Active | Toggleable in UI; event logging enabled for rule tuning |
| **Facebook Lite** | `com.facebook.lite` | Active | Toggleable in UI; RecyclerView scroll blocking + event logging |
| **TikTok** | `com.zhiliaoapp.musically` | Planned | Toggleable in UI; detection rules coming next |
| **YouTube** | `com.google.android.youtube` | Planned | Toggleable in UI; Shorts detection coming next |
| **L'\''bankalik** | `com.attijariwafabank.lbankalik` | Auto-Pause | Calls `disableSelf()` on launch; auto re-enables on exit |

- **Per-App Control UI:** Enable or disable monitoring per app via Jetpack Compose toggles (saved locally with `SharedPreferences`).
- **Live Service Status:** Displays whether the StopScroll Accessibility Service is enabled, with a direct shortcut to Android Accessibility Settings.
- **Banking Auto-Disable & Auto Re-Enable:** Launches `BankingWatcherService` (one-shot `UsageStatsManager` foreground service) right before calling `disableSelf()` so StopScroll restores itself automatically when you leave the banking app.
- **Quick Settings Tile:** One-tap ON/OFF toggle from the notification shade via `StopScrollTileService` (uses `WRITE_SECURE_SETTINGS` when granted, or opens Accessibility Settings as a fallback).

---

## Tech Stack

- **Language:** Kotlin `2.2.20`
- **UI:** Jetpack Compose (Material 3)
- **Build System:** Gradle / Android Gradle Plugin `8.13.2`
- **JDK:** OpenJDK 21
- **Minimum SDK:** Android 12 (API 31)
- **Core APIs:** `AccessibilityService` (`GLOBAL_ACTION_BACK`), `UsageStatsManager`, `TileService`, `FOREGROUND_SERVICE`, `WRITE_SECURE_SETTINGS`

---

## Project Structure

```text
StopScroll/
├── .gitignore
├── build.gradle.kts
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── drawable/
        │   │   └── stopscroll_logo.jpg
        │   └── xml/
        │       └── accessibility_service_config.xml
        └── java/com/stopscroll/
            ├── MainActivity.kt
            ├── accessibility/
            │   ├── BankingWatcherService.kt
            │   ├── ScrollAccessibilityService.kt
            │   └── StopScrollTileService.kt
            ├── blocking/
            │   └── BlockController.kt
            ├── detection/
            │   └── AppDetector.kt
            └── ui/
                ├── HomeScreen.kt
                └── SettingsScreen.kt


```
How to Install
Option 1: Install APK directly on your phone
Download the latest app-debug.apk from the Releases page (or copy it from app/build/outputs/apk/debug/app-debug.apk after building).

Open the APK file on your Android 12+ phone.

If prompted, allow Install unknown apps for your file manager or browser.

Tap Install, then open StopScroll.

Option 2: Build from source & install via ADB
Prerequisites

JDK 21

Android SDK (Platform & Build-Tools) and adb

An Android phone running Android 12 (API 31)+ with USB Debugging enabled

Steps

Clone the repository:

Bash
```
git clone [https://github.com/eloualyd/Stopscroll.git](https://github.com/eloualyd/Stopscroll.git)
cd Stopscroll
```
Connect your phone via USB and verify it is detected:

Bash
```
adb devices
```
Build and install the debug APK:

Bash
```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Grant permissions for automatic banking pause/resume and one-tap Quick Settings toggle (required for auto re-enable):

Bash
```
adb shell pm grant com.stopscroll android.permission.WRITE_SECURE_SETTINGS
adb shell appops set com.stopscroll GET_USAGE_STATS allow
```
Launch StopScroll and enable the Accessibility Service:

Bash
```
adb shell am start -n com.stopscroll/.MainActivity
```
Open StopScroll and tap Enable (or go to Settings → Accessibility → StopScroll), toggle it On, and choose which social apps to monitor.
