package app.unscroll.ui.settings

import android.content.Context
import android.os.Build
import app.unscroll.ui.alerts.AlertPreferencesSection
import app.unscroll.domain.detection.DetectionConfig
import app.unscroll.data.local.preferences.MonitoredAppsPreferences
import app.unscroll.alerts.GuidedDemoSessionState
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

@Composable
internal fun SettingsScreen(
    modifier: Modifier = Modifier,
    config: DetectionConfig,
    monitoring: Boolean,
    monitoringStatus: String,
    sessionActive: Boolean,
    sessionMinutes: Int,
    onToggleMonitoring: () -> Unit,
    onConfigChange: (DetectionConfig) -> Unit,
    onMonitoredAppsChange: (Set<String>) -> Unit,
    onTestIntervention: (app.unscroll.ui.alerts.InterventionStage) -> Unit,
    guidedDemoState: GuidedDemoSessionState,
    guidedDemoElapsedMillis: Long,
    onStartGuidedDemo: () -> Unit,
    onStopGuidedDemo: () -> Unit
) {
    val context = LocalContext.current
    var usageAccessGranted by remember { mutableStateOf(false) }
    var notificationsGranted by remember { mutableStateOf(false) }
    var batteryUnrestricted by remember { mutableStateOf(false) }
    var backgroundUsageAllowed by remember { mutableStateOf(false) }
    var notificationRequestDenied by remember { mutableStateOf(false) }
    var monitoredApps by remember { mutableStateOf(context.loadMonitoredApps()) }
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull() ?: "Unknown"
    }

    fun refreshPermissionStatus() {
        usageAccessGranted = context.hasUsageAccess()
        notificationsGranted = context.hasNotificationPermission() && context.areAppNotificationsEnabled()
        batteryUnrestricted = context.isBatteryUnrestricted()
        backgroundUsageAllowed = context.isBackgroundUsageAllowed()
        val refreshedApps = context.loadMonitoredApps()
        val previousEnabled = monitoredApps.filter { it.enabled }.mapTo(mutableSetOf()) { it.key }
        val refreshedEnabled = refreshedApps.filter { it.enabled }.mapTo(mutableSetOf()) { it.key }
        monitoredApps = refreshedApps
        if (previousEnabled != refreshedEnabled) onMonitoredAppsChange(refreshedEnabled)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationRequestDenied = !granted
        refreshPermissionStatus()
    }

    val lifecycleOwner = context as? LifecycleOwner
    DisposableEffect(lifecycleOwner) {
        refreshPermissionStatus()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshPermissionStatus()
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(UnscrollDimensions.SectionSpacing)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsSectionTitle("Monitoring", "Pause or resume background monitoring at any time.")
            MonitoringStatusCard(monitoring, sessionActive, sessionMinutes, monitoringStatus, onToggleMonitoring)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsSectionTitle(
                "Monitored Applications",
                "Choose apps for session detection and budget alerts.",
                "${monitoredApps.count { it.enabled }} Active"
            )
            MonitoredAppsCard(monitoredApps) { key, enabled ->
                MonitoredAppsPreferences.setEnabled(context, key, enabled)
                val updated = monitoredApps.map { if (it.key == key) it.copy(enabled = enabled) else it }
                monitoredApps = updated
                onMonitoredAppsChange(updated.filter { it.enabled }.mapTo(mutableSetOf()) { it.key })
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsSectionTitle("Android Permissions", "Manage the Android access Unscroll uses.")
            SettingsCard {
                SettingsPermissionRow(
                    icon = "usage",
                    title = "Usage Access",
                    description = "Identifies which monitored app is currently open.",
                    status = if (usageAccessGranted) "✓ Granted" else "Not granted",
                    granted = usageAccessGranted,
                    actionLabel = "Manage Permission",
                    onManage = { context.openUsageAccessSettings() }
                )
                SettingsDivider()
                SettingsPermissionRow(
                    icon = "notification",
                    title = "Notification Permission",
                    description = "Delivers reminders and intervention notifications.",
                    status = if (notificationsGranted) "✓ Granted" else "Not granted",
                    granted = notificationsGranted,
                    actionLabel = "Manage Permission",
                    onManage = {
                        if (
                            Build.VERSION.SDK_INT >= 33 &&
                            !notificationRequestDenied &&
                            !context.hasNotificationPermission()
                        ) notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        else context.openNotificationSettings()
                    }
                )
                SettingsDivider()
                SettingsPermissionRow(
                    icon = "background",
                    title = "Background Usage",
                    description = "Helps Unscroll continue monitoring in the background.",
                    status = if (backgroundUsageAllowed) "✓ Active" else "Restricted",
                    granted = backgroundUsageAllowed,
                    actionLabel = "Manage Settings",
                    onManage = { context.openBackgroundUsageSettings() }
                )
                SettingsDivider()
                SettingsPermissionRow(
                    icon = "battery",
                    title = "Battery Optimization",
                    description = "Battery controls vary by phone; Android reports explicit background restrictions.",
                    status = when {
                        batteryUnrestricted -> "Unrestricted"
                        backgroundUsageAllowed -> "System managed"
                        else -> "Needs attention"
                    },
                    granted = batteryUnrestricted || backgroundUsageAllowed,
                    actionLabel = "Manage Settings",
                    warning = true,
                    onManage = { context.openBatteryOptimizationSettings() }
                )
            }
        }

        AlertPreferencesSection()
        SettingsAdvancedSection(
            config = config,
            onConfigChange = onConfigChange,
            onTestIntervention = onTestIntervention,
            guidedDemoState = guidedDemoState,
            guidedDemoElapsedMillis = guidedDemoElapsedMillis,
            onStartGuidedDemo = onStartGuidedDemo,
            onStopGuidedDemo = onStopGuidedDemo
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsSectionTitle("About Unscroll")
            AboutUnscrollCard(version)
        }
    }
}

private fun Context.loadMonitoredApps() = listOf(
    MonitoredAppSetting(
        MonitoredAppsPreferences.TIKTOK, "TikTok",
        "Short-form video feed", app.unscroll.ui.dashboard.monitoredAppAccent(MonitoredAppsPreferences.TIKTOK),
        MonitoredAppsPreferences.isEnabled(this, MonitoredAppsPreferences.TIKTOK)
    ),
    MonitoredAppSetting(
        MonitoredAppsPreferences.INSTAGRAM, "Instagram",
        "Reels & main feed", app.unscroll.ui.dashboard.monitoredAppAccent(MonitoredAppsPreferences.INSTAGRAM),
        MonitoredAppsPreferences.isEnabled(this, MonitoredAppsPreferences.INSTAGRAM)
    ),
    MonitoredAppSetting(
        MonitoredAppsPreferences.FACEBOOK, "Facebook",
        "Watch & newsfeed", app.unscroll.ui.dashboard.monitoredAppAccent(MonitoredAppsPreferences.FACEBOOK),
        MonitoredAppsPreferences.isEnabled(this, MonitoredAppsPreferences.FACEBOOK)
    )
)

