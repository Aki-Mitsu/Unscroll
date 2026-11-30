package app.unscroll.ui.settings

import android.app.ActivityManager
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import androidx.core.content.ContextCompat

private const val ACTION_VIEW_ADVANCED_POWER_USAGE_DETAIL =
    "android.settings.VIEW_ADVANCED_POWER_USAGE_DETAIL"

internal fun Context.hasUsageAccess(): Boolean {
    val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    return appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        packageName
    ) == AppOpsManager.MODE_ALLOWED
}

internal fun Context.hasNotificationPermission(): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

internal fun Context.areAppNotificationsEnabled(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.N ||
        (getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager)
            .areNotificationsEnabled()

internal fun Context.isBackgroundUsageAllowed(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true
    val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    return !activityManager.isBackgroundRestricted
}

internal fun Context.isBatteryUnrestricted(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
    val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
    return powerManager.isIgnoringBatteryOptimizations(packageName)
}

internal fun Context.openUsageAccessSettings() {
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

internal fun Context.openBatteryOptimizationSettings() {
    val appSettings = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:$packageName")
    )
    if (!startSystemActivity(appSettings)) {
        startSystemActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
}

internal fun Context.openNotificationSettings() {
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

internal fun Context.openBackgroundUsageSettings() {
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
