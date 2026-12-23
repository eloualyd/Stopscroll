<p align="center">
  <img src="app/src/main/res/drawable/stopscroll_logo.jpg" alt="StopScroll Logo" width="120" style="border-radius: 50%;" />
</p>

<h1 align="center">StopScroll</h1>

<p align="center">
  A native Android app that stops endless short-form video scrolling while keeping normal social features and messaging accessible.
</p>

---

## Overview

StopScroll uses the Android Accessibility Service to detect and interrupt addictive short-form video feeds directly on your device—without modifying third-party apps or relying on screen-time timers.

### Core Philosophy
- **Block the feed, keep the communication.**
- On **Instagram**, the Reels tab is blocked immediately, while DMs work normally.
- If a friend sends you a Reel in a DM, StopScroll lets you watch **that single Reel** and automatically kicks you back the moment you try to scroll to the next one.

---

## Features & App Support

| App | Package Name | Status | Behavior |
| :--- | :--- | :--- | :--- |
| **Instagram** | `com.instagram.android` | Active | Blocks Reels tab; allows 1 DM-shared Reel, blocks scrolling to the next |
| **Facebook** | `com.facebook.katana` | Planned | Toggleable in UI; event logging enabled for rule tuning |
| **Facebook Lite** | `com.facebook.lite` | Planned | Toggleable in UI; event logging enabled for rule tuning |
| **TikTok** | `com.zhiliaoapp.musically` | Planned | Toggleable in UI; detection rules coming next |
| **YouTube** | `com.google.android.youtube` | Planned | Toggleable in UI; Shorts detection coming next |

- **Per-App Control UI:** Enable or disable monitoring per app via Jetpack Compose toggles (saved locally with `SharedPreferences`).
- **Live Service Status:** Displays whether the StopScroll Accessibility Service is enabled, with a direct shortcut to Android Accessibility Settings.

---

## Tech Stack

- **Language:** Kotlin `2.2.20`
- **UI:** Jetpack Compose (Material 3)
- **Build System:** Gradle / Android Gradle Plugin `8.13.2`
- **JDK:** OpenJDK 21
- **Minimum SDK:** Android 12 (API 31)
- **Core API:** Android `AccessibilityService` (`GLOBAL_ACTION_BACK`)

---

## Project Structure

```text
StopScroll/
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
            │   └── ScrollAccessibilityService.kt
            ├── blocking/
            │   └── BlockController.kt
            ├── detection/
            │   └── AppDetector.kt
            └── ui/
                ├── HomeScreen.kt
                └── SettingsScreen.kt
