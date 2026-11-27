# Unscroll project instructions

## Project purpose and scope

Unscroll is an Android digital-wellbeing app intended to help students, frequent social-media users, and people managing limited mobile data notice and reduce prolonged doomscrolling. Its proposal describes monitoring per-app network-byte usage as a proxy for scrolling, then offering escalating reminders. It does not inspect content, forcibly close other apps, or send user data to a backend.

The proposal's core planned features are:

- Track mobile and Wi-Fi data usage for selected social apps (the proposal names TikTok, Instagram, and Facebook).
- Use sustained network activity to estimate a scrolling session and end it after an idle gap.
- Offer escalating notification, alarm, and break-prompt interventions.
- Show daily per-app budgets and an estimated scrolling-time meter.
- Keep monitoring and preferences on-device.

The Wi-Fi Study Zone is described as an optional extension. Do not treat proposal features as implemented until the source confirms them. The project currently contains substantial visual/sample data; distinguish that from live behavior when explaining or changing the app.

## Documentation and source of truth

- `docs/project-summary.md` is the available written summary of the proposal and project goals.
- `docs/PROJECT_STRUCTURE.md` describes a proposed future package tree and data flow. Many listed files and technologies do not exist yet; use it as planning context, not proof of implementation.
- `docs/PROJECT-PROPOSAL.pdf` is the proposal source referenced by the summary. The IDE file reader could not extract its contents during this inspection; use the written summary until the PDF can be reviewed directly.
- When documentation and current code disagree, report the discrepancy and treat current source/build configuration as authoritative for what works.

## Actual technology stack

- Kotlin Android application using Jetpack Compose and Material 3.
- Gradle Kotlin DSL; Gradle wrapper 9.6.0, Android Gradle Plugin 9.5.2, Kotlin Compose plugin 2.2.10.
- Compile/target SDK 37; current `minSdk` is 23; Java source and target compatibility 11. There is no officially established minimum Android version requirement. The team may revisit `minSdk` if technical requirements arise; the proposal draft's API 26 reference is not authoritative.
- Dependencies currently declared in `gradle/libs.versions.toml`: Compose BOM, Compose UI/Material 3, Activity Compose, AndroidX Core KTX, Lifecycle Runtime KTX, and Compose preview tooling. Check the version catalog before adding dependencies.
- UI preferences are stored with Android `SharedPreferences` in `app/src/main/java/app/unscroll/data/local/preferences/`.
- No Room database, DataStore, repository layer, ViewModels, coroutine dependency, or backend is currently present.
- Android APIs currently used include `ConnectivityManager` for live network type/Wi-Fi label, Android permission/settings APIs, `AlarmManager`, and `NotificationManager`.

The proposal's mention of NetworkStatsManager, a foreground monitoring service, Room, and DataStore is planned technology, not the current implementation.

## Existing code organization

The application ID and Kotlin package are `app.unscroll`.

- `app/src/main/java/app/unscroll/MainActivity.kt`: creates the Compose content and applies `UnscrollTheme`.
- `ui/dashboard/DashboardScreen.kt`: top-level screen/tab selection and shared `DetectionConfig` state; routes between the four screen composables without a navigation library.
- `ui/dashboard/DashboardComponents.kt`, `AppUsageUi.kt`, `WifiNetworkLabel.kt`: dashboard UI, its display model, and the live Wi-Fi connectivity/name label.
- `ui/budgets/BudgetsScreen.kt`: budget screen and its local UI components.
- `ui/alerts/AlertsScreen.kt`: alert preference controls and test-notification UI; `alerts/AlertNotificationReceiver.kt` posts and handles the test notification.
- `ui/settings/SettingsScreen.kt` and `SettingsComponents.kt`: permission status/actions and detection preference controls. Keep screen-only UI changes in this feature package.
- `domain/detection/DetectionConfig.kt`: data class and defaults for activity rate, sampling interval, and idle-gap preferences.
- `data/local/preferences/SettingsPreferences.kt`: persists `DetectionConfig`.
- `data/local/preferences/AlertPreferences.kt`: persists alert-stage switches and test-reminder time.
- `ui/theme/Color.kt`, `Theme.kt`, and `Type.kt`: app palette, Material theme, and typography.

Keep changes aligned with this small existing structure. Avoid adding a layer or framework just because it appears in the planned architecture. When live monitoring is implemented, keep sampling/session rules out of composables and introduce the smallest maintainable domain/data boundary needed.

## Current implementation status

Verify the current source again before relying on this snapshot.

- **Wi-Fi connectivity label: implemented.** `WifiNetworkLabel.kt` registers a network callback and reports Wi-Fi connectivity. It requests location permission only to read/display the Wi-Fi name. This does not provide per-app data totals or identify active scrolling.
- **Usage Access: partially implemented.** Settings checks whether Usage Access is allowed and opens Android's settings page. The project does not currently query usage/network statistics for monitored apps.
- **Network data monitoring: not implemented.** Dashboard budget and app usage values are hard-coded sample UI. There is no NetworkStatsManager data source or polling service.
- **Session detection: not implemented.** `DetectionConfig` defaults to 200 KB/min, 60-second sampling, and a 3-minute idle gap; Settings persists these values and screens display them. No detector consumes them to create live sessions.
- **Dashboard meter and budgets: presentation/sample behavior.** Usage totals, time estimates, budgets, and monitored-app statuses in the dashboard are static examples. Budget +/- controls and Study Zone switch are screen-local state and are not persisted or connected to usage.
- **Alert stages: preferences implemented, triggers not connected.** The 15/25/35-minute stage switches are saved locally. They do not trigger from scrolling because session monitoring/escalation is absent.
- **Test notification: implemented separately from session alerts.** The Alerts screen schedules a one-minute test notification with an inexact `AlarmManager.setAndAllowWhileIdle` alarm; exact-alarm access is not required. Android may delay delivery, especially under battery-saving restrictions. Notification permission is separate. The notification's snooze and dismiss actions affect this test notification only. Do not describe the test timer as a working session reminder.
- **Background monitoring: not implemented.** There is no foreground monitoring service or boot receiver.
- **Persistence: limited to preferences.** Detection and alert preferences are stored locally. There is no database of samples, sessions, trigger history, or budgets.
- **Tests: no `src/test` or `src/androidTest` source trees were found during inspection.** Do not claim automated coverage that is not present.

## UI and design guidance

- Match the existing Unscroll design: light canvas, dark navy/ink text, teal actions, muted body text, green and amber status surfaces, rounded white cards, subtle outlines/dividers, and sans-serif typography from `ui/theme/`.
- Keep the shared app header, Wi-Fi label, and bottom tab bar consistent. Make screen-specific changes in that screen's package; do not change theme tokens or shared dashboard components for a local redesign.
- Preserve the current Compose tab layout and existing interaction patterns unless the request calls for a broader change.
- The dashboard constrains its content to a maximum width of 448 dp and scrolls screen content. Keep layouts readable on smaller screens and at larger font scales; avoid fixed heights that clip content.
- Prefer concise, accessible labels and meaningful click targets. Do not add decorative controls that imply functionality the app does not implement.

## Development practices

1. Read the affected implementation and its callers before changing it. Check the manifest, dependency catalog, and existing persistence or permission helpers when relevant.
2. Keep changes scoped to the requested feature. Reuse existing preference objects and local components where that fits.
3. Do not add dependencies, permissions, services, storage systems, or features without a concrete need in the approved project scope. Android special access (including usage access, notifications, background/battery settings, and exact alarms) is distinct; explain the user-visible reason and handle denial/fallbacks.
4. Respect Android version gates and OEM variation for Settings intents, notification permission, background execution, and alarms. Never assume a settings intent opens a package-specific page unless verified.
5. Keep business rules independent of Compose where practical, but do not add unneeded architecture to the current prototype.
6. The project structure document sets a 300-line ceiling for Kotlin files. Keep new files focused and aim to keep files below that limit; split feature-local components when a file grows.
7. Be clear about whether behavior is live, persisted only, sample data, or planned. Do not promise that a feature works unless it has actually been built and verified.

## Build and verification

- Build the app with `./gradlew :app:assembleDebug` on Unix-like systems or `.gradlew.bat :app:assembleDebug` on Windows.
- After significant code changes, compile the affected app. Run automated tests only when requested or when the task requires them; there is currently no project test source tree.
- For Android permission, network, alarm, and lifecycle behavior, a successful build is not runtime verification. Test the relevant path on an emulator or device when available and report device/permission limitations.
- Do not report a successful runtime test based only on source inspection or compilation.

## Agent collaboration

- Identify whether the developer wants explanation/planning or implementation before editing.
- For implementation, state the approach for larger changes, make the authorized change, and verify it at an appropriate level.
- Resolve routine implementation details from the existing code and project notes. Ask a concise question when a material product or platform decision cannot be inferred.
- Explain significant decisions and report changed files, verification performed, limitations, and any remaining human decision in beginner-friendly language.
- Do not overwrite unrelated or user-edited files.