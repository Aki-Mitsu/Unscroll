package app.unscroll.ui.settings

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import app.unscroll.domain.detection.DetectionConfig
import app.unscroll.ui.theme.*

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

private const val ACTION_VIEW_ADVANCED_POWER_USAGE_DETAIL =
    "android.settings.VIEW_ADVANCED_POWER_USAGE_DETAIL"

@Composable
internal fun SettingsScreen(
    modifier: Modifier = Modifier,
    config: DetectionConfig,
    onConfigChange: (DetectionConfig) -> Unit
) {
    val context = LocalContext.current
    var usageAccessGranted by remember { mutableStateOf(false) }
    var notificationsGranted by remember { mutableStateOf(false) }
    var batteryUnrestricted by remember { mutableStateOf(false) }
    var backgroundUsageAllowed by remember { mutableStateOf(false) }
    var notificationRequestDenied by remember { mutableStateOf(false) }

    fun refreshPermissionStatus() {
        usageAccessGranted = context.hasUsageAccess()
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val appNotificationsEnabled = Build.VERSION.SDK_INT < Build.VERSION_CODES.N ||
            notificationManager.areNotificationsEnabled()
        notificationsGranted = appNotificationsEnabled &&
            (Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED)
        batteryUnrestricted = context.isBatteryUnrestricted()
        backgroundUsageAllowed = context.isBackgroundUsageAllowed()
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
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Text("Settings", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Android permissions", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp))
            ) {
                SettingsPermissionRow(
                    "Usage Access",
                    "Required to read app usage statistics",
                    usageAccessGranted,
                    "Set up",
                    if (usageAccessGranted) SuccessContainer else AmberContainer,
                    if (usageAccessGranted) OnSuccessContainer else OnAmberContainer
                ) {
                    context.openUsageAccessSettings()
                }
                SettingsDivider()
                SettingsPermissionRow(
                    "Notifications",
                    "Allows Unscroll to send reminders",
                    notificationsGranted,
                    if (notificationRequestDenied) "Open settings" else "Set up",
                    if (notificationsGranted) SuccessContainer else AmberContainer,
                    if (notificationsGranted) OnSuccessContainer else OnAmberContainer
                ) {
                    if (
                        Build.VERSION.SDK_INT >= 33 &&
                        !notificationRequestDenied &&
                        !context.hasNotificationPermission()
                    ) {
                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        context.openNotificationSettings()
                    }
                }
                SettingsDivider()
                SettingsPermissionRow(
                    "Battery optimization",
                    "Allow Unscroll to ignore Android battery optimization",
                    batteryUnrestricted,
                    "Set up",
                    if (batteryUnrestricted) SuccessContainer else AmberContainer,
                    if (batteryUnrestricted) OnSuccessContainer else OnAmberContainer,
                    grantedLabel = "Unrestricted"
                ) {
                    context.openBatteryOptimizationSettings()
                }
                SettingsDivider()
                SettingsPermissionRow(
                    title = "Background usage",
                    description = "Allow Unscroll to run when you are not using it",
                    granted = backgroundUsageAllowed,
                    actionLabel = "Open settings",
                    pillColor = if (backgroundUsageAllowed) SuccessContainer else AmberContainer,
                    pillText = if (backgroundUsageAllowed) OnSuccessContainer else OnAmberContainer
                ) {
                    context.openBackgroundUsageSettings()
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Detection Engine", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Changes save automatically and the dashboard and Alerts screen show the current configuration.",
                color = Muted,
                fontSize = 13.sp
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp))
            ) {
                SettingsControl(
                    "Activity threshold",
                    "Minimum data rate counted as active scrolling",
                    "${config.activeRateKbPerMinute} KB/min",
                    canDecrease = config.activeRateKbPerMinute > 50,
                    canIncrease = config.activeRateKbPerMinute < 1_000,
                    onDecrease = { onConfigChange(config.copy(activeRateKbPerMinute = config.activeRateKbPerMinute - 50)) },
                    onIncrease = { onConfigChange(config.copy(activeRateKbPerMinute = config.activeRateKbPerMinute + 50)) }
                )
                SettingsDivider()
                SettingsControl(
                    "Sampling interval",
                    "How often usage should be checked",
                    "${config.samplingIntervalSeconds} sec",
                    canDecrease = config.samplingIntervalSeconds > 15,
                    canIncrease = config.samplingIntervalSeconds < 300,
                    onDecrease = { onConfigChange(config.copy(samplingIntervalSeconds = config.samplingIntervalSeconds - 15)) },
                    onIncrease = { onConfigChange(config.copy(samplingIntervalSeconds = config.samplingIntervalSeconds + 15)) }
                )
                SettingsDivider()
                SettingsControl(
                    "Idle gap reset",
                    "Quiet time needed to end a session",
                    "${config.idleGapMinutes} min",
                    canDecrease = config.idleGapMinutes > 1,
                    canIncrease = config.idleGapMinutes < 15,
                    onDecrease = { onConfigChange(config.copy(idleGapMinutes = config.idleGapMinutes - 1)) },
                    onIncrease = { onConfigChange(config.copy(idleGapMinutes = config.idleGapMinutes + 1)) }
                )
            }
        }

        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Soft)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("On-device monitoring", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Usage statistics and these preferences are stored locally. Monitoring readings will become live when the background monitor is connected.",
                color = Muted,
                fontSize = 13.sp
            )
        }
    }
}

private fun Context.hasUsageAccess(): Boolean {
    val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    return appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        packageName
    ) == AppOpsManager.MODE_ALLOWED
}

private fun Context.hasNotificationPermission(): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

private fun Context.isBackgroundUsageAllowed(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true
    val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    return !activityManager.isBackgroundRestricted
}

private fun Context.isBatteryUnrestricted(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
    val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
    return powerManager.isIgnoringBatteryOptimizations(packageName)
}

private fun Context.openUsageAccessSettings() {
    val packageUri = Uri.parse("package:$packageName")
    val packageScopedIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).setData(packageUri)
    if (startSystemActivity(packageScopedIntent)) return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val appUsageIntent = Intent(Settings.ACTION_APP_USAGE_SETTINGS)
            .putExtra(Intent.EXTRA_PACKAGE_NAME, packageName)
        if (startSystemActivity(appUsageIntent)) return
    }
    startSystemActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
}

private fun Context.openBatteryOptimizationSettings() {
    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
    if (!startSystemActivity(intent)) {
        startSystemActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        )
    }
}

private fun Context.openNotificationSettings() {
    val packageUri = Uri.parse("package:$packageName")
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    } else {
        Intent("android.settings.APP_NOTIFICATION_SETTINGS")
            .putExtra("app_package", packageName)
            .putExtra("android.provider.extra.APP_PACKAGE", packageName)
    }
    if (!startSystemActivity(intent)) {
        startSystemActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri))
    }
}

private fun Context.openBackgroundUsageSettings() {
    val packageUri = Uri.parse("package:$packageName")
    val directIntent = Intent(ACTION_VIEW_ADVANCED_POWER_USAGE_DETAIL, packageUri)
    if (!startSystemActivity(directIntent)) {
        startSystemActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri))
    }
}

private fun Context.startSystemActivity(intent: Intent): Boolean =
    runCatching {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)
