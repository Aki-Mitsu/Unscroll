# Unscroll: Project Structure

Package: `app.unscroll`
Stack: Kotlin, Jetpack Compose (Material 3), NetworkStatsManager, ConnectivityManager, Foreground Service, AlarmManager, Room, DataStore

This document is the single reference for where code lives. If a file doesn't have an obvious home here, add it to the closest folder and update this document.

---

## 1. Folder tree

```
app/unscroll/
  MainActivity.kt
  UnscrollApp.kt                      (Application class, creates notification channels)

  navigation/
    AppNavGraph.kt
    Destinations.kt

  ui/                                  PRESENTATION (Aguila)
    dashboard/
      DashboardScreen.kt
      DashboardComponents.kt
      DashboardViewModel.kt
      DashboardUiState.kt
      AppUsageUi.kt                    (your current AppUsage, renamed)
      AppUsageMapper.kt
    meter/
      DoomscrollMeter.kt               (the meter composable)
      MeterCalculator.kt               (bytes -> estimated scrolling time)
    budgets/
      BudgetsScreen.kt
      BudgetsViewModel.kt
    alerts/
      AlertsScreen.kt                  (alert history, snooze, false-alarm marking)
      AlertsViewModel.kt
    settings/
      SettingsScreen.kt
      SettingsViewModel.kt
    onboarding/
      PermissionScreen.kt              (Usage Access, notifications, battery optimization)
      PermissionViewModel.kt
    breakscreen/
      BreakActivity.kt                 (full-screen "take a break" at 35 min)
      BreakScreen.kt
    theme/
      Color.kt                         (Teal moves here)
      Theme.kt
      Type.kt

  domain/                              DETECTION LOGIC (Torririt)
    model/
      AppUsage.kt                      (raw bytes and ms, no Compose)
      UsageSample.kt                   (rx/tx at a timestamp)
      ScrollSession.kt
      Budget.kt
      NetworkType.kt                   (MOBILE, WIFI, NONE)
      AlertLevel.kt                    (REMINDER, ALARM, BREAK)
    detection/
      SessionDetector.kt               (planned: session detection from usage samples)
      DetectionConfig.kt               (implemented: persisted activity threshold, sample interval, idle gap)
    budget/
      BudgetChecker.kt
    escalation/
      EscalationPolicy.kt              (15/25/35 min -> AlertLevel)

  data/                                DATA / NETWORK (Torririt)
    network/
      NetworkStatsDataSource.kt        (NetworkStatsManager.queryDetailsForUid)
      ConnectivityMonitor.kt           (NetworkCallback: Wi-Fi vs cellular)
      MonitoredApps.kt                 (TikTok, Facebook, Instagram package names)
      UidResolver.kt                   (package name -> UID)
    local/
      AppDatabase.kt
      dao/
        UsageSampleDao.kt
        SessionDao.kt
        BudgetDao.kt
      entity/
        UsageSampleEntity.kt
        SessionEntity.kt
        BudgetEntity.kt
      mapper/
        EntityMappers.kt
      preferences/
        SettingsPreferences.kt         (implemented: locally persisted DetectionConfig using SharedPreferences)
    repository/
      UsageRepository.kt
      SessionRepository.kt
      BudgetRepository.kt
      SettingsRepository.kt

  service/                             BACKGROUND MONITORING (Torririt + Casanova)
    MonitoringService.kt               (foreground service, polls every 30-60 s)
    MonitoringNotification.kt          (the persistent foreground notification)
    BootReceiver.kt                    (restart service after reboot)
    ServiceController.kt               (start/stop helpers)

  alerts/                              INTERVENTIONS (Casanova)
    AlertDispatcher.kt                 (picks notification, alarm or break screen)
    NotificationHelper.kt              (channels + reminder notification)
    AlarmScheduler.kt                  (AlarmManager)
    AlarmReceiver.kt
    SnoozeReceiver.kt                  (snooze / dismiss actions)

  util/
    Formatters.kt                      (formatBytes, formatDuration)
    PermissionUtils.kt                 (check Usage Access, POST_NOTIFICATIONS)
    TimeUtils.kt
```

---

## 2. Layers and ownership

| Folder | Layer | Owner | Responsibility |
|---|---|---|---|
| `ui/` | Presentation | Aguila | Compose screens, ViewModels, UI state, theme |
| `domain/` | Detection logic | Torririt | Pure Kotlin models and rules (sessions, budgets, escalation) |
| `data/` | Data / Network | Torririt | NetworkStatsManager, ConnectivityManager, Room, DataStore, repositories |
| `service/` | Background monitoring | Torririt + Casanova | Foreground service, boot restart |
| `alerts/` | Interventions | Casanova | Notifications, alarms, snooze actions |
| `navigation/` | Navigation | Aguila | NavGraph and destinations |
| `util/` | Shared helpers | Anyone | Formatters, permission checks, time helpers |

---

## 3. Data flow

```
NetworkStatsDataSource + ConnectivityMonitor
        -> MonitoringService (polls and differences into KB/min)
        -> SessionDetector -> EscalationPolicy
        -> AlertDispatcher -> notification / alarm / BreakActivity
        -> repositories -> Room -> ViewModels -> screens
```

1. A monitored app uses data; Android counts bytes per app UID.
2. `ConnectivityMonitor` reports the active network type (mobile or Wi-Fi).
3. Every 30-60 s `MonitoringService` reads `NetworkStatsDataSource`, subtracts the previous reading, and gets KB per minute.
4. `SessionDetector` marks a minute active at 200 KB/min or more. A run of active minutes becomes a session; a 3-minute idle gap ends it.
5. Samples, sessions and budgets are saved through repositories into Room. Screens read them through ViewModels.
6. `EscalationPolicy` maps session length to an `AlertLevel` (15 min reminder, 25 min alarm, 35 min break screen). `AlertDispatcher` delivers it.

---

## 4. Architecture rules

1. **`domain/` is pure Kotlin.** No Android or Compose imports. This keeps `SessionDetector` and `EscalationPolicy` unit-testable with fake byte samples.
2. **`ui/` may import `domain/`. `domain/` and `data/` never import `ui/` or Compose.**
3. **Screens never touch `NetworkStatsManager`, Room, or `AlarmManager` directly.** The path is Screen -> ViewModel -> Repository -> Data source.
4. **Detection tuning values live in `DetectionConfig.kt`** (activity threshold, sampling interval, idle gap). The first three are editable and persisted by `SettingsPreferences.kt`; alert-stage thresholds remain 15/25/35 minutes.
5. **`MonitoringService` stays thin.** It polls and calls the detector. Detection logic belongs in `domain/`.
6. **One model for storage and logic, another for display.** `domain/model/AppUsage.kt` holds raw numbers (bytes, milliseconds). `ui/dashboard/AppUsageUi.kt` holds formatted strings and the tint color. `AppUsageMapper.kt` converts between them.
7. **Compose `Color` and theme values live only in `ui/theme/`.**

---

## 5. File size and naming conventions

**Size**
- No `.kt` file may exceed **300 lines** (target 150-250).
- Functions over ~40 lines should be split.
- When a screen grows, add files in the same folder (for example `UsageCard.kt`, `UsageList.kt`) instead of making one file longer.

**Naming**
- Files: PascalCase, named after the main class or composable inside.
- Suffixes: `Screen`, `ViewModel`, `UiState`, `Mapper`, `Repository`, `Dao`, `Entity`, `Receiver`, `Service`, `Helper`, `Config`.
- Folders: lowercase, no spaces, grouped by feature first (inside `ui/`), then by layer.
- Package declarations must match folders (for example `app.unscroll.ui.dashboard`).

---

## 6. Where does new code go?

| If you are adding... | Put it in |
|---|---|
| A new screen | `ui/<feature>/` with `Screen`, `ViewModel`, `UiState` files |
| A detection rule or threshold | `domain/detection/` (thresholds in `DetectionConfig.kt`) |
| A new alert type or level | `domain/model/AlertLevel.kt` + `domain/escalation/` + `alerts/` |
| A new table | `data/local/entity/` + `dao/` + repository |
| A new setting | `data/local/preferences/SettingsDataStore.kt` + `SettingsRepository.kt` |
| A new monitored app | `data/network/MonitoredApps.kt` |
| A formatting helper | `util/Formatters.kt` |
| A notification or alarm | `alerts/` |
| Anything that runs in the background | `service/` |

---

## 7. Notes

- The Wi-Fi "study zone" is an optional extension. When it is built, add `domain/budget/NetworkZoneRule.kt` and `data/local/entity/NetworkZoneEntity.kt`. Do not create placeholder files before then.
- Only create folders and files when real code needs them.
- Keep this document updated whenever a folder or file is added, moved or renamed.

---

## 8. Current settings implementation

- `ui/settings/SettingsScreen.kt` checks Usage Access, notification permission, and Android battery-optimization status. A separate Background usage action tries Android Settings' app-specific advanced battery page, then falls back to Unscroll's app details if unsupported.
- Activity threshold, sampling interval, and idle-gap values are adjustable and saved locally. Dashboard and Alerts read the shared configuration and display its current values.
- The background monitoring service and session detector are still planned; saved detection preferences do not yet drive live usage readings.

## 9. Suggested build order

1. `ui/onboarding/` + `util/PermissionUtils.kt` (permission flow)
2. `data/network/` (verify totals against Android Settings, within 10%)
3. `domain/detection/` + `service/`
4. `alerts/` + `ui/breakscreen/`
5. `ui/dashboard/`, `ui/meter/`, `ui/budgets/` + Room
