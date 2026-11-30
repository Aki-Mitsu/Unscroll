<div align="center">
  <br>
  <img src="assets/images/unscroll-logo.svg" alt="Unscroll hourglass logo" width="150" />
  <h1>Unscroll</h1>
  <p><strong>Notice your scrolling patterns. Set data limits. Take breaks with intention.</strong></p>

  <p>
    <img alt="Android" src="https://img.shields.io/badge/Android-6.0%2B-34A853?logo=android&logoColor=white" />
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white" />
    <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack-Compose-4285F4?logo=jetpackcompose&logoColor=white" />
    <img alt="Material 3" src="https://img.shields.io/badge/Material-3-6750A4" />
  </p>

  <p>
    <a href="#features">Features</a> •
    <a href="#tech-stack">Tech Stack</a> •
    <a href="#quick-start">Quick Start</a> •
    <a href="#permissions">Permissions</a> •
    <a href="#project-structure">Structure</a> •
    <a href="#testing">Testing</a>
  </p>
</div>

---

Unscroll is an Android digital-wellbeing app built with Kotlin and Jetpack Compose. It tracks network use by selected social apps as a **rough signal of scrolling activity**, then helps you set limits and take breaks. It does not read posts, videos, or messages, and it does not block or close other apps.

## Contents

- [Features](#features)
- [How usage estimates work](#how-usage-estimates-work)
- [Tech Stack](#tech-stack)
- [Quick Start](#quick-start)
- [Permissions](#permissions)
- [Run the App](#run-the-app)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Troubleshooting](#troubleshooting)
- [Privacy and Limitations](#privacy-and-limitations)

## Features

- View today's mobile-data and Wi-Fi usage for enabled TikTok, Instagram, and Facebook apps.
- See a circular intervention timer and session status on Home.
- Set daily per-app budgets for cellular and Wi-Fi usage, plus a combined Wi-Fi limit.
- Configure monitoring activity threshold, sampling interval, and idle-gap settings.
- Run monitoring as a user-started foreground service while it is enabled.
- Choose escalating session interventions: a gentle reminder, friction alarm, and full break.
- Send test intervention notifications from Settings.
- Keep budgets, alert choices, monitoring preferences, and app selections on the device.

## How usage estimates work

Unscroll uses Android's usage and network statistics APIs to estimate each selected app's data use. It splits readings into mobile and Wi-Fi totals and compares activity between samples to estimate a scrolling session.

Network traffic is only a proxy for scrolling. It can overestimate or underestimate screen time: media playback, background downloads, and app updates also use data. Android controls the available statistics, and readings can be delayed or differ from the device's Data usage screen or carrier totals.

## Tech Stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Android build | Gradle Kotlin DSL, Android Gradle Plugin |
| Local preferences | Android SharedPreferences |
| Usage data | Android NetworkStatsManager and Usage Stats APIs |
| Background work | Android foreground service |
| Minimum Android version | Android 6.0 (API 23) |

## Quick Start

~~~bash
git clone https://github.com/shirokase/Unscroll.git
cd Unscroll
~~~

Open the project in Android Studio, let Gradle sync, connect an Android device or start an emulator, then run the **app** configuration.

To build a debug APK from a terminal:

**macOS / Linux**

~~~bash
./gradlew :app:assembleDebug
~~~

**Windows PowerShell**

~~~powershell
.\gradlew.bat :app:assembleDebug
~~~

The APK is written to app/build/outputs/apk/debug/app-debug.apk.

## Requirements

- Android Studio with Android SDK Platform 37 installed.
- Java 25 for the Gradle daemon (the project configures this toolchain).
- An Android phone or emulator running Android 6.0 (API 23) or newer.

Actual monitoring and notification behavior can vary by Android version and device manufacturer.

## Permissions

Monitoring needs **Usage Access**, a special permission that you grant from Android Settings:

1. Open Unscroll's **Settings** tab and choose the Usage Access option.
2. Find **Unscroll** in Android's Usage Access list and allow access.
3. Return to Unscroll and enable monitoring.

Depending on Android version and device settings, Unscroll may also request notification permission for reminders and location permission to display the connected Wi-Fi network name. You can deny optional permissions; Android may then hide the associated label or notification feature.

## Run the App

You can also install the debug build from the project root:

~~~bash
./gradlew :app:installDebug
~~~

On Windows, run:

~~~powershell
.\gradlew.bat :app:installDebug
~~~

Monitoring runs only after you enable it in the app. Android may pause or stop background work due to system settings, battery controls, or manufacturer-specific restrictions. Keep the app's notification channels enabled if you want to receive intervention alerts.

## Testing

Run the local unit tests:

**macOS / Linux**

~~~bash
./gradlew :app:testDebugUnitTest
~~~

**Windows PowerShell**

~~~powershell
.\gradlew.bat :app:testDebugUnitTest
~~~

The current unit tests cover monitored-app preferences, intervention stages, and parts of the network activity detection logic. Real network-stat readings and reminder delivery should also be checked on a physical device; a successful build or unit test does not verify Android's device-specific permission and background behavior.

## Project Structure

The app is organized by feature, with monitoring and detection logic kept separate from Compose screens.

~~~text
app/src/main/
├── AndroidManifest.xml
├── java/app/unscroll/
│   ├── MainActivity.kt
│   ├── alerts/                 # Notification and budget alert helpers
│   ├── data/
│   │   ├── local/preferences/  # On-device app settings and budgets
│   │   └── network/            # Network statistics and foreground app lookup
│   ├── domain/
│   │   ├── budgets/            # Budget configuration
│   │   └── detection/          # Network activity and session detection
│   ├── monitoring/             # Foreground monitoring service and diagnostics
│   └── ui/
│       ├── alerts/             # Alert settings and break screens
│       ├── budgets/            # Budget dashboard and editing
│       ├── dashboard/          # Home dashboard and app navigation
│       ├── onboarding/         # Usage Access onboarding
│       ├── settings/           # Monitoring and permission settings
│       └── theme/              # Compose theme
└── res/                        # Android resources and launcher icon
~~~

## Troubleshooting

| Issue | What to check |
| --- | --- |
| Usage values are unavailable | Allow Usage Access for Unscroll, enable at least one monitored app, then refresh the dashboard. |
| An app is missing from the list | Install a supported app variant and make sure that app is enabled in Unscroll's monitored-app settings. |
| A reminder does not appear | Allow notifications and check Android's notification settings for Unscroll and its intervention channels. Android may delay background notifications. |
| Monitoring stops in the background | Check the monitoring status in Unscroll and your device's battery/background activity settings. Some manufacturers add extra restrictions. |
| Unscroll and Android Data usage show different totals | Android may report on a different schedule or use different time boundaries. Network totals are estimates supplied by the operating system. |

## Privacy and Limitations

- Usage and preference data are stored locally by the app. Unscroll has no account sign-in or backend service.
- Usage Access lets Unscroll query app-usage and network statistics. You can revoke it in Android Settings.
- The app uses network activity as an estimate; it does not inspect content or know whether a person is viewing negative content.
- Unscroll can send reminders, but cannot force other apps to close or prevent them from being opened.
- Android controls background execution and statistics access, so behavior may vary across phones and software versions.
