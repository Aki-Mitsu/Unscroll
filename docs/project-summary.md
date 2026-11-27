# Unscroll — Project Proposal Summary

> **Source:** `PROJECT-PROPOSAL.pdf` (9 pages)
> **Course:** CS 312 – Mobile Computing | CS-3102 | 1st Semester AY 2026-2027
> **Institution:** Batangas State University – Alangilan Campus, College of Informatics and Computing Sciences
> **Date:** 02/11/2026 | **Group:** 10

---

## 1. Project Overview

**Project Title:** Unscroll: An Anti-Doomscrolling App Using Network Data Usage Monitoring on Android

Unscroll is a standalone Android application that detects doomscrolling behavior by monitoring per-app network data usage in real time. It uses a foreground service to sample bytes transmitted and received by selected social media apps every 30–60 seconds. When sustained data activity indicates continuous scrolling, the app delivers escalating interventions — from a gentle reminder, to an alarm, to a full-screen "take a break" message. A dashboard displays daily mobile and Wi-Fi budgets per app and a "doom scroll meter" that translates data consumed into estimated scrolling time.

The system is entirely on-device with no backend server; no user data leaves the phone.

*(PDF Pages 1, 6)*

---

## 2. Problem Statement

Doomscrolling is the habit of endlessly scrolling through social media feeds, often long after the user meant to stop. Infinite feeds and autoplay videos are designed to remove natural stopping points, causing users to lose track of time and often feel anxious, tired, or unproductive afterward. This is especially common among students and cuts into study time and sleep.

**Key gaps the project addresses:**

- Most screen-time tools only show total minutes **after the fact** and do not detect a doomscrolling session **while it is happening**.
- Every scroll, video, and refresh generates network traffic, yet users have no visible link between their scrolling and the data it consumes.
- The project uses that network activity signal to detect prolonged scrolling and interrupt it early.

*(PDF Page 1)*

---

## 3. Project Objectives

### General Objective

To develop an Android application that detects doomscrolling behavior by monitoring per-app network data usage and interrupts it with timely reminders and alarms.

### Specific Objectives

1. Measure mobile data and Wi-Fi consumed by selected social media apps using Android's network statistics API.
2. Allow users to set a daily data budget per app.
3. Detect a possible doomscrolling session when an app's data usage stays continuously active for a set duration (e.g., 15–20 minutes).
4. Deliver escalating interventions: a gentle reminder first, then an alarm, then a "take a break" message if the user keeps scrolling.
5. Display a "doom scroll meter" that converts data consumed into an estimated scrolling time.

*(PDF Page 2)*

---

## 4. Target Users

| User Group | Description |
|---|---|
| **Students** | Want to reduce distraction and protect study and sleep time. |
| **Frequent social media users** | Want to break the habit of mindless scrolling. |
| **Users on limited mobile data plans** | Want to avoid overspending on data. |
| **Researchers and educators** | Interested in digital wellbeing and social media usage patterns. |

*(PDF Page 3)*

---

## 5. Scope and Limitations

### Scope

- Android devices only. No minimum Android version has been officially established. The app currently configures `minSdk = 23`; the team may revisit this if technical requirements arise. The proposal draft's API 26 reference is not an approved minimum.
- Monitors a selected list of social media apps (TikTok, Facebook, Instagram) installed on the device.
- Tracks mobile data and Wi-Fi separately, with daily budgets and session-based alerts.
- Delivers interventions through notifications, alarms, and a break reminder screen.

### Limitations

- Data usage is a **proxy** for scrolling, not a direct measure. Video apps use far more data than text feeds, so time estimates are approximate.
- The app detects how long and how continuously someone scrolls, **not what content they view** — it cannot tell whether the content is actually negative.
- It **cannot forcibly close or block** other apps. It can only remind and alert the user.
- Requires the user to **manually grant** the Usage Access permission in Android settings.
- Only measures usage on the device it is installed on.
- System statistics may be slightly delayed or differ from carrier-reported usage.
- **iOS is not supported** because it does not expose per-app network usage to third-party apps.

*(PDF Page 2)*

---

## 6. Functional Requirements

| ID | Requirement | Measurable Target | Technology |
|---|---|---|---|
| **R1** | Read per-app bytes received (rx) and transmitted (tx) for each monitored social media app, with mobile data and Wi-Fi tracked separately. | Counters polled every 60 s (30 s while a session is active); totals within ±10% of Android Settings > Data usage for the same app and period. | Android `NetworkStatsManager` (`queryDetailsForUid`) with `TYPE_MOBILE` and `TYPE_WIFI`. |
| **R2** | Detect the active network type (cellular or Wi-Fi) so the correct budget and rules are applied. | Network type change recognized within 5 s; 100% correct classification across 10 Wi-Fi/mobile switch tests. | `ConnectivityManager` `NetworkCallback` with `NetworkCapabilities`. |
| **R3** | Recognize a doomscrolling session from sustained data activity and end it after an idle gap. | Session starts when traffic ≥ 200 KB/min continuously; ends after a 3-minute idle gap; alert fires within 60 s of the 15-minute mark; at least 85% detection accuracy on scripted test sessions. | Session-detection logic over polled rx/tx samples (custom-built). |
| **R4** | Deliver escalating interventions in real time while monitoring continues in the background. | Reminder at 15 min, alarm at 25 min, break screen at 35 min of continuous scrolling, each shown within 5 s of the threshold; monitoring service stays alive for 8 hours; battery overhead ≤ 5% per day. | Foreground Service, `NotificationManager`, `AlarmManager`. |

*(PDF Pages 3–4)*

---

## 7. Non-Functional Requirements

| Category | Requirement |
|---|---|
| **Accuracy** | Per-app usage totals within ±10% of Android Settings for each app and network type. |
| **Detection Accuracy** | At least 85% precision and recall on scripted test sessions. |
| **Timeliness** | Interventions appear within 60 s of the 15-minute detection mark and within 5 s of the 25- and 35-minute marks. |
| **Reliability** | Monitoring service stays alive for a full 8-hour period without crashes or kills. |
| **Battery Efficiency** | Battery use ≤ 5% per day from the monitoring service. |
| **Privacy / Security** | All data stays on-device. Only byte counts are read, never packet contents or messages. No backend server. Permission is user-granted and revocable. |
| **Platform** | Android only. No minimum Android version has been officially established; current project configuration is `minSdk = 23`, subject to review if technical requirements arise. The proposal draft's API 26 reference is not an approved requirement. |

*(PDF Pages 4–5, 7)*

---

## 8. Proposed Features

### 8.1 Network Data Monitoring
- Reads per-app rx/tx bytes via `NetworkStatsManager.queryDetailsForUid()`.
- Polls every 30–60 seconds inside a foreground service.
- Subtracts the previous reading to compute KB per minute.
- Tracks mobile data and Wi-Fi separately.

### 8.2 Session Detection Engine
- Marks a minute as "active" if usage ≥ 200 KB/min.
- A run of active minutes becomes a scrolling session.
- A 3-minute idle gap ends the session.
- Thresholds (activity rate, sampling interval, idle gap) are adjustable.

### 8.3 Escalating Interventions
| Stage | Trigger | Intervention |
|---|---|---|
| Gentle reminder | 15 min of continuous scrolling | Silent notification banner |
| Focus alarm | 25 min | Haptic chime via `AlarmManager` |
| Take a break | 35 min | Full-screen pause prompt |

- User can snooze or dismiss each intervention.
- User can mark an alert as a false alarm.

### 8.4 Daily Data Budgets
- Users set a per-app daily data budget (mobile and Wi-Fi).
- Cellular data tracked separately since it is limited and costly, with an estimated cost per MB based on the user's plan.
- Budget exceeded triggers additional alerts.

### 8.5 Doom Scroll Meter
- Converts data consumed into an estimated scrolling time.
- Displayed on the dashboard home screen.

### 8.6 Wi-Fi "Study Zone" (Optional Extension)
- Stricter limits on certain Wi-Fi networks (e.g., school or library Wi-Fi).
- Per-network limits in minutes or MB.
- *Not specified as a core feature; labeled as optional.*

### 8.7 Network Type Awareness
- `ConnectivityManager` `NetworkCallback` detects Wi-Fi vs. cellular.
- Reports SSID of connected Wi-Fi network.
- Applies different budgets and rules per network type.

### 8.8 Dashboard & Settings
- Dashboard: daily mobile and Wi-Fi budgets per app, doom scroll meter, monitored apps list.
- Settings: adjustable detection thresholds, permission management (Usage Access, notifications, battery optimization, background usage).

*(PDF Pages 1–3, 6)*

---

## 9. Technical Requirements

### Technology Stack

| Layer | Technology | Reused / Custom |
|---|---|---|
| **Presentation / UI** | Kotlin with Jetpack Compose (Material 3) | Reused |
| **Network monitoring** | Android `NetworkStatsManager` and `ConnectivityManager` | Reused |
| **Detection and intervention logic** | Kotlin Foreground Service, Coroutines, `NotificationManager`, `AlarmManager` | Custom-built (on reused Android components) |
| **Local data storage** | Room (SQLite) and DataStore | Reused |

### Platform Requirements
- **Current configured minimum:** `minSdk = 23`. No minimum Android version has been officially established; the team may revisit the configuration if technical requirements arise.
- The proposal draft lists API 26 (Android 8.0), but that reference is not an approved minimum requirement.
- **`NetworkStatsManager`** is available from API 23.
- **Development:** Android Studio, Kotlin, iterative build, tested on real device and emulator.

### Required Permissions
- `PACKAGE_USAGE_STATS` (Usage Access — manually granted by user)
- `POST_NOTIFICATIONS` (runtime permission on Android 13+)
- Foreground service permission (with correct service type for newer Android versions)

### Architecture
- **On-device, single-tier** — no backend server.
- **Layers:** (1) Presentation → (2) Domain/Detection → (3) Data/Network → (4) Android system services.
- The app is a client of the phone's own system services; it never sends traffic of its own.

*(PDF Pages 6–7)*

---

## 10. Potential Challenges and Missing Information

### Known Risks (from proposal)

| Risk | Mitigation |
|---|---|
| **Background service killed by OEMs** | Persistent foreground notification; guide user to disable battery optimization; restart service on boot via `BootReceiver`. |
| **Delayed/bucketed network statistics** | Poll with differencing; keep thresholds in minutes rather than seconds; tune during testing. |
| **False positives** (downloads, uploads, background sync) | Require sustained, steady traffic over the whole session; per-app thresholds; user option to snooze or mark as false alarm. |
| **User does not grant permissions** | Clear onboarding explanation; fallback screen explaining what is disabled. |
| **Platform restrictions on newer Android** (foreground service types, notification permission) | Declare correct service type; request `POST_NOTIFICATIONS` at runtime; test on at least two Android versions. |
| **Schedule slippage** | Build core features first (R1, R3, R4); keep Wi-Fi "study zone" optional. |

### Missing or Unclear Information

- **Specific daily budget defaults** are not defined in the proposal (e.g., what the default MB budget per app should be).
- **Cost-per-MB estimation** is mentioned for cellular data plans but no implementation detail is provided on how the user inputs their plan pricing.
- **Doom scroll meter formula** — the proposal states it converts data consumed into estimated scrolling time but does not specify the conversion formula or methodology.
- **Monitored apps list** — only TikTok, Facebook, and Instagram are named. It is not explicitly stated whether users can add or remove apps from this list.
- **Data retention policy** — no mention of how long usage samples, sessions, and budget data are stored in Room before cleanup.
- **Accessibility considerations** are not discussed.
- **Localization / multi-language support** is not mentioned.
- **The architecture diagram** (embedded as a 1920×1110 image on Page 6) could not be fully transcribed as it is a raster image; its content is described textually in the "Architecture and Topology" section of the proposal.

---

## Team Composition

| # | Member | Role |
|---|---|---|
| 1 | Aguila, Al John M. | UI/UX Developer (screens, dashboard, doom scroll meter) |
| 2 | Casanova, Mickhael D. | Alerts and Integration Developer (notifications, alarms, testing) |
| 3 | Torririt, Shawn Janxent | Lead Developer (network monitoring, detection engine) |

---

## Work Plan

| Period | Owner | Task |
|---|---|---|
| Week 1 | All | Finalize requirements, set up project and repository, prototype Usage Access permission flow. |
| Weeks 1–2 | Torririt | Network-stats module, checked against Android Settings. |
| Weeks 1–2 | Aguila | UI screens. |
| Weeks 2–3 | Torririt, Casanova | Foreground service, session detection, database. |
| Week 3 | Casanova, Aguila | Notifications and alarms, joined to UI. |
| Week 4 | All | Testing, threshold tuning, bug fixes, documentation, final demo, submission. |

*(PDF Page 8)*

---

## References (from proposal)

- Android Developers — ConnectivityManager API reference
- Android Developers — Foreground services overview
- Android Developers — Jetpack Compose
- Android Developers — NetworkStatsManager API reference
- Android Developers — Notifications overview
- Android Developers — Save data in a local database using Room
- Android Developers — TrafficStats API reference
- Sharma, B., Lee, S. S., & Johnson, B. K. (2022). *The dark at the end of the tunnel: Doomscrolling on social media newsfeeds.* Technology, Mind, and Behavior, 3(1). https://doi.org/10.1037/tmb0000059

*(PDF Page 8)*
